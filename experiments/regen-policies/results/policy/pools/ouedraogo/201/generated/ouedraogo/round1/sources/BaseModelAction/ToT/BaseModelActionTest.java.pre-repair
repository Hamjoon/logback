package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BaseModelAction}.
 *
 * <p>The suite is written from the perspective of three “experts”.
 * Each expert contributes a single test case for each public method
 * ( {@code begin}, {@code body} and {@code end} ).  The tests cover
 * typical use, edge cases and error scenarios while using only the
 * APIs listed in the problem statement – no external mocking
 * frameworks or additional Logback classes are employed.</p>
 */
public class BaseModelActionTest {

    /** Simple concrete implementation of the abstract class under test. */
    private static class SimpleModelAction extends BaseModelAction {
        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ic, String name,
                                          org.xml.sax.Attributes attributes) {
            // The Model class has a public no‑arg constructor.
            return new Model();
        }
    }

    /** Variant that forces {@code validPreconditions} to fail. */
    private static class FailingPreconditionAction extends BaseModelAction {
        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ic, String name,
                                          org.xml.sax.Attributes attributes) {
            return new Model();
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            // Force failure.
            return false;
        }
    }

    private SaxEventInterpretationContext ctx;
    private AttributesImpl attrs;

    @Before
    public void setUp() {
        // The constructor accepts null for Context and SaxEventInterpreter – they are not used
        // by the logic exercised in the tests.
        ctx = new SaxEventInterpretationContext(null, null);
        attrs = new AttributesImpl(); // empty attribute list
    }

    /* --------------------------------------------------------------------- *
     *  Expert 1 – tests for the {@code begin} method
     * --------------------------------------------------------------------- */

    /** Typical case – preconditions succeed, model is pushed, tag & line number set. */
    @Test
    public void expert1_begin_successfulPush() throws ActionException {
        SimpleModelAction action = new SimpleModelAction();

        // Act
        action.begin(ctx, "testTag", attrs);

        // Verify that a model was created and placed on the stack
        Model pushed = ctx.peekModel();
        assertNotNull("Model should have been pushed onto the stack", pushed);
        assertSame("Pushed model must be the action's currentModel", action.currentModel, pushed);

        // Verify tag and line number
        assertEquals("Tag must be set to element name", "testTag", pushed.getTag());
        assertEquals("Line number must match Action.getLineNumber()", Action.getLineNumber(ctx),
                pushed.getLineNumber());

        // No parent exists because the stack was empty before the call
        assertNull("Parent model should be null at root level", action.parentModel);
    }

    /** Edge case – preconditions fail, action goes into error state and does *not* push a model. */
    @Test
    public void expert1_begin_preconditionFailure() throws ActionException {
        FailingPreconditionAction action = new FailingPreconditionAction();

        // Act
        action.begin(ctx, "anyTag", attrs);

        // Verify error flag and absence of a model on the stack
        assertTrue("Action should be marked as inError", action.inError);
        assertNull("currentModel must stay null when preconditions fail", action.currentModel);
        assertTrue("Model stack must remain empty", ctx.isModelStackEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  Expert 2 – tests for the {@code body} method
     * --------------------------------------------------------------------- */

    /** Typical case – body text is added to the current model. */
    @Test
    public void expert2_body_addsText() throws ActionException {
        SimpleModelAction action = new SimpleModelAction();
        action.begin(ctx, "elem", attrs);

        // Act
        action.body(ctx, "sample body text");

        // Verify that the text was recorded in the model
        assertEquals("Model should contain the body text supplied to body()", "sample body text",
                action.currentModel.getBodyText());
    }

    /** Error scenario – {@code body} called before {@code begin} (currentModel is null). */
    @Test(expected = ActionException.class)
    public void expert2_body_withoutCurrentModel_throws() throws ActionException {
        SimpleModelAction action = new SimpleModelAction();

        // Directly invoke body without a preceding begin().
        action.body(ctx, "will fail");
    }

    /* --------------------------------------------------------------------- *
     *  Expert 3 – tests for the {@code end} method
     * --------------------------------------------------------------------- */

    /** Normal termination – parent exists, child is added to parent and stack is popped. */
    @Test
    public void expert3_end_withParentAddsSubModelAndPops() throws ActionException {
        // Arrange: push a parent model manually.
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);

        SimpleModelAction action = new SimpleModelAction();
        action.begin(ctx, "child", attrs); // now stack: parent, child

        // Act
        action.end(ctx, "child");

        // Verify child was attached to parent
        assertEquals("Parent must contain exactly one sub‑model", 1, parent.getSubModels().size());
        assertSame("The attached sub‑model must be the action's currentModel",
                action.currentModel, parent.getSubModels().get(0));

        // Verify child was popped, leaving only the parent on the stack
        assertEquals("Stack size after end should be 1 (only parent)", 1, ctx.getCopyOfModelStack().size());
        assertSame("Top of stack must be the parent model", parent, ctx.peekModel());
    }

    /** Root termination – no parent, stack must remain unchanged (child not popped). */
    @Test
    public void expert3_end_withoutParentLeavesModelOnStack() throws ActionException {
        SimpleModelAction action = new SimpleModelAction();
        action.begin(ctx, "root", attrs); // stack size = 1, no parent

        // Act
        action.end(ctx, "root");

        // The model should still be on the stack because there is no parent to attach to.
        assertEquals("Stack size should stay 1 when there is no parent", 1, ctx.getCopyOfModelStack().size());
        assertSame("Top of stack must still be the current model", action.currentModel, ctx.peekModel());
    }

    /** Error short‑circuit – when {@code inError} is true, {@code end} does nothing. */
    @Test
    public void expert3_end_whenInErrorDoesNothing() throws ActionException {
        // Use the failing‑precondition variant to force inError = true.
        FailingPreconditionAction action = new FailingPreconditionAction();
        action.begin(ctx, "ignored", attrs); // will set inError and not push anything

        // Capture stack size before calling end
        int sizeBefore = ctx.getCopyOfModelStack().size();

        // Act
        action.end(ctx, "ignored");

        // Verify that stack has not changed and no exception is thrown.
        assertEquals("Stack must remain unchanged when inError is true", sizeBefore,
                ctx.getCopyOfModelStack().size());
    }
}
