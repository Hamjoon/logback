package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsMatch_14_STest {

    @Test
    public void testContainsMatch() {
        // Arrange: create a context and populate it with a few status messages
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("Initialization complete", this));
        context.getStatusManager().add(new InfoStatus("An error occurred while processing request", this));
        context.getStatusManager().add(new InfoStatus("Shutdown successful", this));

        // Create the StatusUtil instance bound to the context
        StatusUtil statusUtil = new StatusUtil(context);

        // Act & Assert: verify that a matching regex is detected
        assertTrue("Regex 'error' should match one of the status messages",
                statusUtil.containsMatch("error"));

        // Verify that a non‑matching regex returns false
        assertFalse("Regex 'missing' should not match any status message",
                statusUtil.containsMatch("missing"));

        // Verify that a more complex regex works (case‑insensitive)
        assertTrue("Regex '(?i)shutdown' should match the shutdown message",
                statusUtil.containsMatch("(?i)shutdown"));
    }
}
