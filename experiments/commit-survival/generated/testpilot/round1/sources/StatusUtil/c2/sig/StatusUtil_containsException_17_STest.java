package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsException_17_STest {

    @Test
    public void testContainsException() {
        // Arrange: create a StatusUtil and populate it with a few Status objects that carry exceptions
        StatusUtil statusUtil = new StatusUtil();

        IllegalArgumentException iae = new IllegalArgumentException("illegal argument");
        NullPointerException npe = new NullPointerException("null pointer");
        RuntimeException re = new RuntimeException("runtime");

        // Add statuses with the above exceptions
        statusUtil.add(new ErrorStatus("first error", this, iae));
        statusUtil.add(new ErrorStatus("second error", this, npe));
        statusUtil.add(new ErrorStatus("third error", this, re));

        // Act & Assert: verify that containsException correctly identifies present exception types
        assertTrue("Should contain IllegalArgumentException", statusUtil.containsException(IllegalArgumentException.class));
        assertTrue("Should contain NullPointerException", statusUtil.containsException(NullPointerException.class));
        assertTrue("Should contain RuntimeException (supertype of the others)", statusUtil.containsException(RuntimeException.class));

        // Verify that a non‑present exception type is reported as absent
        assertFalse("Should not contain IndexOutOfBoundsException", statusUtil.containsException(IndexOutOfBoundsException.class));
    }
}
