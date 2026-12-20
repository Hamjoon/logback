package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class BaseModelActionTest {

    /* --------------------------------------------------------------------- *
     * Helper classes                                                       *
     * --------------------------------------------------------------------- */

    /**
     * Minimal {@link SaxEventInterpreter} implementation – the real class is
     * abstract in Logback, but the test does not need any behaviour.
     */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        public DummySaxEventInterpreter() {
            super();
        }
    }

    /**
     * Concrete subclass of {@link BaseModelAction} used for testing.
     * <p>
     * It creates a plain {@link Model} instance in {@code buildCurrentModel}
     * and records any warnings emitted via {@code addWarn}.
     */
    private static class TestableBaseModelAction extends BaseModelAction {

        private final List<String> warnedMessages = new ArrayList<>();
        private boolean preconditionsResult = true; // default – true

        /** allow test to control the result of {@code validPreconditions} */
        void setValidPreconditionsResult(boolean result) {
            this.preconditionsResult = result;
        }

        List<String> getWarnedMessages() {
            return warnedMessages;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            // a simple, empty Model is sufficient for the tests
            return new Model();
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            return preconditionsResult;
        }

        @Override
        protected void addWarn(String msg) {
            warnedMessages.add(msg);
            super.addWarn(msg); // keep the original behaviour (writes to StatusManager)
        }
    }

    private TestableBaseModelAction action;
    private SaxEventInterpretationContext ctx;
    private Model parentModel;
    private static final String ELEMENT_NAME = "testElement";
    private static final String BODY_TEXT = "some body text";

    @Before
    public void setUp() {
        // Context and SaxEventInterpreter are not needed for the logic we test,
        // therefore we can safely pass {@code null}. The Logback implementation
        // tolerates a null context for stack‑only operations.
        ctx = new SaxEventInterpretationContext(null, new DummySaxEventInterpreter());
        action = new TestableBaseModelAction();

        // prepare a parent model that will sit on the stack for tests that need it
        parentModel = new Model();
        parentModel.setTag("parent");
        ctx.pushModel(parentModel);
    }

    /* --------------------------------------------------------------------- *
     * Utility methods for accessing private fields                           *
     * --------------------------------------------------------------------- */

    private Model getCurrentModel() throws Exception {
        Field f = BaseModelAction.class.getDeclaredField("currentModel");
        f.setAccessible(true);
        return (Model) f.get(action);
    }

    private Model getParentModel() throws Exception {
        Field f = BaseModelAction.class.getDeclaredField("parentModel");
        f.setAccessible(true);
        return (Model) f.get(action);
    }

    private boolean isInError() throws Exception {
        Field f = BaseModelAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        return (boolean) f.get(action);
    }

    /* --------------------------------------------------------------------- *
     * Test cases                                                            *
     * --------------------------------------------------------------------- */

    /**
     * Normal execution of {@code begin}.  Preconditions succeed, a parent
     * model exists on the stack, and the new model is correctly initialised
     * and pushed.
     */
    @Test
    public void testBeginNormalFlow() throws Exception {
        action.begin(ctx, ELEMENT_NAME, null);

        // verify that the new model is on top of the stack
        Model top = ctx.peekModel();
        assertNotNull("model should have been pushed", top);
        assertEquals("tag must be set", ELEMENT_NAME, top.getTag());

        // verify parentModel reference was set to the model we pushed before
        assertSame("parentModel must be the previously pushed model",
                parentModel, getParentModel());

        // verify internal flags
        assertFalse("inError must be false when preconditions succeed", isInError());

        // line number is set – we cannot predict the exact value, but it must be >=0
        assertTrue("line number should be non‑negative", top.getLineNumber() >= 0);
    }

    /**
     * When {@code validPreconditions} returns {@code false} the action must
     * set {@code inError} and must not push any model onto the stack.
     */
    @Test
    public void testBeginPreconditionsFail() throws Exception {
        action.setValidPreconditionsResult(false);
        action.begin(ctx, ELEMENT_NAME, null);

        assertTrue("inError must be true when preconditions fail", isInError());
        assertNull("currentModel must stay null", getCurrentModel());

        // the stack must be unchanged (only the original parent model)
        assertEquals("stack size must stay 1", 1, ctx.getCopyOfModelStack().size());
        assertSame("top of stack must still be the original parent", parentModel, ctx.peekModel());
    }

    /**
     * {@code body} adds the supplied text to the current model.
     */
    @Test
    public void testBodyAddsText() throws Exception {
        action.begin(ctx, ELEMENT_NAME, null);
        action.body(ctx, BODY_TEXT);

        Model cur = getCurrentModel();
        assertNotNull("currentModel must be created by begin()", cur);
        assertEquals("body text must be stored in the model", BODY_TEXT, cur.getBodyText());
    }

    /**
     * Calling {@code body} when {@code currentModel} is {@code null}
     * must raise an {@link ActionException}.
     */
    @Test(expected = ActionException.class)
    public void testBodyWhenCurrentModelNullThrows() throws Exception {
        // do NOT call begin() – currentModel stays null
        action.body(ctx, "any text");
    }

    /**
     * Normal execution of {@code end}. The current model is added as a
     * sub‑model of its parent and the model stack is popped.
     */
    @Test
    public void testEndWithParent() throws Exception {
        action.begin(ctx, ELEMENT_NAME, null);
        Model cur = getCurrentModel();

        // pre‑condition: stack contains parent (bottom) and current (top)
        assertEquals(2, ctx.getCopyOfModelStack().size());

        action.end(ctx, ELEMENT_NAME);

        // after end, stack must contain only the original parent
        assertEquals(1, ctx.getCopyOfModelStack().size());
        assertSame("parent model must still be on the stack", parentModel, ctx.peekModel());

        // parent must contain the current model as a sub‑model
        List<Model> subs = parentModel.getSubModels();
        assertEquals("parent must have exactly one sub‑model", 1, subs.size());
        assertSame("sub‑model must be the model created by begin()", cur, subs.get(0));
    }

    /**
     * When {@code inError} is true, {@code end} must return immediately
     * and must not modify the model stack.
     */
    @Test
    public void testEndWhenInErrorIsNoOp() throws Exception {
        // force an error condition via failing pre‑conditions
        action.setValidPreconditionsResult(false);
        action.begin(ctx, ELEMENT_NAME, null);
        assertTrue(isInError());

        // stack should still contain only the original parent
        assertEquals(1, ctx.getCopyOfModelStack().size());

        action.end(ctx, ELEMENT_NAME);

        // stack must be unchanged
        assertEquals(1, ctx.getCopyOfModelStack().size());
        assertSame(parentModel, ctx.peekModel());
    }

    /**
     * If the model on top of the stack is *not* the {@code currentModel},
     * a warning must be emitted via {@code addWarn}.
     */
    @Test
    public void testEndMismatchedModelEmitsWarning() throws Exception {
        // begin creates and pushes the current model
        action.begin(ctx, ELEMENT_NAME, null);
        Model cur = getCurrentModel();

        // push an extra model so that the top of the stack is *not* cur
        Model other = new Model();
        other.setTag("other");
        ctx.pushModel(other);

        // sanity check
        assertSame("top of stack should be the extra model", other, ctx.peekModel());

        action.end(ctx, ELEMENT_NAME);

        // verify that a warning was recorded
        List<String> warnings = action.getWarnedMessages();
        assertFalse("warnings list must contain at least one entry", warnings.isEmpty());

        // the warning should contain the unexpected model's toString()
        assertTrue("warning should mention the mismatched model",
                warnings.get(0).contains(other.toString()));

        // despite the warning, the parent (original) model should still receive the sub‑model
        List<Model> subs = parentModel.getSubModels();
        assertEquals(1, subs.size());
        assertSame(cur, subs.get(0));

        // the extra model remains on the stack because the code only pops when a parent exists
        assertSame(other, ctx.peekModel());
    }
}
