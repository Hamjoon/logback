package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderActionTest {

    /** Helper to create a very small SaxEventInterpretationContext.
     *  The real Context and SaxEventInterpreter implementations are not needed for the
     *  protected methods we are testing, therefore we pass {@code null}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    /** Exposes the protected {@code validPreconditions} method via reflection. */
    private boolean invokeValidPreconditions(AppenderAction action,
                                             SaxEventInterpretationContext ic,
                                             String elementName,
                                             AttributesImpl attrs) throws Exception {
        Method m = AppenderAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ic, elementName, attrs);
    }

    /** Exposes the protected {@code buildCurrentModel} method via reflection. */
    private Model invokeBuildCurrentModel(AppenderAction action,
                                          SaxEventInterpretationContext ic,
                                          String elementName,
                                          AttributesImpl attrs) throws Exception {
        Method m = AppenderAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ic, elementName, attrs);
    }

    /** Retrieves a private field value via reflection (used for AppenderModel internals). */
    private Object getFieldValue(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void validPreconditionsReturnsTrueWhenClassAndNamePresent() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        boolean result = invokeValidPreconditions(action, ic, "appender", attrs);
        assertTrue("Preconditions should be valid when both class and name are supplied", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenClassMissing() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // No CLASS_ATTRIBUTE
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        boolean result = invokeValidPreconditions(action, ic, "appender", attrs);
        assertFalse("Preconditions should be invalid when class attribute is missing", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenNameMissing() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        // No NAME_ATTRIBUTE

        boolean result = invokeValidPreconditions(action, ic, "appender", attrs);
        assertFalse("Preconditions should be invalid when name attribute is missing", result);
    }

    @Test
    public void buildCurrentModelCreatesAppenderModelWithCorrectProperties() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        String expectedClass = "ch.example.MyAppender";
        String expectedName = "myAppender";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClass);
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", expectedName);

        Model model = invokeBuildCurrentModel(action, ic, "appender", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderModel", model instanceof AppenderModel);

        // The concrete AppenderModel (via its super class NamedComponentModel) stores the
        // class name and component name in private fields.  We access them reflectively.
        Object classFieldValue = getFieldValue(model, "className");
        Object nameFieldValue = getFieldValue(model, "name");

        assertEquals("Class name should be copied from the attribute", expectedClass, classFieldValue);
        assertEquals("Component name should be copied from the attribute", expectedName, nameFieldValue);
    }

    @Test
    public void buildCurrentModelHandlesMissingAttributesGracefully() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // No attributes at all
        AttributesImpl attrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel(action, ic, "appender", attrs);
        assertNotNull("Model should still be created even when attributes are missing", model);
        assertTrue("Model should be an instance of AppenderModel", model instanceof AppenderModel);

        // Missing attributes should result in null values for the fields
        Object classFieldValue = getFieldValue(model, "className");
        Object nameFieldValue = getFieldValue(model, "name");

        assertNull("Class name should be null when attribute is missing", classFieldValue);
        assertNull("Component name should be null when attribute is missing", nameFieldValue);
    }
}
