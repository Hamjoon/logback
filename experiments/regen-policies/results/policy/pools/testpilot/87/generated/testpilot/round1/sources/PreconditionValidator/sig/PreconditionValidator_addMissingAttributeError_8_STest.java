package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PreconditionValidator_addMissingAttributeError_8_STest {

    @Test
    public void testAddMissingAttributeError() throws Exception {
        // Capture the message passed to addError()
        final String[] capturedMessage = new String[1];

        // Create an anonymous subclass that overrides addError to store the message
        PreconditionValidator validator = new PreconditionValidator() {
            @Override
            public void addError(String msg) {
                capturedMessage[0] = msg;
            }
        };

        // Set the protected field 'elementName' to a known value
        Field elementNameField = PreconditionValidator.class.getDeclaredField("elementName");
        elementNameField.setAccessible(true);
        elementNameField.set(validator, "myElement");

        // The attribute that is missing
        String missingAttribute = "myAttr";

        // Invoke the method under test
        validator.addMissingAttributeError(missingAttribute);

        // Verify that the error message was built correctly
        String expectedMessage = "Missing attribute \"" + missingAttribute + "\" in element \"myElement\".";
        assertNotNull("addError should have been called", capturedMessage[0]);
        assertEquals("Error message should match the expected format", expectedMessage, capturedMessage[0]);
    }
}
