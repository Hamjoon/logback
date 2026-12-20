package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#setTarget(String)}.
 */
public class ConsoleAppender_setTarget_1_SBTest {

    @Test
    public void testSetTarget() {
        // Create a fresh appender instance.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // -----------------------------------------------------------------
        // 1) Valid target string – the internal target should be updated.
        // -----------------------------------------------------------------
        appender.setTarget("System.err");
        assertEquals("Target should be SystemErr after setting a valid value",
                ConsoleTarget.SystemErr, appender.getTarget());

        // -----------------------------------------------------------------
        // 2) Invalid target string – a WarnStatus must be added and the
        //    previously set target must remain unchanged.
        // -----------------------------------------------------------------
        String invalid = "bogusTarget";
        appender.setTarget(invalid);

        // Verify that a WarnStatus containing the invalid value was recorded.
        StatusManager statusManager = appender.getStatusManager();
        List<Status> statusList = statusManager.getCopyOfStatusList();

        boolean warnFound = false;
        for (Status s : statusList) {
            if (s instanceof WarnStatus && s.getMessage().contains(invalid)) {
                warnFound = true;
                break;
            }
        }
        assertTrue("A WarnStatus for the invalid target should be present", warnFound);

        // Ensure the target has not been altered by the invalid call.
        assertEquals("Target must stay as SystemErr after an invalid setTarget call",
                ConsoleTarget.SystemErr, appender.getTarget());
    }
}
