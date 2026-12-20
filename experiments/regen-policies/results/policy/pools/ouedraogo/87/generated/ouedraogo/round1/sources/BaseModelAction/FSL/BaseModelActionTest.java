package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class BaseModelActionTest {

    /**
     * Simple concrete implementation of {@link BaseModelAction} used for the tests.
     */
    private static class ConcreteAction extends BaseModelAction {
        private final boolean preconditionResult;
        private final List<String> warnings = new ArrayList<>();

        ConcreteAction() {
            this(true);
        }

        ConcreteAction(boolean preconditionResult) {
            this.preconditionResult = preconditionResult;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name,
                                          Attributes attributes) {
            // The model used by the tests does not need any special initialisation.
            return new Model();
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name,
                                             Attributes attributes) {
            return preconditionResult;
        }

        @Override
        protected void addWarn(String msg) {
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * (the real implementation does not require a real {@link Context}
     * or {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter} for the
     * behaviour we are testing).
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void begin_PushesModelWhenPreconditionsPass() throws Exception {
        SaxEventInterpretationContext ctx = newInterpretationContext();
        ConcreteAction action = new ConcreteAction(true);

        action.begin(ctx, "testTag", null);

        // after a successful begin the currentModel must be on the stack
        assertFalse("model stack must not be empty", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertSame("top of the stack must be the current model", action.currentModel, top);
        assertEquals("tag must be set on the model", "testTag", top.getTag());

        // line number is set by BaseModelAction – we only assert that it is non‑negative
        assertTrue("line number should be non‑negative", top.getLineNumber() >= 0);
    }

    @Test
    public void begin_DoesNotPushWhenPreconditionsFail() throws Exception {
        SaxEventInterpretationContext ctx = newInterpretationContext();
        ConcreteAction action = new ConcreteAction(false); // forces precondition failure

        action.begin(ctx, "anyTag", null);

        assertTrue("model stack must stay empty when preconditions fail", ctx.isModelStackEmpty());
        assertNull("currentModel must stay null on precondition failure", action.currentModel);
        assertTrue("inError flag must be true after precondition failure", action.inError);
    }

    @Test
    public void body_AppendsTextToCurrentModel() throws Exception {
        SaxEventInterpretationContext ctx = newInterpretationContext();
        ConcreteAction action = new ConcreteAction();

        action.begin(ctx, "elem", null);
        action.body(ctx, "some text");

        assertEquals("model should contain the body text that was added",
                "some text", action.currentModel.getBodyText());
    }

    @Test(expected = ActionException.class)
    public void body_ThrowsWhenCurrentModelIsNull() throws Exception {
        SaxEventInterpretationContext ctx = newInterpretationContext();
        ConcreteAction action = new ConcreteAction(false); // begin will leave currentModel null

        // begin sets inError, but we still call body to trigger the exception
        action.begin(ctx, "elem", null);
        action.body(ctx, "won’t be added");
    }

    @Test
    public void end_NoParent_PopsNothing() throws Exception {
        SaxEventInterpretationContext ctx = newInterpretationContext();
        ConcreteAction action = new ConcreteAction();

        // No parent model on the stack – begin will push only the current model
        action.begin(ctx, "solo", null);
        assertEquals("stack size must be 1 after begin", 1, ctx.getCopyOfModelStack().size());

        action.end(ctx, "solo");

        // because there is no parent, the current model stays on the stack
        assertEquals("stack size must still be 1 after end", 1, ctx.getCopyOfModelStack().size());
        assertSame("the remaining model must be the one we pushed", action.currentModel, ctx.peekModel());
    }

    @Test
    public void end_WithParent_AddsSubModelAndPopsCurrent() throws Exception {
        SaxEventInterpretationContext ctx = newInterpretationContext();
        ConcreteAction action = new ConcreteAction();

        // push a parent model manually
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);
        assertEquals("stack size must be 1 after pushing parent", 1, ctx.getCopyOfModelStack().size());

        // now begin – it should see the parent on the stack
        action.begin(ctx, "child", null);
        assertEquals("stack size must be 2 after begin", 2, ctx.getCopyOfModelStack().size());

        // end – should add child to parent and pop child
        action.end(ctx, "child");

        // after end the stack must contain only the parent
        assertEquals("stack size must be 1 after end", 1, ctx.getCopyOfModelStack().size());
        assertSame("parent model must be on top of the stack", parent, ctx.peekModel());

        // the parent must contain the child as a sub‑model
        List<Model> subs = parent.getSubModels();
        assertEquals("parent should have exactly one sub‑model", 1, subs.size());
        assertSame("the sub‑model must be the current model", action.currentModel, subs.get(0));
    }

    @Test
    public void end_WhenStackTopDiffers_EmitsWarnings() throws Exception {
        SaxEventInterpretationContext ctx = newInterpretationContext();
        ConcreteAction action = new ConcreteAction();

        // normal begin – pushes current model on top
        action.begin(ctx, "first", null);
        Model unexpected = new Model();
        unexpected.setTag("unexpected");
        // push another model so that peekModel() != currentModel
        ctx.pushModel(unexpected);

        // invoke end – should trigger the warning path
        action.end(ctx, "first");

        List<String> warnings = action.getWarnings();
        assertEquals("two warnings are expected when the top model differs", 2, warnings.size());
        assertThat(warnings.get(0), Matchers.containsString("differs from the model"));
        assertThat(warnings.get(1), Matchers.containsString("wholly unexpected"));
    }

    @Test
    public void end_DoesNothingWhenInErrorFlagIsSet() throws Exception {
        SaxEventInterpretationContext ctx = newInterpretationContext();
        ConcreteAction action = new ConcreteAction(false); // forces precondition failure => inError = true

        action.begin(ctx, "any", null);
        // stack must stay empty
        assertTrue(ctx.isModelStackEmpty());

        // calling end must not change anything
        action.end(ctx, "any");
        assertTrue("stack must remain empty after end when inError is true", ctx.isModelStackEmpty());
    }
}
