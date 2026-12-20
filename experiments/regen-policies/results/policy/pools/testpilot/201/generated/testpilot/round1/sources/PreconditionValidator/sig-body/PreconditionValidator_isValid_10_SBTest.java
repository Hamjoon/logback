package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PreconditionValidator#isValid()}.
 * The test manipulates the internal {@code valid} field via reflection
 * to verify that {@code isValid()} returns the current state of that field.
 */
public class PreconditionValidator_isValid_10_SBTest {

    @Test
    public void testIsValid() throws Exception {
        // Create the validator instance
        PreconditionValidator validator = new PreconditionValidator();

        // Access the private 'valid' field
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);

        // 1. Verify the default state (should be false according to Logback's implementation)
        assertFalse("Default isValid() should be false", validator.isValid());

        // 2. Set the field to true and verify isValid() reflects the change
        validField.setBoolean(validator, true);
        assertTrue("isValid() should return true after setting valid to true", validator.isValid());

        // 3. Set the field back to false and verify again
        validField.setBoolean(validator, false);
        assertFalse("isValid() should return false after setting valid to false", validator.isValid());
    }
}
