package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookAction}.
 *
 * The suite follows the steps described in the task:
 *
 * 1. List public (inherited) methods.
 * 2. Provide a basic test for each method.
 * 3. Identify edge‑case / exception scenarios.
 * 4. Add tests that target those scenarios.
 * 5. Merge everything into a single test class.
 *
 * Only classes that appear in the supplied source or in the listed
 * dependency signatures are used. No mocking framework is employed;
 * a tiny concrete subclass is created to expose the protected methods
 * for direct testing.
 */
public class ShutdownHookActionTest {

    /* ---------------------------------------------------------------------- */
    /* 1. PUBLIC (inherited) methods of ShutdownHookAction                    */
    /* ---------------------------------------------------------------------- */
    //
    // From BaseModelAction (which extends Action):
    //   public void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
    //   public void body(SaxEventInterpretationContext, String) throws ActionException
    //   public void end(SaxEventInterpretationContext, String) throws ActionException
    //
    // The class itself overrides (protected):
    //   protected boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)
    //   protected Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)
    //
    // The test suite focuses on the two overridden methods because the
    // inherited ones delegate to them and their behaviour is covered
    // indirectly via the {@code begin} test.

    /* ---------------------------------------------------------------------- */
    /* Helper subclass – makes protected methods accessible for testing       */
    /* ---------------------------------------------------------------------- */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean invokeValidPreconditions(SaxEventInterpretationContext ctx,
                                          String name,
                                          AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 2. BASIC test cases                                                   */
    /* ---------------------------------------------------------------------- */

    /** Basic test for {@code validPreconditions}. It should always return true. */
    @Test
    public void testValidPreconditionsAlwaysTrue() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        AttributesImpl attrs = new AttributesImpl(); // empty attributes
        boolean result = action.invokeValidPreconditions(null, "shutdownHook", attrs);
        assertTrue("validPreconditions should always return true", result);
    }

    /** Basic test for {@code buildCurrentModel} with a proper class attribute. */
    @Test
    public void testBuildCurrentModelCreatesShutdownHookModel() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        // prepare Attributes with a CLASS_ATTRIBUTE entry
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyHook");

        Model model = action.invokeBuildCurrentModel(null, "shutdownHook", attrs);

        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);

        // Verify that the className property was set correctly (via reflection)
        Field classNameField = ShutdownHookModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        Object classNameValue = classNameField.get(model);
        assertEquals("com.example.MyHook", classNameValue);
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Edge‑case / exception scenarios                                      */
    /* ---------------------------------------------------------------------- */

    /**
     * Edge case: the attribute map does not contain the {@code class}
     * attribute. The resulting model should have a {@code null} className.
     */
    @Test
    public void testBuildCurrentModelMissingClassAttribute() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        // empty attributes – no CLASS_ATTRIBUTE present
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.invokeBuildCurrentModel(null, "shutdownHook", attrs);
        assertNotNull("Model must not be null even when class attribute is missing", model);
        assertTrue(model instanceof ShutdownHookModel);

        // className should be null
        Field classNameField = ShutdownHookModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        Object classNameValue = classNameField.get(model);
        assertNull("className should be null when CLASS_ATTRIBUTE is absent", classNameValue);
    }

    /**
     * Edge case: the attribute map contains an empty string for the class attribute.
     * The model should store the empty string (not {@code null}).
     */
    @Test
    public void testBuildCurrentModelEmptyClassAttribute() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", ""); // empty value

        Model model = action.invokeBuildCurrentModel(null, "shutdownHook", attrs);
        assertNotNull(model);
        assertTrue(model instanceof ShutdownHookModel);

        Field classNameField = ShutdownHookModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        Object classNameValue = classNameField.get(model);
        assertEquals("Empty class attribute should be stored as empty string",
                "", classNameValue);
    }

    /**
     * Exception scenario: passing {@code null} for the {@code Attributes}
     * argument should result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelNullAttributesThrowsNPE() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        // The method is expected to call attributes.getValue(...), which
        // will throw NPE when attributes is null.
        action.invokeBuildCurrentModel(null, "shutdownHook", null);
    }

    /* ---------------------------------------------------------------------- */
    /* 4. Integration test using the public {@code begin} method               */
    /* ---------------------------------------------------------------------- */

    /**
     * The {@code begin} method (inherited from {@link BaseModelAction})
     * should push the created {@link ShutdownHookModel} onto the model
     * stack of the {@link SaxEventInterpretationContext}.
     *
     * This test verifies the whole flow:
     *   - {@code begin} calls {@code validPreconditions} (always true)
     *   - {@code begin} calls {@code buildCurrentModel}
     *   - the resulting model is pushed onto the context stack
     */
    @Test
    public void testBeginPushesModelOntoContextStack() {
        // Minimal (null) context and interpreter – they are not used by the
        // implementation of BaseModelAction for this particular action.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        ShutdownHookAction action = new ShutdownHookAction();

        // Prepare attributes with a class name
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Hook");

        try {
            action.begin(ctx, "shutdownHook", attrs);
        } catch (Exception e) {
            fail("begin should not throw an exception: " + e);
        }

        // After begin, the top of the model stack must be a ShutdownHookModel
        Model top = ctx.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("Top model should be a ShutdownHookModel", top instanceof ShutdownHookModel);

        // Verify className again using reflection
        try {
            Field classNameField = ShutdownHookModel.class.getDeclaredField("className");
            classNameField.setAccessible(true);
            Object classNameValue = classNameField.get(top);
            assertEquals("com.example.Hook", classNameValue);
        } catch (ReflectiveOperationException roe) {
            fail("Reflection failed while checking className: " + roe);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 5. Basic sanity test for the inherited {@code body} and {@code end}    */
    /* ---------------------------------------------------------------------- */

    /**
     * The default implementation of {@code body} and {@code end} in
     * {@link BaseModelAction} does nothing and must not throw.
     */
    @Test
    public void testBodyAndEndDoNotThrow() {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        try {
            action.body(ctx, "some text");
            action.end(ctx, "shutdownHook");
        } catch (Exception e) {
            fail("body/end should not throw any exception, but got: " + e);
        }
    }
}
