package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderActionTest {

    /**--------------------------------------------------------------------
     * Helper utilities
     * -------------------------------------------------------------------*/

    /** Create a mock {@link Attributes} that returns the supplied map values. */
    private Attributes mockAttributes(Map<String, String> values) {
        Attributes attrs = Mockito.mock(Attributes.class);
        for (Map.Entry<String, String> e : values.entrySet()) {
            Mockito.when(attrs.getValue(e.getKey())).thenReturn(e.getValue());
        }
        // Return null for any key that is not in the map
        Mockito.when(attrs.getValue(Mockito.anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return values.get(key);
        });
        return attrs;
    }

    /** Minimal stub for {@link SaxEventInterpretationContext}.  The class only needs a
     *  constructor that accepts a {@code Context} and a {@code SaxEventInterpreter}.
     *  Both arguments are not used by the methods we invoke in the tests, therefore
     *  we safely pass {@code null}. */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /** Invoke a protected method via reflection. */
    private Object invokeProtected(Object target, String methodName,
                                   Class<?>[] paramTypes, Object... args)
            throws NoSuchMethodException, IllegalAccessException,
                   InvocationTargetException {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /**--------------------------------------------------------------------
     *  Tests for the protected method {@code validPreconditions}
     * -------------------------------------------------------------------*/

    @Test
    public void validPreconditions_returnsTrueWhenBothAttributesPresent()
            throws Exception {
        AppenderAction action = new AppenderAction();

        Map<String, String> map = new HashMap<>();
        map.put(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender");
        map.put(Action.NAME_ATTRIBUTE, "CONSOLE");
        Attributes attrs = mockAttributes(map);

        boolean result = (boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                createInterpretationContext(),
                "appender",
                attrs);

        assertTrue("Pre‑conditions should be valid when class and name are supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing()
            throws Exception {
        AppenderAction action = new AppenderAction();

        Map<String, String> map = new HashMap<>();
        // CLASS_ATTRIBUTE is intentionally omitted
        map.put(Action.NAME_ATTRIBUTE, "CONSOLE");
        Attributes attrs = mockAttributes(map);

        boolean result = (boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                createInterpretationContext(),
                "appender",
                attrs);

        assertFalse("Pre‑conditions must be invalid when class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenNameAttributeMissing()
            throws Exception {
        AppenderAction action = new AppenderAction();

        Map<String, String> map = new HashMap<>();
        map.put(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender");
        // NAME_ATTRIBUTE is intentionally omitted
        Attributes attrs = mockAttributes(map);

        boolean result = (boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                createInterpretationContext(),
                "appender",
                attrs);

        assertFalse("Pre‑conditions must be invalid when name attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenBothAttributesMissing()
            throws Exception {
        AppenderAction action = new AppenderAction();

        Attributes attrs = mockAttributes(new HashMap<>()); // empty map

        boolean result = (boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                createInterpretationContext(),
                "appender",
                attrs);

        assertFalse("Pre‑conditions must be invalid when both attributes are missing", result);
    }

    /**--------------------------------------------------------------------
     *  Tests for the protected method {@code buildCurrentModel}
     * -------------------------------------------------------------------*/

    @Test
    public void buildCurrentModel_returnsAppenderModelInstance()
            throws Exception {
        AppenderAction action = new AppenderAction();

        Map<String, String> map = new HashMap<>();
        map.put(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender");
        map.put(Action.NAME_ATTRIBUTE, "CONSOLE");
        Attributes attrs = mockAttributes(map);

        Model model = (Model) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                createInterpretationContext(),
                "appender",
                attrs);

        assertNotNull("Model must not be null", model);
        assertThat("Model should be an instance of AppenderModel",
                model, instanceOf(AppenderModel.class));
    }

    @Test
    public void buildCurrentModel_setsClassNameAndNameCorrectly()
            throws Exception {
        AppenderAction action = new AppenderAction();

        String expectedClass = "ch.qos.logback.core.ConsoleAppender";
        String expectedName  = "CONSOLE";

        Map<String, String> map = new HashMap<>();
        map.put(Action.CLASS_ATTRIBUTE, expectedClass);
        map.put(Action.NAME_ATTRIBUTE, expectedName);
        Attributes attrs = mockAttributes(map);

        AppenderModel model = (AppenderModel) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                createInterpretationContext(),
                "appender",
                attrs);

        // The fields are not exposed via public getters in the supplied API.
        // We therefore use reflection to verify that the internal state has been populated.
        java.lang.reflect.Field classField = model.getClass().getSuperclass()
                .getDeclaredField("className");
        classField.setAccessible(true);
        java.lang.reflect.Field nameField = model.getClass().getSuperclass()
                .getDeclaredField("name");
        nameField.setAccessible(true);

        String actualClass = (String) classField.get(model);
        String actualName  = (String) nameField.get(model);

        assertEquals("Class name should be stored correctly", expectedClass, actualClass);
        assertEquals("Component name should be stored correctly", expectedName, actualName);
    }

    /**--------------------------------------------------------------------
     *  Tests for the public API inherited from {@link BaseModelAction}
     *
     *  The behaviour of {@code begin} and {@code end} is exercised only
     *  insofar as they do not throw unexpected exceptions for valid / invalid
     *  attribute sets.  The internal stack handling of the interpretation
     *  context is verified by peeking at the model after a successful call.
     * -------------------------------------------------------------------*/

    @Test
    public void begin_withValidAttributes_pushesModelOnStack()
            throws Exception {
        AppenderAction action = new AppenderAction();

        Map<String, String> map = new HashMap<>();
        map.put(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender");
        map.put(Action.NAME_ATTRIBUTE, "CONSOLE");
        Attributes attrs = mockAttributes(map);

        SaxEventInterpretationContext ic = createInterpretationContext();

        // No exception should be thrown
        action.begin(ic, "appender", attrs);

        // After a successful begin the model stack must contain a model
        Model top = ic.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertThat(top, instanceOf(AppenderModel.class));
    }

    @Test
    public void begin_withInvalidAttributes_throwsActionException()
            throws Exception {
        AppenderAction action = new AppenderAction();

        // Missing CLASS_ATTRIBUTE makes preconditions invalid
        Map<String, String> map = new HashMap<>();
        map.put(Action.NAME_ATTRIBUTE, "CONSOLE");
        Attributes attrs = mockAttributes(map);

        SaxEventInterpretationContext ic = createInterpretationContext();

        try {
            action.begin(ic, "appender", attrs);
            fail("Expected ActionException because pre‑conditions are not satisfied");
        } catch (ActionException ae) {
            // Expected path – verify that the stack remains empty
            assertTrue("Model stack must be empty after failure", ic.isModelStackEmpty());
        }
    }

    @Test
    public void body_doesNothingAndDoesNotThrow() throws Exception {
        AppenderAction action = new AppenderAction();

        SaxEventInterpretationContext ic = createInterpretationContext();

        // The body method in BaseModelAction is a no‑op for AppenderAction.
        // Ensure that calling it does not result in an exception.
        action.body(ic, "some text");
    }

    @Test
    public void end_popsModelFromStack() throws Exception {
        AppenderAction action = new AppenderAction();

        // First push a model by calling begin with valid attributes
        Map<String, String> map = new HashMap<>();
        map.put(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender");
        map.put(Action.NAME_ATTRIBUTE, "CONSOLE");
        Attributes attrs = mockAttributes(map);
        SaxEventInterpretationContext ic = createInterpretationContext();
        action.begin(ic, "appender", attrs);
        assertFalse("Stack must not be empty after begin()", ic.isModelStackEmpty());

        // Now call end – it should pop the model and leave the stack empty
        action.end(ic, "appender");
        assertTrue("Stack must be empty after end()", ic.isModelStackEmpty());
    }
}
