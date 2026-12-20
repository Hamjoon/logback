package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsException_18_STest {

    @Test
    public void testContainsException() {
        // Arrange: create a context and populate it with statuses, some of which carry exceptions
        ContextBase context = new ContextBase();

        IllegalArgumentException illegalArgEx = new IllegalArgumentException("invalid input");
        // Status that contains the exception we want to detect
        context.getStatusManager().add(new ErrorStatus("error with illegal argument", this, illegalArgEx));

        // Status without an exception (should be ignored by the utility)
        context.getStatusManager().add(new InfoStatus("just an informational message", this));

        // Act: create the utility bound to the context
        StatusUtil statusUtil = new StatusUtil(context);

        // Assert: the utility should find the IllegalArgumentException with a matching message pattern
        assertTrue("Expected to find IllegalArgumentException with matching message",
                statusUtil.containsException(IllegalArgumentException.class, "invalid.*"));

        // Negative case 1: looking for a different exception type should fail
        assertFalse("Should not find NullPointerException when only IllegalArgumentException is present",
                statusUtil.containsException(NullPointerException.class, "invalid.*"));

        // Negative case 2: same exception type but non‑matching message regex should fail
        assertFalse("Should not match when the message regex does not correspond to the exception message",
                statusUtil.containsException(IllegalArgumentException.class, "different.*"));
    }
}
