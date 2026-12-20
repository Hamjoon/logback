package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.EmptyStackException;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link ImplicitModelAction}.
 *
 * The tests cover:
 *   • normal behaviour of begin/body/end,
 *   • edge‑cases such as null attributes, missing begin,
 *   • mismatched model handling,
 *   • warning/error paths when no parent model exists.
 */
public class ImplicitModelActionTest {

    /** Minimal stub implementation of the Logback interpreter – it does nothing but satisfies the constructor. */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        // No methods are required for the tests.
    }

    /** Helper to create a fresh context with a dummy interpreter (no real Context needed). */
    private SaxEventInterpretationContext newContext() {
        // Both arguments may be null – the tests never use the Context or interpreter.
        return new SaxEventInterpretationContext(null, new DummySaxEventInterpreter());
    }

    /* --------------------------------------------------------------- */
    /* 1.  begin() – normal flow                                        */
    /* --------------------------------------------------------------- */
    @Test
    public void beginCreatesImplicitModelAndPushesIt() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyClass");

        action.begin(ctx, "myTag", attrs);

        Model top = ctx.peekModel();
        assertNotNull("A model must be on the context stack after begin()", top);
        assertTrue("The model must be an ImplicitModel", top instanceof ImplicitModel);
        assertEquals("Tag must be stored in the model", "myTag", top.getTag());

        // internal stack must contain exactly one element
        assertEquals("Internal stack size after begin()", 1, action.currentImplicitModelStack.size());
    }

    /* --------------------------------------------------------------- */
    /* 2.  begin() – class attribute is missing (null)                  */
    /* --------------------------------------------------------------- */
    @Test
    public void beginWithNullClassAttributeWorks() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        action.begin(ctx, "tagWithoutClass", attrs);

        Model top = ctx.peekModel();
        assertNotNull(top);
        assertEquals("tagWithoutClass", top.getTag());
    }

    /* --------------------------------------------------------------- */
    /* 3.  begin() – attributes argument is null (should NPE)          */
    /* --------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void beginWithNullAttributesThrowsNPE() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newContext();

        // Passing null for Attributes must cause a NPE because the method dereferences it.
        action.begin(ctx, "anyTag", null);
    }

    /* --------------------------------------------------------------- */
    /* 4.  body() – normal flow                                          */
    /* --------------------------------------------------------------- */
    @Test
    public void bodyAppendsTextToCurrentImplicitModel() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        action.begin(ctx, "testTag", attrs);

        String body = "some body text";
        action.body(ctx, body);

        Model model = ctx.peekModel();
        assertEquals("The body text must be stored in the model", body, model.getBodyText());
    }

    /* --------------------------------------------------------------- */
    /* 5.  body() – called without a preceding begin (EmptyStack)      */
    /* --------------------------------------------------------------- */
    @Test(expected = EmptyStackException.class)
    public void bodyWithoutBeginThrowsEmptyStackException() {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newContext();

        action.body(ctx, "orphan body");
    }

    /* --------------------------------------------------------------- */
    /* 6.  end() – normal flow with a parent model                      */
    /* --------------------------------------------------------------- */
    @Test
    public void endAddsImplicitModelToParentWhenParentExists() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newContext();

        // 1) push a parent model onto the context stack
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);

        // 2) begin the implicit element
        Attributes attrs = Mockito.mock(Attributes.class);
        action.begin(ctx, "child", attrs);
        action.body(ctx, "child body");

        // 3) finish the element
        action.end(ctx, "child");

        // Parent must now contain the implicit model as a sub‑model
        assertEquals("Parent should have exactly one sub‑model", 1, parent.getSubModels().size());
        Model child = parent.getSubModels().get(0);
        assertTrue("Sub‑model must be an ImplicitModel", child instanceof ImplicitModel);
        assertEquals("Child tag must be preserved", "child", child.getTag());
        assertEquals("Child body must be preserved", "child body", child.getBodyText());

        // The action’s internal stack must be empty after a successful end()
        assertTrue("Internal stack must be empty after end()", action.currentImplicitModelStack.isEmpty());
    }

    /* --------------------------------------------------------------- */
    /* 7.  end() – no parent model (warning path)                       */
    /* --------------------------------------------------------------- */
    @Test
    public void endWithoutParentLogsWarningsButDoesNotFail() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        action.begin(ctx, "orphan", attrs);

        // No parent model was pushed onto the context.
        action.end(ctx, "orphan");

        // After end, the internal stack must be empty and the context stack must also be empty.
        assertTrue("Internal stack must be empty", action.currentImplicitModelStack.isEmpty());
        assertTrue("Interpretation context model stack must be empty", ctx.isModelStackEmpty());
        // The warnings are sent to the status manager – we cannot inspect them without a real Context,
        // but the absence of an exception proves the code path was exercised.
    }

    /* --------------------------------------------------------------- */
    /* 8.  end() – mismatched model (error path)                        */
    /* --------------------------------------------------------------- */
    @Test
    public void endDetectsMismatchedModelAndLeavesStackIntact() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newContext();

        // Begin creates and pushes an ImplicitModel.
        Attributes attrs = Mockito.mock(Attributes.class);
        action.begin(ctx, "first", attrs);

        // Push a *different* model on top of the context stack to force a mismatch.
        Model other = new Model();
        other.setTag("other");
        ctx.pushModel(other);

        // Invoke end – it should notice the mismatch, log an error and return early.
        action.end(ctx, "first");

        // The internal stack must still contain the original implicit model.
        assertEquals("Internal stack must still contain the implicit model after mismatch",
                1, action.currentImplicitModelStack.size());

        // The top of the context stack must still be the “other” model.
        assertEquals("Context stack top must be the mismatched model",
                other, ctx.peekModel());
    }

    /* --------------------------------------------------------------- */
    /* 9.  end() – called without a preceding begin (EmptyStack)       */
    /* --------------------------------------------------------------- */
    @Test(expected = EmptyStackException.class)
    public void endWithoutBeginThrowsEmptyStackException() throws Exception {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newContext();

        action.end(ctx, "missing");
    }
}
