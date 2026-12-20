package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.Test;
import static org.junit.Assert.*;

public class PreconditionValidator_addMissingAttributeError_8_SBTest {

    @Test
    public void testAddMissingAttributeError() {
        // Create a concrete instance that captures the error message and supplies a known location suffix.
        PreconditionValidator validator = new PreconditionValidator() {
            private String capturedError;

            @Override
            public void addError(String msg) {
                // Capture the error message instead of delegating to a real Context.
                this.capturedError = msg;
            }

            @Override
            protected String getLocationSuffix() {
                // Return a deterministic suffix so we can assert the full message.
                return "line 42";
            }

            public String getCapturedError() {
                return capturedError;
            }
        };

        // Invoke the method under test.
        validator.addMissingAttributeError("foo");

        // Build the expected message according to the implementation:
        // "Missing attribute [" + attributeName + "]. " + getLocationSuffix()
        String expectedMessage = "Missing attribute [foo]. line 42";

        // Verify that the captured error matches the expected format.
        assertEquals("The error message should contain the missing attribute name and the location suffix",
                expectedMessage, ((PreconditionValidator) validator).getCapturedError());
    }
}
