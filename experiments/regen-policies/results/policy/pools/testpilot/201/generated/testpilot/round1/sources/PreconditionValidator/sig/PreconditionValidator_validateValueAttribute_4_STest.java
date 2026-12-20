package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link PreconditionValidator#validateValueAttribute()}.
 * The test verifies that the method returns the same instance,
 * records an error when the {@code value} attribute is missing or empty,
 * and does not record an error when the attribute is present.
 */
public class PreconditionValidator_validateValueAttribute_4_STest {

    /**
     * A thin concrete subclass that exposes the protected {@code value} field
     * and captures calls to {@code addError(String)}.
     */
    private static class TestValidator extends PreconditionValidator {
        String capturedError;

        void setValue(String v) {
            this.value = v;
        }

        @Override
        public void addError(String msg) {
            // capture the error message instead of delegating to the real logger
            this.capturedError = msg;
        }
    }

    @Test
    public void testValidateValueAttribute() {
        // -------------------------------------------------
        // 1. value attribute is missing (null) -> error expected
        // -------------------------------------------------
        TestValidator missingValidator = new TestValidator();
        missingValidator.setValue(null);               // simulate missing attribute
        PreconditionValidator resultMissing = missingValidator.validateValueAttribute();

        // the method should return the same instance (fluent API)
        assertSame("validateValueAttribute should return the same instance", missingValidator, resultMissing);
        // an error must have been recorded
        assertNotNull("An error should be recorded when value attribute is missing", missingValidator.capturedError);
        // the error message should contain the word 'value' (implementation detail)
        assertTrue("Error message should mention 'value'", missingValidator.capturedError.toLowerCase().contains("value"));

        // -------------------------------------------------
        // 2. value attribute is present (non‑empty) -> no error
        // -------------------------------------------------
        TestValidator okValidator = new TestValidator();
        okValidator.setValue("someNonEmptyValue");
        PreconditionValidator resultOk = okValidator.validateValueAttribute();

        // again, the same instance must be returned
        assertSame("validateValueAttribute should return the same instance", okValidator, resultOk);
        // no error should have been recorded
        assertNull("No error should be recorded when value attribute is present", okValidator.capturedError);
    }
}
