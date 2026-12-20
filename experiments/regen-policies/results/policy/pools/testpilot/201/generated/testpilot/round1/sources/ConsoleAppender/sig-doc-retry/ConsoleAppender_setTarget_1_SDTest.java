package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#setTarget(String)}.
 */
public class ConsoleAppender_setTarget_1_SDTest {

    @Test
    public void testSetTarget() {
        // create a ConsoleAppender instance (type parameter is irrelevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // valid value "System.out"
        appender.setTarget("System.out");
        assertEquals("Target should be SystemOut after setting \"System.out\"",
                ConsoleTarget.SystemOut.getName(), appender.getTarget());

        // valid value "System.err"
        appender.setTarget("System.err");
        assertEquals("Target should be SystemErr after setting \"System.err\"",
                ConsoleTarget.SystemErr.getName(), appender.getTarget());

        // capture the number of status messages before supplying an invalid value
        int statusCountBefore = appender.getStatusManager().getCopyOfStatusList().size();

        // invalid value – should be ignored and a warning should be logged
        appender.setTarget("invalid-value");

        // target must remain unchanged (System.err)
        assertEquals("Target must stay SystemErr after an invalid value",
                ConsoleTarget.SystemErr.getName(), appender.getTarget());

        // verify that a WarnStatus was added
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one new status should have been added",
                statusCountBefore + 1, statuses.size());

        Status lastStatus = statuses.get(statuses.size() - 1);
        assertTrue("The new status should be a WarnStatus", lastStatus instanceof WarnStatus);
        assertThat("Warning message should mention unrecognized target",
                lastStatus.getMessage(), Matchers.containsString("Unrecognized target"));
    }
}
