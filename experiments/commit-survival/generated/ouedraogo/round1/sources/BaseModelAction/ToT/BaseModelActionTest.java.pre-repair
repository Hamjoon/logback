package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class BaseModelActionTest {

    /** simple concrete implementation used in the tests */
    private static class TestModelAction extends BaseModelAction {
        private final Model modelToReturn;
        private final boolean preconditionsResult;

        TestModelAction(Model modelToReturn, boolean preconditionsResult) {
            this.modelToReturn = modelToReturn;
            this.preconditionsResult = preconditionsResult;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ic,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            return modelToReturn;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext ic,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            return preconditionsResult;
        }
    }

    /** helper to obtain an empty Attributes instance */
    private static AttributesImpl emptyAttributes() {
        return new AttributesImpl();
    }

    /** 1. happy‑path of begin(): model is created, fields are set and stack is updated */
    @Test
    public void beginSuccessPushesModelAndSetsFields() throws Exception {
        Model current = new Model();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        TestModelAction action = new TestModelAction(current, true);

        String tagName = "myTag";
        action.begin(ctx, tagName, emptyAttributes());

        // inError must be cleared
        assertFalse("inError should be false after successful begin", action.inError);
        // no parent because stack was empty
        assertNull("parentModel must be null when stack is empty", action.parentModel);
        // currentModel must be the one we supplied
        assertSame("currentModel must be the model returned by buildCurrentModel()", current, action.currentModel);
        // tag and line number must be set on the model
        assertEquals("Tag must be set on the model", tagName, current.getTag());
        assertEquals("Line number must be set on the model",
                Action.getLineNumber(ctx), current.getLineNumber());
        // the model must be on top of the context stack
        assertSame("Model must be pushed on the context stack", current, ctx.peekModel());
    }

    /** 2. begin() when pre‑conditions fail: inError becomes true and nothing is pushed */
    @Test
    public void beginWhenPreconditionsFailSetsInErrorAndLeavesStackUntouched() throws Exception {
        Model current = new Model();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        TestModelAction action = new TestModelAction(current, false); // pre‑conditions false

        action.begin(ctx, "anyTag", emptyAttributes());

        assertTrue("inError must be true when pre‑conditions fail", action.inError);
        assertTrue("Model stack must stay empty", ctx.isModelStackEmpty());
        // parentModel and currentModel are left untouched (null)
        assertNull(action.parentModel);
        assertNull(action.currentModel);
    }

    /** 3. body() appends text to the current model */
    @Test
    public void bodyAddsTextToCurrentModel() throws Exception {
        Model current = new Model();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        TestModelAction action = new TestModelAction(current, true);

        action.begin(ctx, "tag", emptyAttributes());
        String body = "some text";
        action.body(ctx, body);

        assertEquals("Body text must be stored in the model", body, current.getBodyText());
    }

    /** 4. body() throws ActionException when currentModel is null */
    @Test
    public void bodyThrowsWhenCurrentModelIsNull() throws Exception {
        // Build an action that will *not* initialise currentModel (buildCurrentModel returns null)
        TestModelAction action = new TestModelAction(null, true);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // do NOT call begin – we want currentModel to stay null
        try {
            action.body(ctx, "irrelevant");
            fail("Expected ActionException because currentModel is null");
        } catch (ActionException e) {
            assertTrue(e.getMessage().contains("current model is null"));
        }
    }

    /** 5. end() with a parent model: sub‑model is added and current model is popped */
    @Test
    public void endWithParentAddsSubModelAndPops() throws Exception {
        Model parent = new Model();
        Model child = new Model();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        ctx.pushModel(parent);                     // simulate existing parent on the stack

        TestModelAction action = new TestModelAction(child, true);
        action.begin(ctx, "childTag", emptyAttributes());

        // At this point stack = [parent, child]
        assertEquals("Stack size before end()", 2, ctx.getCopyOfModelStack().size());

        action.end(ctx, "childTag");

        // parent must contain the child as a sub‑model
        assertTrue("Parent should contain child as sub‑model", parent.getSubModels().contains(child));
        // child must have been popped (stack back to only parent)
        assertEquals("Stack size after end()", 1, ctx.getCopyOfModelStack().size());
        assertSame("Top of stack must be parent after pop", parent, ctx.peekModel());
    }

    /** 6. end() without a parent: stack is left untouched */
    @Test
    public void endWithoutParentDoesNotPopOrAddSubModel() throws Exception {
        Model child = new Model();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        TestModelAction action = new TestModelAction(child, true);
        action.begin(ctx, "onlyTag", emptyAttributes());

        // Stack contains only the child model
        assertEquals(1, ctx.getCopyOfModelStack().size());

        action.end(ctx, "onlyTag");

        // No parent, so nothing should be added; stack must still contain the child
        assertEquals("Stack must still contain the child model", 1, ctx.getCopyOfModelStack().size());
        assertSame("Top of stack must still be the child model", child, ctx.peekModel());
    }

    /** 7. end() when the model on top of the stack differs from currentModel:
     *  warnings are emitted but the parent still receives the sub‑model and the
     *  mismatching model is popped. */
    @Test
    public void endWhenTopModelDiffersLogsWarnButStillAddsSubModel() throws Exception {
        Model parent = new Model();
        Model child = new Model();
        Model extra = new Model(); // will be placed on top of the stack

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        ctx.pushModel(parent);                     // parent at bottom
        TestModelAction action = new TestModelAction(child, true);
        action.begin(ctx, "childTag", emptyAttributes()); // pushes child
        ctx.pushModel(extra);                      // now top != currentModel

        // Stack order: [parent, child, extra] (extra on top)
        assertEquals(3, ctx.getCopyOfModelStack().size());

        action.end(ctx, "childTag");

        // parent must have received child as sub‑model
        assertTrue(parent.getSubModels().contains(child));
        // extra (the mismatching top) must have been popped
        assertEquals(2, ctx.getCopyOfModelStack().size());
        // after pop the top should be child (the currentModel)
        assertSame(child, ctx.peekModel());
    }

    /** 8. begin() resets inError and parentModel on successive calls */
    @Test
    public void beginResetsStateBetweenInvocations() throws Exception {
        Model first = new Model();
        Model second = new Model();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        // first call fails pre‑conditions
        TestModelAction action = new TestModelAction(first, false);
        action.begin(ctx, "first", emptyAttributes());
        assertTrue(action.inError);
        assertNull(action.parentModel);
        assertNull(action.currentModel);

        // second call succeeds – state must be cleared
        action = new TestModelAction(second, true);
        action.begin(ctx, "second", emptyAttributes());
        assertFalse("inError must be cleared on a successful call", action.inError);
        assertNull("parentModel must be null when there is no parent", action.parentModel);
        assertSame("currentModel must be the second model", second, action.currentModel);
    }
}
