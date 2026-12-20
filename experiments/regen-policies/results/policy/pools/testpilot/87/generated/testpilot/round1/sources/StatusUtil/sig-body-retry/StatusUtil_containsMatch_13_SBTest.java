package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsMatch_13_SBTest {

    @Test
    public void testContainsMatch() {
        // Arrange – create a context and populate it with a few Status objects
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("Info message", this));
        context.getStatusManager().add(new ErrorStatus("Critical error occurred", this));

        // StatusUtil works on the supplied context
        StatusUtil statusUtil = new StatusUtil(context);

        // Act & Assert – verify that the utility correctly detects matches

        // 1. Exact text match at INFO level (should be true)
        // String.matches() requires the whole string to match, therefore we use a regex that
        // matches the complete message.
        assertTrue("Should find INFO level message containing 'Info'",
                statusUtil.containsMatch(Status.INFO, "Info.*"));

        // 2. Exact text match at ERROR level (should be true)
        // The message contains the word "error", so we surround it with .* to match the whole string.
        assertTrue("Should find ERROR level message containing 'error'",
                statusUtil.containsMatch(Status.ERROR, ".*error.*"));

        // 3. Request WARN level – INFO messages are below WARN, so should be false
        assertFalse("WARN level should not match INFO message",
                statusUtil.containsMatch(Status.WARN, "Info.*"));

        // 4. Regex match – wildcard after 'Info' (should be true)
        assertTrue("Regex 'Info.*' should match the INFO message",
                statusUtil.containsMatch(Status.INFO, "Info.*"));

        // 5. Non‑matching regex (should be false)
        assertFalse("Regex 'NoMatch' should not match any message",
                statusUtil.containsMatch(Status.INFO, "NoMatch"));
    }
}
