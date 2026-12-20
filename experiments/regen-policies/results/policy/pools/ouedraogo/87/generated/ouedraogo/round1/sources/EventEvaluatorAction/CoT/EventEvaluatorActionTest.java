package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Test suite for {@link EventEvaluatorAction}.
 *
 * <p>Public methods (inherited from {@link BaseModelAction} / {@link Action}) that are
 * available on {@code EventEvaluatorAction}:</p>
 * <ul>
 *   <li>void {@code begin}(SaxEventInterpretationContext, String, Attributes) throws ActionException</li>
 *   <li>void {@code body}(SaxEventInterpretationContext, String) throws ActionException</li>
 *   <li>void {@code end}(SaxEventInterpretationContext, String) throws ActionException</li>
 *   <li>String {@code toString}()</li>
 * </ul>
 *
 * <p>Protected methods that are overridden and therefore need direct testing:</p>
 * <ul>
 *   <li>boolean {@code validPreconditions}(SaxEventInterpretationContext, String, Attributes)</li>
 *   <li>Model {@code buildCurrentModel}(SaxEventInterpretationContext, String, Attributes)</li>
 * </ul>
 *
 * The tests below focus on the two overridden methods, exercising normal,
 * edge‑case and exceptional scenarios.
 */
public class EventEvaluatorActionTest {

    // -------------------------------------------------------------------------
    // Helper utilities
    // -------------------------------------------------------------------------

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * only requires a {@code Context} and a {@code SaxEventInterpreter}; both can
     * be {@code null} for the purpose of these tests because the methods under
     * test never dereference them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Convenience factory for {@link AttributesImpl} populated with the
     * attributes that {@code EventEvaluatorAction} cares about.
     *
     * @param name      value for the {@code name} attribute (may be {@code null})
     * @param className value for the {@code class} attribute (may be {@code null})
     * @return an {@link AttributesImpl} instance containing the supplied values
     */
    private AttributesImpl createAttributes(String name, String className) {
        AttributesImpl attrs = new AttributesImpl();
        if (name != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", name);
        }
        if (className != null) {
            attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        }
        return attrs;
    }

    // -------------------------------------------------------------------------
    // Tests for validPreconditions(...)
    // -------------------------------------------------------------------------

    /**
     * When both {@code name} and {@code class} attributes are supplied, the
     * pre‑condition validator should consider the configuration valid.
     */
    @Test
    public void testValidPreconditions_WithAllRequiredAttributes_ReturnsTrue() {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes("myEvaluator", "com.example.MyEvaluator");

        boolean result = action.validPreconditions(ctx, "eventEvaluator", attrs);
        assertTrue("Preconditions should be valid when required attributes are present", result);
    }

    /**
     * The {@code name} attribute is mandatory for the validator (as indicated by
     * {@code PreconditionValidator.validateNameAttribute()}).  Omitting it must
     * cause the method to return {@code false}.
     */
    @Test
    public void testValidPreconditions_MissingNameAttribute_ReturnsFalse() {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        // Only class attribute is provided
        AttributesImpl attrs = createAttributes(null, "com.example.MyEvaluator");

        boolean result = action.validPreconditions(ctx, "eventEvaluator", attrs);
        assertFalse("Preconditions should be invalid when the name attribute is missing", result);
    }

    /**
     * Supplying an empty string for the {@code name} attribute is treated as an
     * invalid value by the validator – the method must return {@code false}.
     */
    @Test
    public void testValidPreconditions_EmptyNameAttribute_ReturnsFalse() {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes("", "com.example.MyEvaluator");

        boolean result = action.validPreconditions(ctx, "eventEvaluator", attrs);
        assertFalse("Preconditions should be invalid when the name attribute is empty", result);
    }

    // -------------------------------------------------------------------------
    // Tests for buildCurrentModel(...)
    // -------------------------------------------------------------------------

    /**
     * Normal case – both {@code name} and {@code class} attributes are present.
     * The method must return a fresh {@link EventEvaluatorModel} with the same
     * values set.
     */
    @Test
    public void testBuildCurrentModel_WithAllAttributes_PopulatesModel() {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String expectedName = "myEvaluator";
        String expectedClass = "com.example.MyEvaluator";
        AttributesImpl attrs = createAttributes(expectedName, expectedClass);

        Model model = action.buildCurrentModel(ctx, "eventEvaluator", attrs);

        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        // The NamedComponentModel API (not shown) defines getName() / getClassName()
        // – we use reflection to avoid compile‑time dependency on those methods.
        try {
            java.lang.reflect.Method getName = eem.getClass().getMethod("getName");
            java.lang.reflect.Method getClassName = eem.getClass().getMethod("getClassName");
            assertEquals(expectedName, getName.invoke(eem));
            assertEquals(expectedClass, getClassName.invoke(eem));
        } catch (Exception e) {
            fail("Reflection on EventEvaluatorModel failed: " + e);
        }
    }

