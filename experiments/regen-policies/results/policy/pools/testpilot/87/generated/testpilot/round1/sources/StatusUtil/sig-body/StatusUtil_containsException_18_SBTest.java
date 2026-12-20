package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsException_18_SBTest {

    @Test
    public void testContainsException() {
        // Arrange: create a real Context and its StatusManager
        Context context = new ContextBase();
        StatusUtil statusUtil = new StatusUtil(context);

        // Build an exception chain: IllegalArgumentException caused by RuntimeException
        RuntimeException cause = new RuntimeException("inner cause");
        IllegalArgumentException iae = new IllegalArgumentException("outer message", cause);

        // Add a Status that carries the exception chain
        ErrorStatus errorStatus = new ErrorStatus("some status", this, iae);
        context.getStatusManager().add(errorStatus);

        // Act & Assert: direct type match with exact message
        assertTrue("Should find IllegalArgumentException with exact message",
                statusUtil.containsException(IllegalArgumentException.class, "outer message"));

        // Act & Assert: regex matching on the message
        assertTrue("Should match message via regex",
                statusUtil.containsException(IllegalArgumentException.class, "outer.*"));

        // Act & Assert: null regex should succeed for matching type regardless of message
        assertTrue("Null regex should return true when type matches",
                statusUtil.containsException(IllegalArgumentException.class, null));

        // Act & Assert: search for the cause type (RuntimeException) with its message
        assertTrue("Should find RuntimeException in the cause chain",
                statusUtil.containsException(RuntimeException.class, "inner cause"));

        // Act & Assert: a type that is not present should return false
        assertFalse("Should return false for a type that does not exist",
                statusUtil.containsException(NullPointerException.class, null));
    }
}
