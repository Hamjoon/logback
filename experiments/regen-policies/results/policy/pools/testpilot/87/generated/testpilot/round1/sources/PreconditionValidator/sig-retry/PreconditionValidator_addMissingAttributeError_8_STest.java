package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PreconditionValidator_addMissingAttributeError_8_STest {

    @Test
    public void testAddMissingAttributeError() throws Exception {
        // Capture the message passed to addError()
        final String[] capturedMessage = new String[1];

        // Minimal ContextAware implementation – we can reuse ContextAwareBase
        ContextAware contextAware = new ContextAwareBase();

        // SaxEventInterpretationContext can be created with null Context and InterpretationContext
        // (the validator does not use them for this test)
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext(
                (Context) null, (InterpretationContext) null);

        // The element name that the validator will use
        String elementName = "myElement";

        // Create an anonymous subclass that overrides addError to store the message
        PreconditionValidator validator = new PreconditionValidator(
                contextAware,
                interpretationContext,
                elementName,
                (Attributes) null) {
            @Override
            public void addError(String msg) {
                capturedMessage[0] = msg;
            }
        };

        // (Optional) ensure the protected field 'elementName' really holds the expected value
        Field elementNameField = PreconditionValidator.class.getDeclaredField("elementName");
        elementNameField.setAccessible(true);
        assertEquals("myElement", elementNameField.get(validator));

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
