package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ThenActionTest {

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}.
     * The constructor requires a {@link ch.qos.logback.core.Context} and a
     * {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}. For the
     * purpose of these unit tests neither of them is used, therefore we can
     * safely pass {@code null}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code true} when the
     * element has **no** attributes (the expected case for a <then> element).
     */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes emptyAttrs = new AttributesImpl(); // zero attributes

        boolean result = action.validPreconditions(ctx, "then", emptyAttrs);
        assertTrue("validPreconditions should return true when there are no attributes", result);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code false} when at least
     * one attribute is present. The {@link PreconditionValidator} is configured
     * to accept *zero* attributes only, so any extra attribute makes the
     * validation fail.
     */
    @Test
    public void testValidPreconditionsWithExtraAttribute() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "unexpected", "unexpected", "CDATA", "value");

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertFalse("validPreconditions should return false when unexpected attributes are present", result);
    }

    /**
     * The {@code buildCurrentModel} method must create a fresh {@link ThenModel}
     * instance and return it as a {@link Model}. This test checks the concrete
     * type, that the returned object is not {@code null}, and that it behaves
     * like a normal {@link Model} (e.g., it can be added to the model stack).
     */
    @Test
    public void testBuildCurrentModelCreatesThenModel() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model model = action.buildCurrentModel(ctx, "then", new AttributesImpl());

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of ThenModel",
                model instanceof ThenModel);
    }

    /**
     * Integration‑style test that mimics the typical usage of a {@link ThenAction}
     * inside the Joran parsing process:
     *
     * <ul>
     *   <li>Call {@code validPreconditions} – it must succeed for an empty attribute set.</li>
     *   <li>Call {@code buildCurrentModel} – it must produce a {@link ThenModel}.</li>
     *   <li>Push the model onto the {@link SaxEventInterpretationContext} stack and verify the stack state.</li>
     * </ul>
     *
     * This does not rely on the (unavailable) implementation of {@code BaseModelAction.begin},
     * but it demonstrates that the two protected methods cooperate correctly.
     */
    @Test
    public void testModelStackInteraction() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // 1. Preconditions must be satisfied (empty attributes)
        Attributes emptyAttrs = new AttributesImpl();
        assertTrue(action.validPreconditions(ctx, "then", emptyAttrs));

        // 2. Build the model
        Model thenModel = action.buildCurrentModel(ctx, "then", emptyAttrs);
        assertTrue(thenModel instanceof ThenModel);

        // 3. Simulate the part of BaseModelAction.begin that pushes the model onto the stack
        ctx.pushModel(thenModel);

        // Verify that the model is now at the top of the stack
        Model peeked = ctx.peekModel();
        assertSame("The model on top of the stack should be the one we just pushed",
                thenModel, peeked);

        // Verify that the stack is not empty
        assertFalse("Model stack should not be empty after push", ctx.isModelStackEmpty());

        // Pop and ensure we retrieve the same instance
        Model popped = ctx.popModel();
        assertSame("Popped model should be identical to the pushed model", thenModel, popped);
        assertTrue("Model stack should be empty after pop", ctx.isModelStackEmpty());
    }
}
