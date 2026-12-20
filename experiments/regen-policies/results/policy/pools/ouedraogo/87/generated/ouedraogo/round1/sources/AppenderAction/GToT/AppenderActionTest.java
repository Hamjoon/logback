package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderAction}.
 *
 * The suite covers:
 *   1. Extraction of the public API (only the inherited public methods are visible – the class itself
 *      contributes the protected {@code validPreconditions} and {@code buildCurrentModel}).
 *   2. Basic happy‑path tests for both protected methods (accessed via reflection).
 *   3. Edge‑case / error‑scenario tests (missing attributes, null values, null {@code Attributes}
 *      object, etc.).
 *
 * No external libraries other than JUnit‑4, Hamcrest and Mockito are used, and **no mocking of
 * abstract classes or interfaces** from the Logback API is performed – only concrete classes
 * {@code Context} and {@code SaxEventInterpreter} are mocked.
 */
public class AppenderActionTest {

    private AppenderAction action;
    private SaxEventInterpretationContext ic;

    @Before
    public void setUp() {
        // Create a real AppenderAction instance
        action = new AppenderAction();

        // Mock the required concrete collaborators
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Build a minimal interpretation context – the constructor needs a Context and a SaxEventInterpreter
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Helper that invokes the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(String elementName, Attributes attrs) throws Exception {
        java.lang.reflect.Method m = AppenderAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ic, elementName, attrs);
    }

    /**
     * Helper that invokes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(String elementName, Attributes attrs) throws Exception {
        java.lang.reflect.Method m = AppenderAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ic, elementName, attrs);
    }

    // -------------------------------------------------------------------------
    // 1. PUBLIC METHODS (inherited) – sanity checks that they are callable.
    // -------------------------------------------------------------------------

    @Test
    public void testBeginDoesNotThrowWhenPreconditionsAreValid() throws ActionException {
        // Arrange – a well‑formed attribute set
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "MY_APPENDER");

        // Act – calling the public begin() method (which internally calls validPreconditions)
        action.begin(ic, "appender", attrs);

        // Assert – no exception means the precondition check passed and the model was pushed.
        // The model stack should now contain an AppenderModel.
        Model top = ic.peekModel();
        assertNotNull("Model stack must contain a model after begin()", top);
        assertTrue("Model must be an instance of AppenderModel", top instanceof AppenderModel);
    }

    @Test(expected = ActionException.class)
    public void testBeginThrowsWhenPreconditionsAreInvalid() throws ActionException {
        // Arrange – missing CLASS_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "MY_APPENDER");

        // Act – this should raise an ActionException because preconditions fail
        action.begin(ic, "appender", attrs);
    }

    // -------------------------------------------------------------------------
    // 2. BASIC FUNCTIONALITY OF PROTECTED METHODS (via reflection)
    // -------------------------------------------------------------------------

    @Test
    public void testValidPreconditions_HappyPath() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "MY_APPENDER");

        boolean result = invokeValidPreconditions("appender", attrs);
        assertTrue("validPreconditions should return true when both class and name are present", result);
    }

    @Test
    public void testBuildCurrentModel_HappyPath() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "MY_APPENDER");

        Model model = invokeBuildCurrentModel("appender", attrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an AppenderModel", model instanceof AppenderModel);

        // Verify that the fields were set – we use reflection because getters are not part of the supplied API.
        java.lang.reflect.Method getClassName = model.getClass().getMethod("getClassName");
        java.lang.reflect.Method getName = model.getClass().getMethod("getName");
        String className = (String) getClassName.invoke(model);
        String name = (String) getName.invoke(model);
        assertEquals("Class name must be copied from attributes", "ch.example.MyAppender", className);
        assertEquals("Appender name must be copied from attributes", "MY_APPENDER", name);
    }

    // -------------------------------------------------------------------------
    // 3. EDGE‑CASE & EXCEPTION SCENARIOS
    // -------------------------------------------------------------------------

    @Test
    public void testValidPreconditions_MissingClassAttribute() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "ONLY_NAME");

        boolean result = invokeValidPreconditions("appender", attrs);
        assertFalse("validPreconditions must be false when class attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");

        boolean result = invokeValidPreconditions("appender", attrs);
        assertFalse("validPreconditions must be false when name attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_EmptyAttributeValues() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", ""); // empty string
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");   // empty string

        boolean result = invokeValidPreconditions("appender", attrs);
        // The validator treats presence (even empty) as valid – this mirrors the original Logback behaviour.
        assertTrue("validPreconditions should be true when both attributes are present, even if empty", result);
    }

    @Test
    public void testValidPreconditions_NullAttributesObject() throws Exception {
        // Passing null should be handled gracefully – the validator will mark the preconditions as invalid.
        boolean result = invokeValidPreconditions("appender", null);
        assertFalse("validPreconditions must be false when Attributes argument is null", result);
    }

    @Test
    public void testBuildCurrentModel_NullAttributeValues() throws Exception {
        // Attributes contain the required keys but with null values (simulated by omitting the attribute)
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", null);
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", null);

        Model model = invokeBuildCurrentModel("appender", attrs);
        assertNotNull("Model must still be created even if attribute values are null", model);
        assertTrue("Model must be an AppenderModel", model instanceof AppenderModel);

        // Reflectively check that the stored values are null
        java.lang.reflect.Method getClassName = model.getClass().getMethod("getClassName");
        java.lang.reflect.Method getName = model.getClass().getMethod("getName");
        assertNull("Class name should be null when attribute value is null", getClassName.invoke(model));
        assertNull("Appender name should be null when attribute value is null", getName.invoke(model));
    }

    @Test
    public void testBuildCurrentModel_MissingAttributes() throws Exception {
        // No attributes at all – the method should still return a non‑null model with null fields.
        AttributesImpl attrs = new AttributesImpl(); // empty

        Model model = invokeBuildCurrentModel("appender", attrs);
        assertNotNull("Model must be created even with empty attributes", model);
        assertTrue("Model must be an AppenderModel", model instanceof AppenderModel);

        java.lang.reflect.Method getClassName = model.getClass().getMethod("getClassName");
        java.lang.reflect.Method getName = model.getClass().getMethod("getName");
        assertNull("Class name should be null when attribute is missing", getClassName.invoke(model));
        assertNull("Appender name should be null when attribute is missing", getName.invoke(model));
    }

    // -------------------------------------------------------------------------
    // 4. INTEGRATION‑LIKE TEST: begin() + end() round‑trip
    // -------------------------------------------------------------------------

    @Test
    public void testBeginAndEndRoundTrip() throws ActionException {
        // Arrange – a valid attribute set
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "ROUND_TRIP");

        // Act – begin pushes a model, end should pop it without error
        action.begin(ic, "appender", attrs);
        assertFalse("Model stack must not be empty after begin()", ic.isModelStackEmpty());

        action.end(ic, "appender");
        assertTrue("Model stack must be empty after end()", ic.isModelStackEmpty());
    }
}
