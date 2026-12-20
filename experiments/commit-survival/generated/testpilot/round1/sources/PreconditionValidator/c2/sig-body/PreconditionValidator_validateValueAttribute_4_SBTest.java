package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateValueAttribute_4_SBTest {

    @Test
    public void testValidateValueAttribute() {
        // Create a real instance and spy on it
        PreconditionValidator validator = new PreconditionValidator();
        PreconditionValidator spy = spy(validator);

        // Stub the protected generic(String) method so that it returns the spy itself
        // when called with the expected constant.
        doReturn(spy).when(spy).generic(eq(JoranConstants.VALUE_ATTR));

        // Invoke the method under test
        PreconditionValidator result = spy.validateValueAttribute();

        // Verify that the generic method was called exactly once with the correct argument
        verify(spy, times(1)).generic(eq(JoranConstants.VALUE_ATTR));

        // The method should return the same instance (fluent API)
        assertSame("validateValueAttribute should return the same validator instance",
                spy, result);
    }
}
