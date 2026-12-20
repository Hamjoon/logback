package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerAction}.
 *
 * The suite covers:
 *   1. All public (inherited) methods – only the ones overridden in this class are exercised.
 *   2. Normal behaviour of {@code validPreconditions} and {@code buildCurrentModel}.
 *   3. Edge‑cases such as missing, empty or whitespace‑only {@code class} attributes.
 *   4. Verification that error messages are correctly reported via {@code addError}.
 */
public class StatusListenerActionTest {

    private StatusListenerAction action;
    private SaxEventInterpretationContext ic;
    private Attributes attributes;
    private static final String ELEMENT_NAME = "statusListener";

    @Before
    public void setUp() {
        // a real instance of the class under test
        action = Mockito.spy(new StatusListenerAction());

        // a minimal, functional SaxEventInterpretationContext (requires a Context and an interpreter)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // a mock Attributes implementation – each test will program its behaviour
        attributes = Mockito.mock(Attributes.class);
    }

    /**
     * Helper that invokes the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(Attributes attrs) throws Exception {
        java.lang.reflect.Method m = StatusListenerAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class, String.class, Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ic, ELEMENT_NAME, attrs);
    }

    /**
     * Helper that invokes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(Attributes attrs) throws Exception {
        java.lang.reflect.Method m = StatusListenerAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class, String.class, Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ic, ELEMENT_NAME, attrs);
    }

    /* --------------------------------------------------------------------- *
     *                     Tests for validPreconditions()                    *
     * --------------------------------------------------------------------- */

    @Test
    public void validPreconditionsShouldFailWhenClassAttributeIsMissing() throws Exception {
        // CLASS_ATTRIBUTE is defined in Action; return null to simulate missing attribute
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        boolean result = invokeValidPreconditions(attributes);

        assertFalse("preconditions must be false when class attribute is missing", result);
        // verify that an error has been reported
        Mockito.verify(action).addError(Mockito.contains("Missing class name for statusListener"));
    }

    @Test
    public void validPreconditionsShouldFailWhenClassAttributeIsEmptyString() throws Exception {
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("");

        boolean result = invokeValidPreconditions(attributes);

        assertFalse(result);
        Mockito.verify(action).addError(Mockito.contains("Missing class name for statusListener"));
    }

    @Test
    public void validPreconditionsShouldFailWhenClassAttributeIsOnlySpaces() throws Exception {
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("   ");

        boolean result = invokeValidPreconditions(attributes);

        assertFalse(result);
        Mockito.verify(action).addError(Mockito.contains("Missing class name for statusListener"));
    }

    @Test
    public void validPreconditionsShouldSucceedWhenClassAttributeIsPresent() throws Exception {
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean result = invokeValidPreconditions(attributes);

        assertTrue("preconditions must be true when a non‑empty class name is supplied", result);
        // ensure that no error was added
        Mockito.verify(action, Mockito.never()).addError(Mockito.anyString());
    }

    /* --------------------------------------------------------------------- *
     *                     Tests for buildCurrentModel()                     *
     * --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModelCreatesStatusListenerModelWithClassName() throws Exception {
        final String className = "ch.qos.logback.core.status.OnConsoleStatusListener";
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(className);

        Model model = invokeBuildCurrentModel(attributes);

        assertNotNull("model must not be null", model);
        assertThat("model must be a StatusListenerModel", model, instanceOf(StatusListenerModel.class));

        // The StatusListenerModel (via ComponentModel) stores the class name in a private field.
        // We use reflection to check that the value has been set correctly.
        java.lang.reflect.Method getter = model.getClass().getMethod("getClassName");
        String actualClassName = (String) getter.invoke(model);
        assertEquals("class name must be stored in the model", className, actualClassName);
    }

    @Test
    public void buildCurrentModelHandlesMissingClassAttributeGracefully() throws Exception {
        // simulate missing attribute – returns null
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        Model model = invokeBuildCurrentModel(attributes);

        assertNotNull("model must still be created even if class attribute is missing", model);
        assertThat(model, instanceOf(StatusListenerModel.class));

        // verify that the className field is null
        java.lang.reflect.Method getter = model.getClass().getMethod("getClassName");
        Object className = getter.invoke(model);
        assertNull("class name should be null when attribute is missing", className);
    }

    /* --------------------------------------------------------------------- *
     *               Very small sanity checks for inherited methods          *
     * --------------------------------------------------------------------- */

    @Test
    public void beginShouldNotThrowWhenPreconditionsPass() throws ActionException {
        // a well‑formed attribute set
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("java.lang.Object");
        // call the public method – it internally uses validPreconditions and buildCurrentModel
        action.begin(ic, ELEMENT_NAME, attributes);
        // No exception means the method behaved as expected for the happy path.
        // Additional verification could be added by inspecting the model stack,
        // but that would go beyond the scope of this class‑specific test suite.
    }

    @Test(expected = ActionException.class)
    public void beginShouldThrowWhenPreconditionsFail() throws ActionException {
        // missing class attribute forces precondition failure
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        action.begin(ic, ELEMENT_NAME, attributes);
    }
}
