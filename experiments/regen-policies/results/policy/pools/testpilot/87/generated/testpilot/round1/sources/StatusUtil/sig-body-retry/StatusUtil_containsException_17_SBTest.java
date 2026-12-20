package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsException_17_SBTest {

    @Test
    public void testContainsException() {
        // Arrange: create a StatusManager and add a status that carries an IllegalArgumentException
        StatusManager statusManager = new BasicStatusManager();
        IllegalArgumentException iae = new IllegalArgumentException("illegal argument");
        statusManager.add(new ErrorStatus("test error", null, iae));

        // Act & Assert: the exact exception type should be reported as present
        assertTrue("Should contain IllegalArgumentException",
                StatusUtil.containsException(statusManager, IllegalArgumentException.class));

        // Act & Assert: a different exception type that was not added should not be reported
        assertFalse("Should not contain NullPointerException",
                StatusUtil.containsException(statusManager, NullPointerException.class));

        // Act & Assert: a superclass of the added exception should also be reported
        assertTrue("Should contain RuntimeException (superclass of IllegalArgumentException)",
                StatusUtil.containsException(statusManager, RuntimeException.class));
    }
}
