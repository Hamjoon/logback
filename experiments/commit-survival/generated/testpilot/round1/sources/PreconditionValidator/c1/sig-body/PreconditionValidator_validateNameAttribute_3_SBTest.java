package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PreconditionValidator#validateNameAttribute()}.
 * The test verifies that the method delegates to {@code generic(Action.NAME_ATTRIBUTE)}
 * and returns the value produced by that delegate.
 */
public class PreconditionValidator_validateNameAttribute_3_SBTest {

    @Test
    public void testValidateNameAttribute() {
        // Create a real validator and spy on it so we can stub the protected generic method.
        PreconditionValidator realValidator = new PreconditionValidator();
        PreconditionValidator spyValidator = Mockito.spy(realValidator);

        // Prepare a sentinel object that generic(...) will return.
        PreconditionValidator sentinel = new PreconditionValidator();

        // Stub the protected generic method to return the sentinel when called with the expected constant.
        Mockito.doReturn(sentinel)
               .when(spyValidator)
               .generic(Mockito.eq(Action.NAME_ATTRIBUTE));

        // Invoke the method under test.
        PreconditionValidator result = spyValidator.validateNameAttribute();

        // Verify that the result is exactly the sentinel returned by the stubbed generic method.
        assertSame("validateNameAttribute should return the value from generic()", sentinel, result);

        // Verify that generic was called once with the correct attribute name.
        Mockito.verify(spyValidator, Mockito.times(1))
               .generic(Mockito.eq(Action.NAME_ATTRIBUTE));
    }
}
