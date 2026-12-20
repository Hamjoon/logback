package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests that {@link PreconditionValidator#validateRefAttribute()} correctly delegates to
 * {@link PreconditionValidator#validateGivenAttribute(String)} with the {@code REF_ATTRIBUTE}
 * constant and returns the value produced by that method.
 */
public class PreconditionValidator_validateRefAttribute_5_SBTest {

    @Test
    public void testValidateRefAttribute() {
        // Create a mock of PreconditionValidator that calls real methods by default.
        PreconditionValidator validator = Mockito.mock(PreconditionValidator.class, Mockito.CALLS_REAL_METHODS);

        // Stub the delegated method to return the mock itself.
        Mockito.doReturn(validator)
               .when(validator)
               .validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);

        // Invoke the method under test.
        PreconditionValidator result = validator.validateRefAttribute();

        // Verify that the result is the same instance returned by the stubbed method.
        assertSame("validateRefAttribute should return the value from validateGivenAttribute",
                   validator, result);

        // Verify that validateGivenAttribute was called exactly once with the correct constant.
        Mockito.verify(validator, Mockito.times(1))
               .validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
    }
}
