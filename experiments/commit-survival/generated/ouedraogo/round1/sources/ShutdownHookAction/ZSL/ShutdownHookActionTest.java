package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ShutdownHookActionTest {

    /**
     * Helper that creates a {@link ShutdownHookAction} instance.
     */
    private ShutdownHookAction createAction() {
        return new ShutdownHookAction();
    }

    /**
     * Helper that creates a dummy {@link SaxEventInterpretationContext}.
     * The {@code buildCurrentModel} implementation does not use the context,
     * therefore a {@code null} context is sufficient for the tests.
     */
    private SaxEventInterpretationContext dummyContext() {
        // Passing {@code null} for both arguments is acceptable because the
        // methods under test never dereference the context.
        return null;
    }

    /**
     * Verify that {@code validPreconditions} always returns {@code true},
     * even when the supplied {@link org.xml.sax.Attributes} instance is {@code null}
     * or contains unrelated attributes.
     */
    @Test
    public void testValidPreconditionsAlwaysTrue() throws Exception {
        ShutdownHookAction action = createAction();

        // Obtain the protected method via reflection
        Method method = ShutdownHookAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        method.setAccessible(true);

        // 1. Normal attribute set
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Hook");
        Boolean result1 = (Boolean) method.invoke(action, dummyContext(), "shutdownHook", attrs);
        assertTrue("validPreconditions should return true with normal attributes", result1);

        // 2. Empty attributes
        AttributesImpl emptyAttrs = new AttributesImpl();
        Boolean result2 = (Boolean) method.invoke(action, dummyContext(), "shutdownHook", emptyAttrs);
        assertTrue("validPreconditions should return true with empty attributes", result2);

        // 3. Null attributes
        Boolean result3 = (Boolean) method.invoke(action, dummyContext(), "shutdownHook", null);
        assertTrue("validPreconditions should return true with null attributes", result3);
    }

    /**
     * Verify that {@code buildCurrentModel} creates a {@link ShutdownHookModel},
     * stores the supplied class name and returns the model.
     */
    @Test
    public void testBuildCurrentModelCreatesModelAndSetsClassName() throws Exception {
        ShutdownHookAction action = createAction();

        // Obtain the protected method via reflection
        Method method = ShutdownHookAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        method.setAccessible(true);

        // Prepare attributes with a CLASS_ATTRIBUTE value
        String expectedClassName = "com.example.MyShutdownHook";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        // Invoke the method
        Model model = (Model) method.invoke(action, dummyContext(), "shutdownHook", attrs);

        // Verify the concrete type
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ShutdownHookModel", model instanceof ShutdownHookModel);

        // The class name is stored inside the superclass ComponentModel.
        // Use reflection to fetch the private field named "className".
        Field classNameField = null;
        Class<?> clazz = model.getClass();
        while (clazz != null && classNameField == null) {
            try {
                classNameField = clazz.getDeclaredField("className");
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Unable to locate the 'className' field in the model hierarchy", classNameField);
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model);
        assertEquals("The className set on the model must match the attribute value", expectedClassName, actualClassName);
    }

    /**
     * Verify that when the CLASS_ATTRIBUTE is absent, the resulting model
     * contains a {@code null} class name.
     */
    @Test
    public void testBuildCurrentModelWithMissingClassAttribute() throws Exception {
        ShutdownHookAction action = createAction();

        Method method = ShutdownHookAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        method.setAccessible(true);

        // Attributes without CLASS_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "someOtherAttribute", "CDATA", "value");

        Model model = (Model) method.invoke(action, dummyContext(), "shutdownHook", attrs);
        assertNotNull("Model should not be null even when class attribute is missing", model);
        assertTrue("Model should be an instance of ShutdownHookModel", model instanceof ShutdownHookModel);

        // Access the private 'className' field again
        Field classNameField = null;
        Class<?> clazz = model.getClass();
        while (clazz != null && classNameField == null) {
            try {
                classNameField = clazz.getDeclaredField("className");
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Unable to locate the 'className' field in the model hierarchy", classNameField);
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model);
        assertNull("When CLASS_ATTRIBUTE is missing, className should be null", actualClassName);
    }
}
