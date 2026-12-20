package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link PreconditionValidator#addMissingAttributeError(String)}.
 */
public class PreconditionValidator_addMissingAttributeError_8_SBTest {

    /**
     * A concrete subclass that records the error message and supplies a deterministic
     * location suffix. It simply forwards the required constructor arguments with
     * harmless dummy values.
     */
    private static class TestValidator extends PreconditionValidator {
        private String capturedError;

        TestValidator() {
            // The real PreconditionValidator constructor requires:
            //   ContextAware, InterpretationContext, String (tag name), Attributes
            // We can safely pass dummy / null values because the test does not rely on them.
            super(new ContextAwareBase(), new InterpretationContext(), "dummyTag", (Attributes) null);
        }

        @Override
        public void addError(String msg) {
            // Capture the message instead of delegating to a real Context.
            this.capturedError = msg;
        }

        @Override
        public String getLocationSuffix() {
            // Return a deterministic suffix so the test can assert the exact message.
            return "line 42";
        }

        public String getCapturedError() {
            return capturedError;
        }
    }

    @Test
    public void testAddMissingAttributeError() {
        // Arrange
        TestValidator validator = new TestValidator();

        // Act
        validator.addMissingAttributeError("foo");

        // Assert
        String expectedMessage = "Missing attribute [foo]. line 42";
        assertEquals("The error message should contain the missing attribute name and the location suffix",
                expectedMessage, validator.getCapturedError());
    }
}
