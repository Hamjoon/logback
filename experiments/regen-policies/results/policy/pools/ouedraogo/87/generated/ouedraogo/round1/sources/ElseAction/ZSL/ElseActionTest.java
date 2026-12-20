package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.joran.spi.ActionException;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.joran.action.ActionException;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElseActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The real Logback implementation expects a non‑null {@link ch.qos.logback.core.Context}
     * and {@link SaxEventInterpreter}, but for the purpose of these unit tests the
     * {@code ElseAction} logic does not touch those fields, so {@code null} is safe.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditionsShouldReturnTrueWhenNoAttributes() {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // no attributes

        boolean result = action.validPreconditions(ctx, "else", emptyAttrs);
        assertTrue("validPreconditions must be true when there are no attributes", result);
    }

    @Test
    public void validPreconditionsShouldReturnFalseWhenAttributesArePresent() {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ctx, "else", attrs);
        assertFalse("validPreconditions must be false when attributes are supplied", result);
    }

    @Test
    public void buildCurrentModelShouldReturnAnElseModelInstance() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // The method is protected – use reflection to invoke it.
        java.lang.reflect.Method method = ElseAction.class
                .getDeclaredMethod("buildCurrentModel", SaxEventInterpretationContext.class, String.class, Attributes.class);
        method.setAccessible(true);
        Object result = method.invoke(action, ctx, "else", emptyAttrs);

        assertNotNull("buildCurrentModel must not return null", result);
        assertThat("Returned model must be an instance of ElseModel", result, instanceOf(ElseModel.class));
    }

    @Test
    public void beginShouldPushElseModelWhenPreconditionsAreValid() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // Ensure the model stack is initially empty.
        assertTrue("Model stack must be empty before begin()", ctx.isModelStackEmpty());

        // Call begin – this is the public API defined in BaseModelAction.
        action.begin(ctx, "else", emptyAttrs);

        // After a successful begin the stack must contain exactly one model,
        // and that model must be an ElseModel.
        assertFalse("Model stack must not be empty after begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top model on the stack must not be null", top);
        assertThat("Top model must be an ElseModel", top, instanceOf(ElseModel.class));
    }

    @Test
    public void beginShouldNotPushModelWhenPreconditionsAreInvalid() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "unexpected", "unexpected", "CDATA", "value");

        // Pre‑condition is invalid – begin should simply return without touching the stack.
        action.begin(ctx, "else", attrs);

        assertTrue("Model stack must remain empty when preconditions are invalid",
                ctx.isModelStackEmpty());
    }

    @Test
    public void bodyAndEndDoNotThrow() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // body() and end() are no‑ops in BaseModelAction; they should not throw.
        try {
            action.body(ctx, "some text");
            action.end(ctx, "else");
        } catch (ActionException e) {
            fail("body() or end() threw an unexpected ActionException: " + e.getMessage());
        }
    }

    @Test
    public void toStringDoesNotReturnNull() {
        ElseAction action = new ElseAction();
        String s = action.toString();
        assertNotNull("toString() must not return null", s);
    }
}
