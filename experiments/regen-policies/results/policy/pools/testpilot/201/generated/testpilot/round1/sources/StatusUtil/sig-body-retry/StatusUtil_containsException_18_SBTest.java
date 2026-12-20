package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsException_18_SBTest {

    @Test
    public void testContainsException() {
        // Arrange: create a context and a StatusUtil instance
        Context context = new ContextBase();
        StatusUtil statusUtil = new StatusUtil(context);

        // Add a status with an IllegalArgumentException
        IllegalArgumentException iae = new IllegalArgumentException("invalid argument");
        // StatusUtil.addError expects (Object origin, String message, Throwable t)
        statusUtil.addError(this, "something went wrong", iae);

        // Add a status with a RuntimeException that wraps a NullPointerException
        NullPointerException npe = new NullPointerException("null pointer");
        RuntimeException rte = new RuntimeException("runtime failure", npe);
        statusUtil.addError(this, "runtime error", rte);

        // Act & Assert: verify containsException behaviour

        // 1. Direct match on exception type and message regex
        assertTrue("Should find IllegalArgumentException with matching message",
                statusUtil.containsException(IllegalArgumentException.class, "invalid.*"));

        // 2. Null regex should match any message for the given exception type
        assertTrue("Should find IllegalArgumentException regardless of message when regex is null",
                statusUtil.containsException(IllegalArgumentException.class, null));

        // 3. Should find a nested cause (NullPointerException) with matching message
        assertTrue("Should find NullPointerException in the cause chain with matching message",
                statusUtil.containsException(NullPointerException.class, "null pointer"));

        // 4. Should return false for an exception type that was never added
        assertFalse("Should not find NoSuchMethodException",
                statusUtil.containsException(NoSuchMethodException.class, null));

        // 5. Should return false when the message does not match the provided regex
        assertFalse("Should not match IllegalArgumentException with non‑matching regex",
                statusUtil.containsException(IllegalArgumentException.class, "doesnotmatch"));
    }
}
