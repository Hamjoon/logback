package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class PreconditionValidator_generic_6_STest {

    @Test
    public void testGeneric() throws Exception {
        // Create a fresh validator instance
        PreconditionValidator validator = new PreconditionValidator();

        // Invoke the method under test
        PreconditionValidator returned = validator.generic("myAttribute");

        // The method should return the same instance (fluent API)
        assertSame("generic should return the same validator instance", validator, returned);

        // Verify that the internal attribute name was set correctly.
        // The field is private, so we use reflection.
        Field attributeNameField = PreconditionValidator.class.getDeclaredField("attributeName");
        attributeNameField.setAccessible(true);
        Object fieldValue = attributeNameField.get(returned);
        assertEquals("attributeName field should be set to the supplied value",
                "myAttribute", fieldValue);
    }
}
