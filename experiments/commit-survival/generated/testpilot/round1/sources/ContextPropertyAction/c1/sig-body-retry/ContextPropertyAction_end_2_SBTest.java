package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ContextPropertyAction_end_2_SBTest {

    @Test
    public void testEnd() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Create the action instance
        ContextPropertyAction action = new ContextPropertyAction();

        // Use reflection to set the private field that holds the property name.
        // In Logback's source this field is called "name".
        Field nameField = ContextPropertyAction.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(action, "myProp");

        // Create a real Logback context and interpretation context
        ContextBase context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context);

        // Push the value that would have been collected from the XML element body
        ic.pushObject("myValue");

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        // The end method expects the interpretation context and the XML element name
        action.end(ic, "property");

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that the property was stored in the context with the correct name/value
        assertEquals("myValue", context.getProperty("myProp"));
    }
}
