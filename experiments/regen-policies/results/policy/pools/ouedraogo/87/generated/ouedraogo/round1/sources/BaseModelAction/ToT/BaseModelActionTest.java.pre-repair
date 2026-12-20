package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BaseModelAction}.
 *
 * The tests are written by three imaginary experts, each contributing
 * one test case per public method of {@code BaseModelAction}.
 * All tests use only the public API that is shown in the problem statement
 * and avoid any mocking of library classes.
 */
public class BaseModelActionTest {

    /** Minimal concrete implementation of {@link BaseModelAction}. */
    private static class TestableBaseModelAction extends BaseModelAction {

        /** Captured warning messages (addWarn is protected in ContextAwareBase). */
        final List<String> warnedMessages = new ArrayList<>();

        /** Flag to force {@link #validPreconditions} to return false. */
        boolean forceInvalidPreconditions = false;

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            // The Model class has a public no‑arg constructor (as implied by the API).
            return new Model();
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            return !forceInvalidPreconditions;
        }

        @Override
        protected void addWarn(String msg) {
            warnedMessages.add(msg);
        }
    }

    private SaxEventInterpretationContext ctx;
    private TestableBaseModelAction action;

    @Before
    public void setUp() {
        // Context and SaxEventInterpreter are simple concrete classes; we can safely pass null for the interpreter.
        ctx = new SaxEventInterpretationContext(new Context(), null);
        action = new TestableBaseModelAction();
    }

    /**
     * Expert 1 – test for {@link BaseModelAction#begin(...)} when pre‑conditions are satisfied.
     */
    @Test
    public void testBegin_ValidPreconditions_PushesModelAndSetsFields() throws Exception {
        // Arrange
        String elementName = "testElement";
        org.xml.sax.Attributes attrs = new org.xml.sax.helpers.AttributesImpl(); // empty attrs

        // Act
        action.begin(ctx, elementName, attrs);

        // Assert
        assertFalse("inError must be false when pre‑conditions succeed", action.inError);
        assertNotNull("currentModel must be created", action.currentModel);
        assertEquals("Tag must be set to element name", elementName, action.currentModel.getTag());

        // line number should be whatever Action.getLineNumber returns for this context
        int expectedLine = Action.getLineNumber(ctx);
        assertEquals("Line number must be recorded", expectedLine, action.currentModel.getLineNumber());

        // The model stack must now contain exactly the current model
        assertFalse("Model stack must not be empty", ctx.isModelStackEmpty());
        assertSame("Top of stack must be the current model", action.currentModel, ctx.peekModel());

        // No parent because stack was empty before begin
        assertNull("parentModel must be null when no parent exists", action.parentModel);
    }

    /**
     * Expert 2 – test for {@link BaseModelAction#begin(...)} when pre‑conditions fail.
     */
    @Test
    public void testBegin_InvalidPreconditions_SetsInErrorAndLeavesStackUntouched() throws Exception {
        // Arrange
        action.forceInvalidPreconditions = true;
        String elementName = "badElement";
        org.xml.sax.Attributes attrs = new org.xml.sax.helpers.AttributesImpl();

        // Act
        action.begin(ctx, elementName, attrs);

        // Assert
        assertTrue("inError must be true when pre‑conditions fail", action.inError);
        assertNull("currentModel must remain null", action.currentModel);
        assertTrue("Model stack must stay empty", ctx.isModelStackEmpty());
    }

    /**
     * Expert 3 – test for {@link BaseModelAction#body(...)} normal operation.
     */
    @Test
    public void testBody_AppendsTextToCurrentModel() throws Exception {
        // Prepare a model by calling begin with valid pre‑conditions
        action.begin(ctx, "elem", new org.xml.sax.helpers.AttributesImpl());

        String body = "some textual content";
        action.body(ctx, body);

        assertEquals("Body text must be stored in the model", body, action.currentModel.getBodyText());
    }

    /**
     * Expert 1 – test that {@link BaseModelAction#body(...)} throws when currentModel is null.
     */
    @Test(expected = ActionException.class)
    public void testBody_NoCurrentModel_ThrowsActionException() throws Exception {
        // Directly call body without calling begin (or after a failed begin)
        action.body(ctx, "irrelevant");
    }

    /**
     * Expert 2 – test for {@link BaseModelAction#end(...)} when the action is in error mode.
     * The method should return immediately and leave the stack unchanged.
     */
    @Test
    public void testEnd_InError_DoesNothing() throws Exception {
        // Simulate error state
        action.inError = true;
        // Stack is empty at this point
        action.end(ctx, "any");

        // No change to stack
        assertTrue("Stack must remain empty when inError is true", ctx.isModelStackEmpty());
    }

    /**
     * Expert 3 – test {@link BaseModelAction#end(...)} when there is no parent model.
     * The current model must stay on the stack (no pop) and no sub‑model is added.
     */
    @Test
    public void testEnd_NoParent_DoesNotPopOrAddSubModel() throws Exception {
        // Begin creates a model and pushes it (no parent present)
        action.begin(ctx, "root", new org.xml.sax.helpers.AttributesImpl());

        // Verify initial stack size
        assertEquals("Stack should contain exactly one model before end", 1, ctx.getCopyOfModelStack().size());

        // End the element
        action.end(ctx, "root");

        // Stack must still contain the model
        assertEquals("Stack must still contain the model after end when no parent exists",
                1, ctx.getCopyOfModelStack().size());

        // The model should not have been added as a sub‑model to anything (parentModel is null)
        assertNull("parentModel should be null", action.parentModel);
    }

    /**
     * Expert 1 – test {@link BaseModelAction#end(...)} with an existing parent.
     * The current model must be added as a sub‑model to the parent and then popped.
     */
    @Test
    public void testEnd_WithParent_PopsAndAddsSubModel() throws Exception {
        // Create a parent model and push it onto the context stack before begin
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);

        // Now begin the child element
        action.begin(ctx, "child", new org.xml.sax.helpers.AttributesImpl());

        // Sanity checks
        assertNotNull("parentModel must have been set", action.parentModel);
        assertSame("parentModel must be the model we pushed", parent, action.parentModel);
        assertSame("currentModel must be on top of stack", action.currentModel, ctx.peekModel());

        // End the child element
        action.end(ctx, "child");

        // After end, the child should have been removed from the stack
        assertSame("Top of stack must be the original parent after pop", parent, ctx.peekModel());

        // Parent must contain the child as a sub‑model
        List<Model> subs = parent.getSubModels();
        assertEquals("Parent must have exactly one sub‑model", 1, subs.size());
        assertSame("The sub‑model must be the child we created", action.currentModel, subs.get(0));
    }

    /**
     * Expert 2 – test that a mismatch between the expected current model and the model
     * on top of the stack results in warning messages.
     */
    @Test
    public void testEnd_ModelMismatch_ProducesWarnings() throws Exception {
        // Begin normally – this pushes currentModel onto the stack
        action.begin(ctx, "elem", new org.xml.sax.helpers.AttributesImpl());

        // Push a *different* model on top to create a mismatch
        Model other = new Model();
        other.setTag("other");
        ctx.pushModel(other);

        // End should detect the mismatch and invoke addWarn twice
        action.end(ctx, "elem");

        // Verify that two warnings have been recorded
        assertEquals("Two warning messages should be emitted", 2, action.warnedMessages.size());

        String first = action.warnedMessages.get(0);
        String second = action.warnedMessages.get(1);
        assertTrue("First warning must contain the unexpected top‑of‑stack model",
                first.contains(other.toString()));
        assertTrue("Second warning must contain the expected current model id",
                second.contains(action.currentModel.idString()));
    }

    /**
     * Expert 3 – test that {@link BaseModelAction#validPreconditions(...)} default implementation returns true.
     */
    @Test
    public void testValidPreconditions_DefaultImplementation_ReturnsTrue() {
        // Using the concrete subclass without forcing invalid pre‑conditions
        boolean result = action.validPreconditions(ctx, "any", new org.xml.sax.helpers.AttributesImpl());
        assertTrue("Default validPreconditions should return true", result);
    }
}
