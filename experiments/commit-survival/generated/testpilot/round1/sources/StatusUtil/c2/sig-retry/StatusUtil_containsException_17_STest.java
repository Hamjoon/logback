package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsException_17_STest {

    @Test
    public void testContainsException() {
        // Arrange: create a StatusManager and populate it with a few Status objects that carry exceptions
        StatusManager statusManager = new BasicStatusManager();

        IllegalArgumentException iae = new IllegalArgumentException("illegal argument");
        NullPointerException npe = new NullPointerException("null pointer");
        RuntimeException re = new RuntimeException("runtime");

        // Add statuses with the above exceptions
        statusManager.add(new ErrorStatus("first error", this, iae));
        statusManager.add(new ErrorStatus("second error", this, npe));
        statusManager.add(new ErrorStatus("third error", this, re));

        // Act & Assert: verify that containsException correctly identifies present exception types
        assertTrue("Should contain IllegalArgumentException",
                StatusUtil.containsException(statusManager, IllegalArgumentException.class));
        assertTrue("Should contain NullPointerException",
                StatusUtil.containsException(statusManager, NullPointerException.class));
        assertTrue("Should contain RuntimeException (supertype of the others)",
                StatusUtil.containsException(statusManager, RuntimeException.class));

        // Verify that a non‑present exception type is reported as absent
        assertFalse("Should not contain IndexOutOfBoundsException",
                StatusUtil.containsException(statusManager, IndexOutOfBoundsException.class));
    }
}
