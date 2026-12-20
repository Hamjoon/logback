package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#getTarget()}.
 */
public class ConsoleAppender_getTarget_2_SBTest {

    @Test
    public void testGetTarget() {
        // Create the appender and give it a context so that status messages are recorded.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // 1. Default target should be System.out
        assertEquals("System.out", appender.getTarget());

        // 2. Change target to System.err and verify
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // 3. Attempt to set an invalid target – the target should stay unchanged
        //    and a WarnStatus should be added to the status manager.
        appender.setTarget("InvalidTarget");
        assertEquals("System.err", appender.getTarget());

        // Verify that a WarnStatus containing the invalid target name was recorded.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean warnFound = statusList.stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("InvalidTarget"));
        assertTrue("Expected a WarnStatus for the invalid target value", warnFound);
    }
}
