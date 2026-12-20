package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PreconditionValidator_isValid_10_SBTest {

    @Test
    public void testIsValid() throws Exception {
        // Create a fresh validator – by default it should be valid.
        PreconditionValidator validator = new PreconditionValidator();
        assertTrue("Validator should be valid by default", validator.isValid());

        // Flip the internal 'valid' flag to false via reflection.
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);
        validField.setBoolean(validator, false);

        // Now isValid() must reflect the changed state.
        assertFalse("Validator should report invalid after flag is set to false", validator.isValid());

        // Restore the flag to true and verify again.
        validField.setBoolean(validator, true);
        assertTrue("Validator should report valid after flag is set back to true", validator.isValid());
    }
}
