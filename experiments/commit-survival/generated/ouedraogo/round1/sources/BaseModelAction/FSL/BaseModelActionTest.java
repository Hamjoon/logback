package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class BaseModelActionTest {

    /**
     * Concrete implementation of {@link BaseModelAction} used for the tests.
     * It simply creates a fresh {@link Model} instance for every element.
     */
    private static class TestAction extends BaseModelAction {
        // capture any warning messages emitted by the superclass
        final List<String> warnings = new ArrayList<>();

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            return new Model();
        }

        @Override
        protected void addWarn(String msg) {
            warnings.add(msg);
        }
    }

    /**
     * Sub‑class that forces {@link #validPreconditions} to return {@code false}
     * so that the {@code begin} method aborts early.
     */
    private static class FailingPreconditionAction extends BaseModelAction {
        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            return false;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            // will never be called because pre‑conditions fail
            return new Model();
        }
    }

    /**
     * Helper to create a fresh {@link SaxEventInterpretationContext} that does not
     * depend on any external interpreter implementation.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        // ContextBase is the standard concrete implementation of Context in Logback.
        // Passing {@code null} for the interpreter is acceptable because the tests
        // never invoke interpreter‑specific behaviour.
        return new SaxEventInterpretationContext(new ContextBase(), null);
    }

    @Test
    public void testBeginCreatesModelAndPushesItWhenPreconditionsPass() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        TestAction action = new TestAction();

        // No parent model on the stack yet.
        assertTrue(ic.isModelStackEmpty());

        action.begin(ic, "myElement", new AttributesImpl());

        // After begin, a model must have been created and pushed.
        assertNotNull("currentModel should have been set", action.currentModel);
        assertEquals("myElement", action.currentModel.getTag());

        // The line number stored in the model must be the same as the static helper.
        int expectedLine = Action.getLineNumber(ic);
        assertEquals(expectedLine, action.currentModel.getLineNumber());

        // The stack top must be the newly created model.
        assertSame(action.currentModel, ic.peekModel());

        // No parent model, therefore parentModel field must be null.
        assertNull(action.parentModel);
    }

    @Test
    public void testBeginDetectsParentModel() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        // push a parent model onto the stack before calling begin
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);

        TestAction action = new TestAction();
        action.begin(ic, "child", new AttributesImpl());

        // parentModel must be the model that was on the stack before begin()
        assertSame(parent, action.parentModel);
        // currentModel must be on top of the stack now
        assertSame(action.currentModel, ic.peekModel());
    }

    @Test
    public void testBeginAbortsWhenPreconditionsFail() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        FailingPreconditionAction action = new FailingPreconditionAction();

        action.begin(ic, "any", new AttributesImpl());

        // The action should have marked an error and not pushed any model.
        assertTrue("inError flag must be true", action.inError);
        assertNull("currentModel must remain null", action.currentModel);
        assertTrue("model stack must stay empty", ic.isModelStackEmpty());
    }

    @Test
    public void testBodyAddsTextToCurrentModel() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        TestAction action = new TestAction();

        action.begin(ic, "elem", new AttributesImpl());
        String body = "some textual content";

        action.body(ic, body);

        assertEquals("Model should contain the body text", body, action.currentModel.getBodyText());
    }

    @Test(expected = ActionException.class)
    public void testBodyThrowsWhenCurrentModelIsNull() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        TestAction action = new TestAction();

        // Directly invoke body without a preceding begin()
        action.body(ic, "text");
    }

    @Test
    public void testEndAddsSubModelToParentAndPopsWhenParentExists() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();

        // Prepare a parent model on the stack
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);

        TestAction action = new TestAction();
        action.begin(ic, "child", new AttributesImpl());

        // At this point the stack is: [parent, child]
        assertEquals(2, ic.getCopyOfModelStack().size());

        action.end(ic, "child");

        // After end(), the child should have been added to the parent
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        assertSame(action.currentModel, subModels.get(0));

        // The child must have been popped, leaving only the parent on the stack
        assertEquals(1, ic.getCopyOfModelStack().size());
        assertSame(parent, ic.peekModel());
    }

    @Test
    public void testEndDoesNothingWhenNoParent() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();

        TestAction action = new TestAction();
        action.begin(ic, "solo", new AttributesImpl());

        // Stack contains only the current model
        assertEquals(1, ic.getCopyOfModelStack().size());

        action.end(ic, "solo");

        // No parent => the model stays on the stack (pop is not performed)
        assertEquals(1, ic.getCopyOfModelStack().size());
        assertSame(action.currentModel, ic.peekModel());

        // No sub‑models were added to anything
        assertTrue(action.currentModel.getSubModels().isEmpty());
    }

    @Test
    public void testEndSilentlyReturnsWhenInErrorFlagIsSet() throws Exception {
        SaxEventInterpretationContext ic = newInterpretationContext();
        FailingPreconditionAction action = new FailingPreconditionAction();

        // begin() will set inError = true and will not push a model
        action.begin(ic, "elem", new AttributesImpl());

        // Ensure the flag is indeed set
        assertTrue(action.inError);

        // Calling end() must not throw and must not modify the stack
        action.end(ic, "elem");
        assertTrue(ic.isModelStackEmpty());
    }

    @Test
    public void testEndEmitsWarningsWhenTopOfStackDiffersFromCurrentModel() throws Exception {
        SaxEventInterpretationContext ic = new InterpretationContextWithPeekOverride();

        // Push a dummy model that will NOT be the one created by begin()
        Model unrelated = new Model();
        unrelated.setTag("unrelated");
        ic.pushModel(unrelated);

        TestAction action = new TestAction();
        // begin() will push its own model on top of the unrelated one
        action.begin(ic, "expected", new AttributesImpl());

        // Now replace the top of the stack with a different model to simulate mismatch
        Model mismatched = new Model();
        mismatched.setTag("mismatched");
        ic.popModel();               // remove the correct model
        ic.pushModel(mismatched);    // push the wrong one

        // Invoke end(); it should detect the mismatch and call addWarn twice
        action.end(ic, "expected");

        // Verify that exactly two warning messages were recorded
        assertEquals("Two warnings should have been emitted", 2, action.warnings.size());
        assertThat(action.warnings.get(0), Matchers.containsString("differs from the model"));
        assertThat(action.warnings.get(1), Matchers.containsString("wholly unexpected"));
    }

    /**
     * A very small subclass of {@link SaxEventInterpretationContext} that
     * exposes the internal model stack for the purpose of the mismatch test.
     * It does not change any behaviour of the original class.
     */
    private static class InterpretationContextWithPeekOverride extends SaxEventInterpretationContext {
        public InterpretationContextWithPeekOverride() {
            super(new ContextBase(), null);
        }

        @Override
        public Model peekModel() {
            // Delegates to the protected method in the super‑class; we just expose it.
            return super.peekModel();
        }
    }
}
