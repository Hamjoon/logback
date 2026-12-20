package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderActionTest {

    /**
     * Helper that extracts a private field value via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void buildCurrentModelCreatesAppenderModelWithCorrectAttributes() throws Exception {
        // Arrange – create attributes containing both required attributes
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        AppenderAction action = new AppenderAction();

        // Act – invoke the protected method via reflection
        Model model = action.buildCurrentModel(null, "appender", attrs);

        // Assert – the returned model must be an AppenderModel
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderModel", model instanceof AppenderModel);
        AppenderModel appenderModel = (AppenderModel) model;

        // The AppenderModel (through its super‑class NamedComponentModel) stores the class name
        // and the component name.  Those fields are not part of the public API in the excerpt,
        // therefore we obtain them via reflection.
        String className = (String) getPrivateField(appenderModel, "className");
        String name = (String) getPrivateField(appenderModel, "name");

        assertEquals("Class name should be copied from the CLASS attribute",
                "ch.example.MyAppender", className);
        assertEquals("Name should be copied from the NAME attribute",
                "myAppender", name);
    }

    @Test
    public void validPreconditionsReturnsTrueWhenBothAttributesPresent() {
        // Arrange – attributes contain both required values
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        AppenderAction action = new AppenderAction();

        // Act – pre‑condition check (the SaxEventInterpretationContext is not needed for
        // the validator logic that inspects only the attribute map)
        boolean result = action.validPreconditions(null, "appender", attrs);

        // Assert – both attributes are present, therefore the validator should consider the
        // pre‑conditions satisfied.
        assertTrue("validPreconditions should return true when class and name are supplied", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenClassAttributeMissing() {
        // Arrange – only the name attribute is supplied
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        AppenderAction action = new AppenderAction();

        // Act
        boolean result = action.validPreconditions(null, "appender", attrs);

        // Assert – missing class attribute should make the validation fail
        assertFalse("validPreconditions should return false when CLASS attribute is missing", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenNameAttributeMissing() {
        // Arrange – only the class attribute is supplied
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");

        AppenderAction action = new AppenderAction();

        // Act
        boolean result = action.validPreconditions(null, "appender", attrs);

        // Assert – missing name attribute should make the validation fail
        assertFalse("validPreconditions should return false when NAME attribute is missing", result);
    }
}
