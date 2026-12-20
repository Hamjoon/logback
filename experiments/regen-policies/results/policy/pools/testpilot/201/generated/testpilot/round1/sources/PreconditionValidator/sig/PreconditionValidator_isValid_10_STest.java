package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PreconditionValidator#isValid(SaxEventInterpretationContext)}.
 */
public class PreconditionValidator_isValid_10_STest {

    @Test
    public void testIsValid() {
        // Create a mock interpretation context – the validator does not depend on its behaviour
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        PreconditionValidator validator = new PreconditionValidator();

        // -----------------------------------------------------------------
        // 1. Condition evaluates to true → isValid() must return true
        // -----------------------------------------------------------------
        validator.setCondition("true");
        validator.setErrorMsg("condition should be true");
        assertTrue("Validator should return true for condition \"true\"", validator.isValid(ic));

        // -----------------------------------------------------------------
        // 2. Condition evaluates to false → isValid() must return false
        // -----------------------------------------------------------------
        validator.setCondition("false");
        validator.setErrorMsg("condition should be false");
        assertFalse("Validator should return false for condition \"false\"", validator.isValid(ic));

        // -----------------------------------------------------------------
        // 3. No condition supplied (null) → isValid() must return true
        // -----------------------------------------------------------------
        validator.setCondition(null);
        validator.setErrorMsg("no condition supplied");
        assertTrue("Validator should return true when condition is null", validator.isValid(ic));
    }
}
