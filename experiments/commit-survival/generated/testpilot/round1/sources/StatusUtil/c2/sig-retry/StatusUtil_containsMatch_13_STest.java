package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsMatch_13_STest {

    @Test
    public void testContainsMatch() {
        // ------------------------------------------------------------
        // Arrange – create a real Context and populate it with a few
        // Status objects of different levels and messages.
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // INFO level status
        context.getStatusManager().add(new InfoStatus("info message", this));

        // WARN level status
        context.getStatusManager().add(new WarnStatus("warning occurred", this));

        // ERROR level status
        context.getStatusManager().add(new ErrorStatus("critical error", this));

        // ------------------------------------------------------------
        // Act – create the StatusUtil under test.
        // ------------------------------------------------------------
        StatusUtil statusUtil = new StatusUtil(context);

        // ------------------------------------------------------------
        // Assert – various combinations of level thresholds and regexes.
        // ------------------------------------------------------------

        // 1. Looking for any status at level WARN or higher that contains
        //    the word "error". The ERROR status satisfies both conditions.
        //    The implementation uses Pattern.matches(), therefore the regex
        //    must match the whole message.  Use ".*error.*" to achieve a
        //    substring match.
        assertTrue("Should find an ERROR status matching \"error\"",
                statusUtil.containsMatch(Status.WARN, ".*error.*"));

        // 2. Looking for any status at level ERROR that contains "warning".
        //    The WARN status is below the threshold, so it must not be found.
        //    Again, use a regex that matches the whole message.
        assertFalse("Should not find a WARN status when threshold is ERROR",
                statusUtil.containsMatch(Status.ERROR, ".*warning.*"));

        // 3. Looking for any status at level INFO that contains "info".
        //    The INFO status satisfies the threshold and regex.
        assertTrue("Should find an INFO status matching \"info\"",
                statusUtil.containsMatch(Status.INFO, ".*info.*"));

        // 4. Regex that does not match any message, regardless of level.
        assertFalse("No status message contains \"nonexistent\"",
                statusUtil.containsMatch(Status.INFO, "nonexistent"));
    }
}
