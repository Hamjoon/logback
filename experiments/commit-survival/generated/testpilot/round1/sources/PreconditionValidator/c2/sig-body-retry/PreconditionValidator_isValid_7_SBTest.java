package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PreconditionValidator_isValid_7_SBTest {

    @Test
    public void testIsValid() throws Exception {
        // Create the validator instance using a constructor that requires several arguments.
        // For the purpose of this test we can safely pass nulls because the isValid()
        // method only depends on the internal 'valid' flag.
        PreconditionValidator validator = new PreconditionValidator(
                (ContextAware) null,
                (SaxEventInterpretationContext) null,
                null,
                (Attributes) null
        );

        // Access the private 'valid' field via reflection
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);

        // Set the field to true and verify isValid() returns true
        validField.setBoolean(validator, true);
        assertTrue("isValid() should return true when the internal flag is true", validator.isValid());

        // Set the field to false and verify isValid() returns false
        validField.setBoolean(validator, false);
        assertFalse("isValid() should return false when the internal flag is false", validator.isValid());
    }
}
