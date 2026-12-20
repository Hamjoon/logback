package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateValueAttribute_4_STest {

    /**
     * Tests {@link PreconditionValidator#validateValueAttribute()} for both the
     * error case (missing/empty value) and the success case (non‑empty value).
     *
     * The test uses a Mockito‑mocked {@link Context} and {@link StatusManager}
     * to verify that an error is reported when the value attribute is absent,
     * and that no error is reported when the value attribute is present.
     *
     * @throws Exception if reflection on the private {@code valid} field fails
     */
    @Test
    public void testValidateValueAttribute() throws Exception {
        // --------------------------------------------------------------------
        // Set up a mock Context and StatusManager – they are required because
        // PreconditionValidator delegates error reporting to the context's
        // StatusManager via ContextAwareBase.addError(...).
        // --------------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // 1) Missing value attribute – validator should be marked invalid and
        //    an error must be added.
        // --------------------------------------------------------------------
        PreconditionValidator missingValueValidator = Mockito.spy(new PreconditionValidator() {});
        missingValueValidator.setContext(mockContext);
        // (value is null by default)
        missingValueValidator.validateValueAttribute();

        // Verify that addError(...) was invoked exactly once.
        verify(missingValueValidator, times(1)).addError(anyString());

        // The internal 'valid' flag must be false.
        assertFalse("Validator should be invalid when value is missing",
                getValidFlag(missingValueValidator));

        // --------------------------------------------------------------------
        // 2) Proper value attribute – validator should stay valid and no error
        //    must be reported.
        // --------------------------------------------------------------------
        PreconditionValidator properValueValidator = Mockito.spy(new PreconditionValidator() {});
        properValueValidator.setContext(mockContext);
        properValueValidator.setValue("someNonEmptyValue");
        properValueValidator.validateValueAttribute();

        // No error should be added for the second validator.
        verify(properValueValidator, never()).addError(anyString());

        // The internal 'valid' flag must be true.
        assertTrue("Validator should be valid when a non‑empty value is supplied",
                getValidFlag(properValueValidator));
    }

    /**
     * Retrieves the private {@code valid} field from a {@link PreconditionValidator}
     * instance via reflection.
     *
     * @param validator the instance to inspect
     * @return the current value of the {@code valid} flag
     * @throws Exception if the field cannot be accessed
     */
    private static boolean getValidFlag(PreconditionValidator validator) throws Exception {
        java.lang.reflect.Field validField = validator.getClass().getDeclaredField("valid");
        validField.setAccessible(true);
        return validField.getBoolean(validator);
    }
}
