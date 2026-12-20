package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateValueAttribute_4_SBTest {

    @Test
    public void testValidateValueAttribute() {
        // Create a real instance and spy on it
        PreconditionValidator validator = spy(new PreconditionValidator());

        // Stub the protected generic(String) method so that it does not execute its real logic
        // but simply returns the spy itself (fluent API contract)
        doReturn(validator).when(validator).generic(JoranConstants.VALUE_ATTR);

        // Invoke the method under test
        PreconditionValidator returned = validator.validateValueAttribute();

        // Verify that the generic method was called exactly once with the correct constant
        verify(validator, times(1)).generic(JoranConstants.VALUE_ATTR);

        // The method should return the same validator instance (fluent style)
        assertSame("validateValueAttribute should return the same validator instance", validator, returned);
    }
}
