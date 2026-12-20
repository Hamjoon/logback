package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link PreconditionValidator#isValid()}.
 *
 * The original test used a non‑existent no‑arg constructor and setter methods.
 * The real {@code PreconditionValidator} requires a {@code ContextAware},
 * a {@code SaxEventInterpretationContext}, the element name and the
 * {@code Attributes} object in its constructor, and its {@code isValid()}
 * method takes no arguments.  This fixed test creates the validator with
 * suitable mocks, injects the condition and error message via reflection,
 * and then verifies the expected behaviour.
 */
public class PreconditionValidator_isValid_10_STest {

    /**
     * Helper that creates a {@link PreconditionValidator} with the minimal
     * required constructor arguments and injects the given condition and
     * error message using reflection.
     */
    private PreconditionValidator createValidator(String condition, String errorMsg) throws Exception {
        // Mock the required constructor parameters
        ch.qos.logback.core.spi.ContextAware contextAware = Mockito.mock(ch.qos.logback.core.spi.ContextAware.class);
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Build the validator instance
        PreconditionValidator validator = new PreconditionValidator(contextAware, ic, "dummyElement", attrs);

        // Inject the private fields 'condition' and 'errorMsg'
        Field conditionField = PreconditionValidator.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        conditionField.set(validator, condition);

        Field errorMsgField = PreconditionValidator.class.getDeclaredField("errorMsg");
        errorMsgField.setAccessible(true);
        errorMsgField.set(validator, errorMsg);

        return validator;
    }

    @Test
    public void testIsValid() throws Exception {
        // -----------------------------------------------------------------
        // 1. Condition evaluates to true → isValid() must return true
        // -----------------------------------------------------------------
        PreconditionValidator validatorTrue = createValidator("true", "condition should be true");
        assertTrue("Validator should return true for condition \"true\"",
                validatorTrue.isValid());

        // -----------------------------------------------------------------
        // 2. Condition evaluates to false → isValid() must return false
        // -----------------------------------------------------------------
        PreconditionValidator validatorFalse = createValidator("false", "condition should be false");
        assertFalse("Validator should return false for condition \"false\"",
                validatorFalse.isValid());

        // -----------------------------------------------------------------
        // 3. No condition supplied (null) → isValid() must return true
        // -----------------------------------------------------------------
        PreconditionValidator validatorNull = createValidator(null, "no condition supplied");
        assertTrue("Validator should return true when condition is null",
                validatorNull.isValid());
    }
}
