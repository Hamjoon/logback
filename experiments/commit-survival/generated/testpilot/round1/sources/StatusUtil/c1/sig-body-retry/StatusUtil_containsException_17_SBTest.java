package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsException_17_SBTest {

    @Test
    public void testContainsException() {
        // Arrange – create a context and a StatusUtil bound to it
        Context context = new ContextBase();
        StatusUtil statusUtil = new StatusUtil(context);

        // No status has been recorded yet → should return false for any exception type
        assertFalse("Should be false when no status is present",
                statusUtil.containsException(RuntimeException.class));

        // Add a status that carries an IllegalArgumentException (subclass of RuntimeException)
        IllegalArgumentException iae = new IllegalArgumentException("test");
        context.getStatusManager().add(new ErrorStatus("illegal argument", null, iae));

        // The exact exception type should be detected
        assertTrue("Should detect IllegalArgumentException",
                statusUtil.containsException(IllegalArgumentException.class));

        // The current implementation of StatusUtil.containsException checks for exact
        // class equality, not for subclass relationships. Therefore a RuntimeException
        // (super‑class of IllegalArgumentException) must NOT be detected.
        assertFalse("Should NOT detect RuntimeException via subclass relationship",
                statusUtil.containsException(RuntimeException.class));

        // An unrelated exception type must not be detected
        assertFalse("Should not detect IOException when only IllegalArgumentException is present",
                statusUtil.containsException(java.io.IOException.class));
    }
}
