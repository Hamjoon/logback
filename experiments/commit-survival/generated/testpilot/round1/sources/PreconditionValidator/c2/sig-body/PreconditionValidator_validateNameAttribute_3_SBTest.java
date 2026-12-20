package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PreconditionValidator#validateNameAttribute()}.
 *
 * The method is a thin delegator to {@link Action#generic(String)} with the
 * constant {@link Action#NAME_ATTRIBUTE}. This test verifies that the delegation
 * occurs correctly and that the returned value is the same instance when the
 * delegate returns it.
 */
public class PreconditionValidator_validateNameAttribute_3_SBTest {

    @Test
    public void testValidateNameAttribute() {
        // Create a real instance and spy on it so we can stub/verify the protected generic method.
        PreconditionValidator validator = Mockito.spy(new PreconditionValidator());

        // Stub the generic method to return the validator itself when called with the expected constant.
        Mockito.doReturn(validator).when(validator).generic(Action.NAME_ATTRIBUTE);

        // Invoke the method under test.
        PreconditionValidator result = validator.validateNameAttribute();

        // Verify that the generic method was called exactly once with the correct attribute name.
        Mockito.verify(validator, Mockito.times(1)).generic(Action.NAME_ATTRIBUTE);

        // The result should be the same instance that we stubbed to be returned.
        assertSame("validateNameAttribute should return the same instance as generic()", validator, result);
    }
}
