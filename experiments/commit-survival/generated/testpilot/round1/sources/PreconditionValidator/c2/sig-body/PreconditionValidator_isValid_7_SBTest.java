package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PreconditionValidator_isValid_7_SBTest {

    @Test
    public void testIsValid() throws Exception {
        // Create the validator instance
        PreconditionValidator validator = new PreconditionValidator();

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
