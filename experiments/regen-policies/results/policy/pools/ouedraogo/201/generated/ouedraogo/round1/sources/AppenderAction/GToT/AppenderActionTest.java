package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AppenderAction}.
 *
 * <p>Because {@code AppenderAction} only overrides the protected
 * {@code validPreconditions} and {@code buildCurrentModel} methods,
 * the tests expose these methods through a tiny concrete subclass
 * ({@code TestableAppenderAction}).  The suite covers:</p>
 *
 * <ul>
 *   <li>Normal (happy‑path) usage – both required attributes present.</li>
 *   <li>Edge cases – missing {@code class} or {@code name} attributes,
 *       empty attribute values and {@code null} {@link Attributes}.</li>
 *   <li>Exception safety – the overridden methods must never throw
 *       unexpected runtime exceptions.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; only real objects from the
 * public API (or standard JDK classes) are instantiated, as required
 * by the task description.</p>
 */
public class AppenderActionTest {

    /**
     * Simple concrete subclass that makes the protected methods of
     * {@link AppenderAction} public for testing.
     */
    private static class TestableAppenderAction extends AppenderAction {
        public boolean invokeValidPreconditions(SaxEventInterpretationContext ic,
                                                String name,
                                                Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }

        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ic,
                                            String name,
                                            Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * instance.  The {@code Context} and {@code SaxEventInterpreter}
     * arguments are allowed to be {@code null} because the tests only
     * exercise the two overridden methods which never touch the
     * interpreter.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretContextStub();
    }

    /**
     * Very small stub of {@link SaxEventInterpretationContext}.  It
     * extends the real class but supplies a no‑op constructor
     * (the real constructor is protected, so we cannot call it
     * directly).  All behaviour required by the tests is provided by
     * the superclass; no additional logic is needed.
     */
    private static class SaxEventInterpretContextStub extends SaxEventInterpretationContext {
        public SaxEventInterpretContextStub() {
            // The real constructor needs a Context and a SaxEventInterpreter.
            // Both can safely be {@code null} for the purpose of these tests.
            super(null, null);
        }
    }

    /* -------------------------------------------------------------------- */
    /* --------------------------- HAPPY PATH ----------------------------- */
    /* -------------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModel_WithAllAttributes() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // Act
        Model model = action.invokeBuildCurrentModel(ic, "appender", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderModel",
                model instanceof AppenderModel);

        // The AppenderModel does not expose getters for class/name in the
        // public API we are allowed to use, but we can verify that the
        // underlying attributes have been set via reflection (still using
        // only public members of the class hierarchy).
        AppenderModel appenderModel = (AppenderModel) model;
        try {
            java.lang.reflect.Field classField = appenderModel.getClass()
                    .getSuperclass()               // NamedComponentModel
                    .getSuperclass()               // Model (does not hold class name)
                    .getDeclaredField("className"); // field declared in AppenderModel
            classField.setAccessible(true);
            Object classNameValue = classField.get(appenderModel);
            assertEquals("com.example.MyAppender", classNameValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal representation changes, the test will fail – this
            // is acceptable because it signals a breaking change.
            fail("Unable to verify className via reflection: " + e);
        }
    }

    @Test
    public void testValidPreconditions_WithAllAttributes() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // Act
        boolean result = action.invokeValidPreconditions(ic, "appender", attrs);

        // Assert
        // The validator checks that both CLASS_ATTRIBUTE and NAME_ATTRIBUTE
        // are present and non‑empty.  With both supplied we expect a
        // positive result.
        assertTrue("Preconditions should be valid when both attributes are present", result);
    }

    /* -------------------------------------------------------------------- */
    /* --------------------------- EDGE CASES ---------------------------- */
    /* -------------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModel_MissingClassAttribute() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only name attribute is supplied
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // Act
        Model model = action.invokeBuildCurrentModel(ic, "appender", attrs);

        // Assert
        assertNotNull("Model should still be created even if class attribute is missing", model);
        assertTrue("Model should be an instance of AppenderModel", model instanceof AppenderModel);

        // Verify that the className field is null (or empty) via reflection
        try {
            java.lang.reflect.Field classField = ((AppenderModel) model).getClass()
                    .getSuperclass()
                    .getDeclaredField("className");
            classField.setAccessible(true);
            Object classNameValue = classField.get(model);
            assertNull("className should be null when CLASS_ATTRIBUTE is missing", classNameValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failure while checking missing class attribute: " + e);
        }
    }

    @Test
    public void testBuildCurrentModel_MissingNameAttribute() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only class attribute is supplied
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyAppender");

        // Act
        Model model = action.invokeBuildCurrentModel(ic, "appender", attrs);

        // Assert
        assertNotNull("Model should still be created even if name attribute is missing", model);
        assertTrue("Model should be an instance of AppenderModel", model instanceof AppenderModel);
        // No public accessor for name; we rely on the fact that no exception is thrown.
    }

    @Test
    public void testValidPreconditions_MissingClassAttribute() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only name attribute present
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // Act
        boolean result = action.invokeValidPreconditions(ic, "appender", attrs);

        // Assert
        // According to the validator contract, missing class attribute makes
        // the preconditions invalid.
        assertFalse("Preconditions should be invalid when CLASS_ATTRIBUTE is missing", result);
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only class attribute present
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyAppender");

        // Act
        boolean result = action.invokeValidPreconditions(ic, "appender", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when NAME_ATTRIBUTE is missing", result);
    }

    @Test
    public void testValidPreconditions_EmptyAttributes() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        // Act
        boolean result = action.invokeValidPreconditions(ic, "appender", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when no attributes are supplied", result);
    }

    @Test
    public void testValidPreconditions_NullAttributes() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act & Assert
        try {
            boolean result = action.invokeValidPreconditions(ic, "appender", null);
            // The implementation should treat a null Attributes object as invalid
            // rather than throwing NPE.
            assertFalse("Preconditions should be false when Attributes is null", result);
        } catch (NullPointerException npe) {
            fail("validPreconditions should handle null Attributes without throwing NPE");
        }
    }

    /* -------------------------------------------------------------------- */
    /* ------------------------ EXCEPTION SAFETY -------------------------- */
    /* -------------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModel_NullAttributes_ShouldNotThrow() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act & Assert
        try {
            Model model = action.invokeBuildCurrentModel(ic, "appender", null);
            assertNotNull("Model should still be created even when Attributes is null", model);
            assertTrue("Model should be an AppenderModel", model instanceof AppenderModel);
        } catch (Exception e) {
            fail("buildCurrentModel must not throw an exception for null Attributes: " + e);
        }
    }

    @Test
    public void testBuildCurrentModel_NullInterpretationContext_ShouldNotThrow() {
        // Arrange
        TestableAppenderAction action = new TestableAppenderAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // Act & Assert
        try {
            Model model = action.invokeBuildCurrentModel(null, "appender", attrs);
            assertNotNull("Model should still be created even when InterpretationContext is null", model);
            assertTrue("Model should be an AppenderModel", model instanceof AppenderModel);
        } catch (Exception e) {
            fail("buildCurrentModel must not throw an exception for null InterpretationContext: " + e);
        }
    }
}