    /**
     * Edge case – the {@code class} attribute is omitted.  The resulting model
     * must contain a {@code null} class name while still preserving the provided
     * {@code name}.
     */
    @Test
    public void testBuildCurrentModel_MissingClassAttribute_NameIsSet_ClassIsNull() {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String expectedName = "onlyNameEvaluator";
        AttributesImpl attrs = createAttributes(expectedName, null);

        Model model = action.buildCurrentModel(ctx, "eventEvaluator", attrs);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        try {
            java.lang.reflect.Method getName = eem.getClass().getMethod("getName");
            java.lang.reflect.Method getClassName = eem.getClass().getMethod("getClassName");
            assertEquals(expectedName, getName.invoke(eem));
            assertNull("Class name should be null when the attribute is missing", getClassName.invoke(eem));
        } catch (Exception e) {
            fail("Reflection on EventEvaluatorModel failed: " + e);
        }
    }

    /**
     * Edge case – both attributes are missing.  The model should still be created
     * (the framework allows a later configuration step to fill the values) and
     * both fields must be {@code null}.
     */
    @Test
    public void testBuildCurrentModel_NoAttributes_BothFieldsNull() {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = createAttributes(null, null);

        Model model = action.buildCurrentModel(ctx, "eventEvaluator", attrs);
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        try {
            java.lang.reflect.Method getName = eem.getClass().getMethod("getName");
            java.lang.reflect.Method getClassName = eem.getClass().getMethod("getClassName");
            assertNull("Name should be null when attribute is missing", getName.invoke(eem));
            assertNull("Class name should be null when attribute is missing", getClassName.invoke(eem));
        } catch (Exception e) {
            fail("Reflection on EventEvaluatorModel failed: " + e);
        }
    }

    /**
     * Verify that each invocation returns a distinct model instance (no caching).
     */
    @Test
    public void testBuildCurrentModel_MultipleCalls_ReturnDifferentInstances() {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs1 = createAttributes("first", "com.example.First");
        AttributesImpl attrs2 = createAttributes("second", "com.example.Second");

        Model model1 = action.buildCurrentModel(ctx, "eventEvaluator", attrs1);
        Model model2 = action.buildCurrentModel(ctx, "eventEvaluator", attrs2);

        assertNotSame("Each call must produce a new model instance", model1, model2);
    }

    // -------------------------------------------------------------------------
    // Tests for inherited public methods (basic sanity checks)
    // -------------------------------------------------------------------------

    /**
     * The {@code begin} method in {@link BaseModelAction} ultimately delegates to
     * {@code validPreconditions} and {@code buildCurrentModel}.  This test ensures
     * that no unexpected exception is thrown when the pre‑conditions are satisfied.
     */
    @Test
    public void testBegin_WithValidAttributes_DoesNotThrow() throws ActionException {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes("validName", "com.example.ValidClass");

        // No exception means the method behaved as expected.
        action.begin(ctx, "eventEvaluator", attrs);
    }

    /**
     * When pre‑conditions are not satisfied, {@code begin} must still complete
     * without propagating an exception (the framework records the error internally).
     * We verify this behaviour by providing an invalid attribute set.
     */
    @Test
    public void testBegin_WithInvalidAttributes_DoesNotThrow() throws ActionException {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        // Missing required name attribute → invalid pre‑conditions.
        AttributesImpl attrs = createAttributes(null, "com.example.SomeClass");

        action.begin(ctx, "eventEvaluator", attrs);
        // No assertion – the important part is that no ActionException is thrown.
    }

    /**
     * The {@code body} method is a no‑op in {@link BaseModelAction}.  This test
     * confirms that calling it does not modify the model stack nor throws.
     */
    @Test
    public void testBody_NoOperation() throws ActionException {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // The body text is irrelevant for this action.
        action.body(ctx, "some body text");
        // No exception and no state change expected.
        assertTrue("Model stack should remain empty after body()", ctx.isModelStackEmpty());
    }

    /**
     * The {@code end} method should pop the model that was pushed by {@code begin}
     * (if any).  We verify that after a successful {@code begin} the stack is
     * empty again after {@code end}.
     */
    @Test
    public void testEnd_PopsModel() throws ActionException {
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes("evaluator", "com.example.Evaluator");

        // begin pushes a model onto the stack
        action.begin(ctx, "eventEvaluator", attrs);
        assertFalse("Model stack should contain a model after begin()", ctx.isModelStackEmpty());

        // end should pop it
        action.end(ctx, "eventEvaluator");
        assertTrue("Model stack should be empty after end()", ctx.isModelStackEmpty());
    }
}
