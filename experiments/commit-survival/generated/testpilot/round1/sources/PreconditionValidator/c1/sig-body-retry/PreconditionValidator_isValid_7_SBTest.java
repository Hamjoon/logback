package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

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
        // The constructor requires several arguments; for this unit test we can safely
        // pass {@code null} because the test only inspects the {@code valid} flag,
        // which is initialized by the constructor itself.
        PreconditionValidator validator = new PreconditionValidator(
                (ContextAware) null,
                (SaxEventInterpretationContext) null,
                null,
                (Attributes) null
        );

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
