package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The constructor only needs a {@link ch.qos.logback.core.Context} and a
     * {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.  For the purpose
     * of these unit tests we can safely pass {@code null} for both because the
     * {@code AppenderAction} implementation does not interact with them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Invokes the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(AppenderAction action,
                                               SaxEventInterpretationContext ic,
                                               String elementName,
                                               Attributes attrs) throws Exception {
        Method m = AppenderAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ic, elementName, attrs);
    }

    /**
     * Invokes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(AppenderAction action,
                                           SaxEventInterpretationContext ic,
                                           String elementName,
                                           Attributes attrs) throws Exception {
        Method m = AppenderAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ic, elementName, attrs);
    }

    @Test
    public void testValidPreconditions_AllRequiredAttributesPresent() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        boolean result = invokeValidPreconditions(action, ic, "appender", attrs);
        // The validator checks that both class and name attributes are present and non‑empty.
        // With both supplied the pre‑conditions should be satisfied.
        assertTrue("Preconditions should be valid when class and name are present", result);
    }

    @Test
    public void testValidPreconditions_MissingClassAttribute() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only the name attribute is supplied.
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        boolean result = invokeValidPreconditions(action, ic, "appender", attrs);
        assertFalse("Preconditions should be invalid when class attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Only the class attribute is supplied.
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");

        boolean result = invokeValidPreconditions(action, ic, "appender", attrs);
        assertFalse("Preconditions should be invalid when name attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_EmptyAttributes() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        boolean result = invokeValidPreconditions(action, ic, "appender", attrs);
        assertFalse("Preconditions should be invalid when no attributes are provided", result);
    }

    @Test
    public void testBuildCurrentModel_PopulatesAppenderModel() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        String expectedClass = "ch.example.MyAppender";
        String expectedName = "myAppender";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClass);
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", expectedName);

        Model model = invokeBuildCurrentModel(action, ic, "appender", attrs);

        assertNotNull("The returned model must not be null", model);
        assertTrue("The returned model should be an instance of AppenderModel",
                model instanceof AppenderModel);

        AppenderModel appenderModel = (AppenderModel) model;

        // Use reflection to read the private fields that store the class name and component name.
        // The actual model classes expose getters in the real library, but they are not part of
        // the public API supplied for this exercise, so reflection is the safest way to verify
        // the state without relying on implementation details that might change.
        String actualClassName = (String) getPrivateField(appenderModel, "className");
        String actualComponentName = (String) getPrivateField(appenderModel, "name");

        assertEquals("AppenderModel should have the class name set from the attribute",
                expectedClass, actualClassName);
        assertEquals("AppenderModel should have the component name set from the attribute",
                expectedName, actualComponentName);
    }

    /**
     * Utility method to read a private field value via reflection.
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testBuildCurrentModel_WithMissingAttributesCreatesEmptyModel() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // No attributes supplied.
        AttributesImpl attrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel(action, ic, "appender", attrs);

        assertNotNull("Model should never be null even when attributes are missing", model);
        assertTrue("Model should still be an AppenderModel instance", model instanceof AppenderModel);

        AppenderModel appenderModel = (AppenderModel) model;

        // Both fields should be null because the corresponding attributes were not present.
        assertNull("Class name should be null when CLASS_ATTRIBUTE is missing",
                getPrivateField(appenderModel, "className"));
        assertNull("Component name should be null when NAME_ATTRIBUTE is missing",
                getPrivateField(appenderModel, "name"));
    }

    @Test
    public void testIntegration_BeginEndDoesNotThrow() throws Exception {
        // This test verifies that the public lifecycle methods inherited from BaseModelAction
        // can be called without throwing an exception when the pre‑conditions are satisfied.
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // begin()
        action.begin(ic, "appender", attrs);

        // body() – the default implementation does nothing, but we call it to ensure it
        // does not raise an unexpected exception.
        action.body(ic, "some body text");

        // end()
        action.end(ic, "appender");

        // After end() the model stack should be empty because BaseModelAction
        // pops the model it pushed during begin().
        assertTrue("Model stack should be empty after end()", ic.isModelStackEmpty());
    }
}
