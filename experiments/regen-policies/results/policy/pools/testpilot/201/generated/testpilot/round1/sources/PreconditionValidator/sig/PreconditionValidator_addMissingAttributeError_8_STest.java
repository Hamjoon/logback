package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link PreconditionValidator#addMissingAttributeError(String)}.
 */
public class PreconditionValidator_addMissingAttributeError_8_STest {

    @Test
    public void testAddMissingAttributeError() {
        // Arrange: create a mock interpretation context and a testable validator
        SaxEventInterpretationContext mockIcn = Mockito.mock(SaxEventInterpretationContext.class);
        TestablePreconditionValidator validator = new TestablePreconditionValidator(mockIcn);

        // Act: invoke the method under test
        validator.addMissingAttributeError("myAttribute");

        // Assert: the generated error message must match the expected format
        assertEquals("Missing required attribute [myAttribute]", validator.lastErrorMessage);
    }

    /**
     * A thin subclass of {@link PreconditionValidator} that captures the
     * message passed to {@code addError(String)} so that we can assert on it
     * without needing a full Logback context.
     */
    private static class TestablePreconditionValidator extends PreconditionValidator {
        String lastErrorMessage;

        TestablePreconditionValidator(SaxEventInterpretationContext ic) {
            super(ic);
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
        }
    }
}
