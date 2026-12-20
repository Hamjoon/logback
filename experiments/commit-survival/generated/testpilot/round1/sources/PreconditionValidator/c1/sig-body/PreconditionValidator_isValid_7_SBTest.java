package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PreconditionValidator#isValid()}.
 * The test verifies the default state of a newly created validator
 * and also checks that the method reflects changes to the internal
 * {@code valid} flag via reflection (simulating internal state changes
 * that would normally be caused by pre‑condition evaluation).
 */
public class PreconditionValidator_isValid_7_SBTest {

    @Test
    public void testIsValid() throws Exception {
        // Create a fresh validator – by default it should be valid.
        PreconditionValidator validator = new PreconditionValidator();

        // The default implementation of PreconditionValidator sets the
        // internal flag to true, therefore isValid() must return true.
        assertTrue("Validator should be valid immediately after construction", validator.isValid());

        // Use reflection to flip the private 'valid' field to false.
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);
        validField.setBoolean(validator, false);

        // Now isValid() must reflect the changed state.
        assertFalse("Validator should report invalid after the internal flag is set to false", validator.isValid());
    }
}
