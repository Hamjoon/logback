package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class BaseModelActionTest {

    /**
     * Concrete subclass of {@link BaseModelAction} used only for testing.
     */
    private static class ConcreteBaseModelAction extends BaseModelAction {

        private boolean preconditionsResult = true;

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            // Model has a public no‑arg constructor, so we can instantiate it directly.
            return new Model();
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            return preconditionsResult;
        }

        /** Helper to control the result of {@link #validPreconditions}. */
        void setPreconditionsResult(boolean result) {
            this.preconditionsResult = result;
        }

        /** Expose the protected fields for assertions. */
        Model getCurrentModel() {
            return this.currentModel;
        }

        Model getParentModel() {
            return this.parentModel;
        }

        boolean isInError() {
            return this.inError;
        }
    }

    // -----------------------------------------------------------------------
    //  Public methods extracted from BaseModelAction
    // -----------------------------------------------------------------------
    // 1. public void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
    // 2. public void body(SaxEventInterpretationContext, String) throws ActionException
    // 3. public void end(SaxEventInterpretationContext, String) throws ActionException
    // 4. protected boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)
    // 5. protected abstract Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testBeginCreatesAndPushesModelWhenPreconditionsPass() throws ActionException {
        ConcreteBaseModelAction action = new ConcreteBaseModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();

        // stack is empty at the beginning
        assertTrue(ctx.isModelStackEmpty());

        action.begin(ctx, "testTag", attrs);

        // after begin, a model must be on the stack
        assertFalse(ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull(top);
        assertEquals("testTag", top.getTag());

        // the model stored inside the action must be the same instance
        assertSame(top, action.getCurrentModel());

        // no parent model because the stack was empty before begin()
        assertNull(action.getParentModel());

        // line number is set (the concrete value depends on the static helper,
        // we only verify that it is non‑negative)
        assertTrue(top.getLineNumber() >= 0);
    }

    @Test
    public void testBeginDetectsParentModelWhenStackNotEmpty() throws ActionException {
        ConcreteBaseModelAction action = new ConcreteBaseModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();

        // push a dummy parent model manually
        Model parent = new Model();
        parent.setTag("parentTag");
        ctx.pushModel(parent);

        // now call begin – it should recognise the existing model as parent
        action.begin(ctx, "childTag", attrs);

        // current model must be on top of the stack
        assertSame(action.getCurrentModel(), ctx.peekModel());

        // parentModel field must reference the previously pushed model
        assertSame(parent, action.getParentModel());

        // after begin the stack size must be 2 (parent + child)
        assertEquals(2, ctx.getCopyOfModelStack().size());
    }

    @Test
    public void testBeginSetsInErrorWhenPreconditionsFail() throws ActionException {
        ConcreteBaseModelAction action = new ConcreteBaseModelAction();
        action.setPreconditionsResult(false); // force failure

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();

        action.begin(ctx, "anyTag", attrs);

        // inError flag must be true and no model should have been pushed
        assertTrue(action.isInError());
        assertTrue(ctx.isModelStackEmpty());
        assertNull(action.getCurrentModel());
    }

    @Test
    public void testBodyAddsTextToCurrentModel() throws ActionException {
        ConcreteBaseModelAction action = new ConcreteBaseModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();

        action.begin(ctx, "tag", attrs);
        String body = "some body text";
        action.body(ctx, body);

        Model model = action.getCurrentModel();
        assertNotNull(model);
        assertEquals(body, model.getBodyText());
    }

    @Test(expected = ActionException.class)
    public void testBodyThrowsWhenCurrentModelIsNull() throws ActionException {
        ConcreteBaseModelAction action = new ConcreteBaseModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        // No call to begin() – currentModel stays null
        action.body(ctx, "text");
    }

    @Test
    public void testEndAddsSubModelToParentWhenParentExists() throws ActionException {
        ConcreteBaseModelAction action = new ConcreteBaseModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();

        // Prepare a parent model on the stack
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);

        // Begin – this creates the child model and registers the parent
        action.begin(ctx, "child", attrs);
        Model child = action.getCurrentModel();

        // End – should attach child to parent and pop child from the stack
        action.end(ctx, "child");

        // parent should now contain the child as a sub‑model
        assertTrue(parent.getSubModels().contains(child));

        // stack should have only the original parent left
        assertEquals(1, ctx.getCopyOfModelStack().size());
        assertSame(parent, ctx.peekModel());
    }

    @Test
    public void testEndDoesNothingWhenNoParentModel() throws ActionException {
        ConcreteBaseModelAction action = new ConcreteBaseModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();

        // Stack is empty – begin will push only the current model
        action.begin(ctx, "solo", attrs);
        Model solo = action.getCurrentModel();

        // End – since there is no parent, the model must stay on the stack
        action.end(ctx, "solo");

        // Stack still contains the solo model
        assertEquals(1, ctx.getCopyOfModelStack().size());
        assertSame(solo, ctx.peekModel());
    }

    @Test
    public void testEndWhenTopOfStackDiffersFromCurrentModelLogsWarning() throws ActionException {
        ConcreteBaseModelAction action = new ConcreteBaseModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();

        // Push an unrelated model so that the top of the stack is NOT the one
        // created by begin()
        Model unrelated = new Model();
        unrelated.setTag("unrelated");
        ctx.pushModel(unrelated);

        // Now begin – it will push its own model on top of the unrelated one
        action.begin(ctx, "myTag", attrs);
        // Manually pop the model that begin() just pushed, leaving the unrelated
        // model on top of the stack.
        ctx.popModel();

        // At this point the stack top != action.currentModel
        // End should notice the mismatch and emit warnings but must not throw.
        action.end(ctx, "myTag");

        // No exception – we simply verify that the stack still contains the
        // unrelated model (i.e., the child was not added to a parent)
        assertSame(unrelated, ctx.peekModel());
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exception tests
    // -----------------------------------------------------------------------

    @Test
    public void testBeginDoesNotPushWhenValidPreconditionsThrowException() {
        // Create a subclass that throws from validPreconditions to simulate a
        // programming error inside the check.
        class FaultyAction extends ConcreteBaseModelAction {
            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                                  String name,
                                                  org.xml.sax.Attributes attributes) {
                throw new RuntimeException("boom");
            }
        }

        FaultyAction action = new FaultyAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();

        try {
            action.begin(ctx, "tag", attrs);
            fail("Expected RuntimeException to propagate");
        } catch (RuntimeException e) {
            assertEquals("boom", e.getMessage());
        }

        // Even though an exception escaped, the internal flag must remain false
        // because begin() never reached the point where it sets it.
        assertFalse(action.isInError());
        assertTrue(ctx.isModelStackEmpty());
    }

    @Test
    public void testEndIsNoOpWhenInErrorFlagIsSet() throws ActionException {
        ConcreteBaseModelAction action = new ConcreteBaseModelAction();
        action.setPreconditionsResult(false); // force inError = true

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();

        // begin will set inError and will not push any model
        action.begin(ctx, "any", attrs);
        assertTrue(action.isInError());

        // end must simply return without throwing or modifying the stack
        action.end(ctx, "any");
        assertTrue(ctx.isModelStackEmpty());
    }
}
