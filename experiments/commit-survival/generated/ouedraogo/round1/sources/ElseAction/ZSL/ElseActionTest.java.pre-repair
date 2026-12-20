package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link ElseAction}.
 *
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Pre‑condition validation with zero attributes (expected to succeed).</li>
 *   <li>Pre‑condition validation with unexpected attributes (expected to fail).</li>
 *   <li>Model creation – the {@code buildCurrentModel} method must return an {@link ElseModel}.</li>
 *   <li>Integration of {@code begin} (inherited from {@link BaseModelAction}) – a successful {@code begin}
 *       must push an {@link ElseModel} onto the {@link SaxEventInterpretationContext} model stack.</li>
 * </ul>
 * </p>
 *
 * <p>
 * No mocking frameworks are used; all objects are instantiated directly using the public
 * constructors supplied by the Logback API.
 * </p>
 */
public class ElseActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ElseAction}
     * visible for direct testing.
     */
    private static class TestableElseAction extends ElseAction {
        boolean invokeValidPreconditions(SaxEventInterpretationContext ctx,
                                         String name,
                                         AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Verifies that {@code validPreconditions} returns {@code true}
     * when the element has **no** attributes (the only allowed case for <else>).
     */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        TestableElseAction action = new TestableElseAction();
        // an empty AttributesImpl represents zero attributes
        AttributesImpl emptyAttrs = new AttributesImpl();

        boolean result = action.invokeValidPreconditions(null, "else", emptyAttrs);
        assertTrue("ElseAction should accept elements with zero attributes", result);
    }

    /**
     * Verifies that {@code validPreconditions} returns {@code false}
     * when the element carries any attribute (e.g., an unexpected {@code id} attribute).
     */
    @Test
    public void testValidPreconditionsWithUnexpectedAttributes() {
        TestableElseAction action = new TestableElseAction();

        // Create an AttributesImpl with a single dummy attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "someValue");

        boolean result = action.invokeValidPreconditions(null, "else", attrs);
        assertFalse("ElseAction must reject elements that have attributes", result);
    }

    /**
     * Ensures that {@code buildCurrentModel} creates an instance of {@link ElseModel}.
     */
    @Test
    public void testBuildCurrentModelCreatesElseModel() {
        TestableElseAction action = new TestableElseAction();
        AttributesImpl attrs = new AttributesImpl(); // attributes are irrelevant for model creation

        Model model = action.invokeBuildCurrentModel(null, "else", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model must be an instance of ElseModel", model instanceof ElseModel);
    }

    /**
     * Integration test for the {@code begin} method inherited from {@link BaseModelAction}.
     *
     * <p>
     * When the pre‑conditions are satisfied, {@code begin} should:
     * <ol>
     *   <li>create an {@link ElseModel} via {@code buildCurrentModel},</li>
     *   <li>push it onto the {@link SaxEventInterpretationContext} model stack.</li>
     * </ol>
     * </p>
     */
    @Test
    public void testBeginPushesElseModelWhenPreconditionsAreMet() throws Exception {
        ElseAction action = new ElseAction();

        // Use a real SaxEventInterpretationContext with a null context and interpreter.
        // The constructor tolerates null values for the purpose of this unit test.
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(null, null);

        // Ensure the model stack is initially empty.
        assertTrue("Model stack should start empty", interpretationContext.isModelStackEmpty());

        // Call begin with a name and an empty attribute list (valid case).
        AttributesImpl emptyAttrs = new AttributesImpl();
        action.begin(interpretationContext, "else", emptyAttrs);

        // After a successful begin the stack must contain exactly one model.
        assertFalse("Model stack must contain a model after begin", interpretationContext.isModelStackEmpty());

        Model topModel = interpretationContext.peekModel();
        assertNotNull("Top model on stack must not be null", topModel);
        assertTrue("Top model must be an ElseModel", topModel instanceof ElseModel);
    }

    /**
     * Integration test for the {@code begin} method when pre‑conditions fail.
     *
     * <p>
     * The method should **not** push any model onto the stack if validation fails.
     * </p>
     */
    @Test
    public void testBeginDoesNotPushModelWhenPreconditionsFail() throws Exception {
        ElseAction action = new ElseAction();

        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(null, null);

        // Attributes containing an unexpected attribute – validation must fail.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "unexpected", "unexpected", "CDATA", "value");

        // Call begin; it should swallow the invalid element without pushing a model.
        action.begin(interpretationContext, "else", attrs);

        // The model stack must remain empty.
        assertTrue("Model stack should stay empty when preconditions are invalid",
                interpretationContext.isModelStackEmpty());
    }
}
