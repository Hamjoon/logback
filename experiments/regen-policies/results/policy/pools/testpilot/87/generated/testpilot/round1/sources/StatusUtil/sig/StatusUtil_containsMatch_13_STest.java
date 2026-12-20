package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsMatch_13_STest {

    @Test
    public void testContainsMatch() {
        // Set up a concrete Context and populate it with a few Status objects.
        ContextBase context = new ContextBase();

        // Add statuses of different levels and messages.
        context.getStatusManager().add(new InfoStatus("info ok", this));
        context.getStatusManager().add(new WarnStatus("warn something", this));
        context.getStatusManager().add(new ErrorStatus("error occurred", this));

        // Create the utility under test.
        StatusUtil util = new StatusUtil(context);

        // 1. The regex matches an ERROR level message and the level filter is ERROR → true.
        assertTrue("Should find a matching ERROR status", util.containsMatch(Status.ERROR, "error"));

        // 2. The regex matches a WARN level message but the level filter is ERROR → false.
        assertFalse("WARN does not satisfy ERROR level filter", util.containsMatch(Status.ERROR, "warn"));

        // 3. The regex matches a WARN level message and the level filter is WARN → true.
        assertTrue("Should find a matching WARN status", util.containsMatch(Status.WARN, "warn"));

        // 4. The regex matches an INFO level message but the level filter is WARN → false
        //    because INFO is below the requested minimum level.
        assertFalse("INFO does not satisfy WARN level filter", util.containsMatch(Status.WARN, "info"));
    }
}
