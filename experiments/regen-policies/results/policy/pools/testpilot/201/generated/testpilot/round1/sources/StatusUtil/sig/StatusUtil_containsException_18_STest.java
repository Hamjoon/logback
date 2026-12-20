package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_containsException_18_STest {

    @Test
    public void testContainsException() {
        // Arrange: create a mock Context and an ErrorStatus that carries an exception
        Context mockContext = Mockito.mock(Context.class);
        IllegalArgumentException exception = new IllegalArgumentException("Invalid argument supplied");
        ErrorStatus errorStatus = new ErrorStatus("Something went wrong", mockContext, exception);

        // Act & Assert: matching exception type and message pattern
        assertTrue("Should detect the IllegalArgumentException with matching message",
                StatusUtil.containsException(errorStatus, IllegalArgumentException.class, "Invalid.*"));

        // Act & Assert: wrong exception type – should not match
        assertFalse("Should not match when the exception type differs",
                StatusUtil.containsException(errorStatus, NullPointerException.class, "Invalid.*"));

        // Act & Assert: correct type but non‑matching message – should not match
        assertFalse("Should not match when the message regex does not fit",
                StatusUtil.containsException(errorStatus, IllegalArgumentException.class, "Something else"));
    }
}
