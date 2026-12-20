package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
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
        // 1. Create a ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // 2. Attach a Context (which creates a StatusManager) and start the appender
        ContextBase context = new ContextBase();
        appender.setContext(context);
        appender.start();

        // 3. Verify the default target is System.out
        assertEquals("System.out", appender.getTarget());

        // 4. Set a valid target "System.err" and verify the change
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // 5. Attempt to set an invalid target; the target must stay unchanged
        appender.setTarget("invalid-value");
        assertEquals("System.err", appender.getTarget());

        // 6. The invalid value should have produced a WarnStatus in the status manager
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        // there must be at least one WarnStatus
        assertThat(statusList, Matchers.hasItem(Matchers.instanceOf(WarnStatus.class)));

        // 7. The warning message should mention the unexpected target value
        boolean messageChecked = false;
        for (Status s : statusList) {
            if (s instanceof WarnStatus) {
                String msg = s.getMessage();
                if (msg != null && msg.contains("invalid-value")) {
                    messageChecked = true;
                    break;
                }
            }
        }
        assertTrue("WarnStatus should contain the invalid target value in its message", messageChecked);
    }
}
