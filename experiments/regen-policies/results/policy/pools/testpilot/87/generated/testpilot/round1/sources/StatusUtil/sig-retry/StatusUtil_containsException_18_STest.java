package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsException_18_STest {

    @Test
    public void testContainsException() {
        // Arrange: create a Status that carries an IllegalArgumentException with a known message
        IllegalArgumentException exception = new IllegalArgumentException("something went wrong");
        ErrorStatus status = new ErrorStatus("error occurred", this, exception);

        // Register the status with the global StatusUtil so that the containsException
        // overloads (which do not take a Status argument) can see it.
        StatusUtil.add(status);

        // Act & Assert: the utility should recognise the exception type and the message pattern
        assertTrue("Should detect IllegalArgumentException with matching message",
                StatusUtil.containsException(IllegalArgumentException.class, "something.*wrong"));

        // Act & Assert: a different exception type must not be reported as present
        assertFalse("Should not match a different exception type",
                StatusUtil.containsException(NullPointerException.class, "something.*wrong"));

        // Act & Assert: a non‑matching message regex must also yield false
        assertFalse("Should not match when the message regex does not fit",
                StatusUtil.containsException(IllegalArgumentException.class, "different"));
    }
}
