package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#containsException(ch.qos.logback.core.status.Status, Class, String)}.
 */
public class StatusUtil_containsException_18_STest {

    @Test
    public void testContainsException() {
        // Arrange – mock a Context (required by Status constructors)
        Context ctx = Mockito.mock(Context.class);

        // Create an exception with a known message
        RuntimeException exception = new RuntimeException("boom");

        // Build a Status that carries the exception
        ErrorStatus status = new ErrorStatus("error occurred", ctx, exception);

        // Act & Assert – matching type and regex should be found
        assertTrue("Should detect matching exception type and message regex",
                StatusUtil.containsException(status, RuntimeException.class, "b.*"));

        // Act & Assert – different exception type must not be reported
        assertFalse("Should not match a different exception type",
                StatusUtil.containsException(status, IllegalArgumentException.class, "b.*"));

        // Act & Assert – same type but non‑matching regex must fail
        assertFalse("Should not match when the message regex does not fit",
                StatusUtil.containsException(status, RuntimeException.class, "nope"));

        // Act & Assert – a null regex means “any message” for the correct type
        assertTrue("Null regex should match any message for the correct exception type",
                StatusUtil.containsException(status, RuntimeException.class, null));
    }
}
