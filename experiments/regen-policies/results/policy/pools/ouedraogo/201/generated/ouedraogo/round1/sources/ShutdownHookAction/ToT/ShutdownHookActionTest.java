package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ShutdownHookActionTest {

    /**
     * Helper to create an {@link AttributesImpl} with a single attribute.
     */
    private AttributesImpl attrs(String name, String value) {
        AttributesImpl a = new AttributesImpl();
        a.addAttribute("", "", name, "CDATA", value);
        return a;
    }

    @Test
    public void validPreconditionsShouldAlwaysReturnTrue_evenWithNulls() {
        ShutdownHookAction action = new ShutdownHookAction();

        // all parameters null – the implementation does not inspect them
        boolean result = action.validPreconditions(null, null, null);
        assertTrue("validPreconditions must return true for null arguments", result);

        // non‑null name and empty attributes
        result = action.validPreconditions(null, "shutdownHook", new AttributesImpl());
        assertTrue("validPreconditions must return true for any name/attributes", result);
    }

    @Test
    public void buildCurrentModelShouldCreateShutdownHookModelAndSetClassName() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // prepare attributes containing the CLASS_ATTRIBUTE
        String expectedClassName = "com.example.MyShutdownHook";
        AttributesImpl attributes = attrs(Action.CLASS_ATTRIBUTE, expectedClassName);

        Model model = action.buildCurrentModel(null, "shutdownHook", attributes);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Returned model must be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);

        // Use reflection to verify that the class name was stored correctly.
        // ComponentModel (the superclass of ShutdownHookModel) holds the field
        // named "className".  The field is protected, so we can access it.
        Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model);
        assertEquals("The className property of the model must match the attribute value",
                expectedClassName, actualClassName);
    }

    @Test
    public void buildCurrentModelShouldHandleMissingClassAttributeGracefully() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // No CLASS_ATTRIBUTE present – getValue will return null
        AttributesImpl attributes = new AttributesImpl(); // empty attribute list

        Model model = action.buildCurrentModel(null, "shutdownHook", attributes);
        assertNotNull("Model must still be created even when class attribute is absent", model);
        assertTrue("Returned model must be a ShutdownHookModel", model instanceof ShutdownHookModel);

        // Verify that the internal className field is null
        Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model);
        assertNull("When CLASS_ATTRIBUTE is missing, className should be null", actualClassName);
    }

    @Test
    public void buildCurrentModelShouldIgnoreIrrelevantAttributes() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Add several attributes, only CLASS_ATTRIBUTE should be used.
        AttributesImpl attributes = new AttributesImpl();
        attributes.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "someName");
        attributes.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "someValue");
        String expectedClassName = "org.example.Hook";
        attributes.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        Model model = action.buildCurrentModel(null, "shutdownHook", attributes);
        assertNotNull(model);
        assertTrue(model instanceof ShutdownHookModel);

        // Verify that the class name is the one we set, other attributes have no effect.
        Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model);
        assertEquals(expectedClassName, actualClassName);
    }
}
