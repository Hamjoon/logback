package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.ConsoleTarget;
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
public class ConsoleAppender_setTarget_1_SBDTest {

    @Test
    public void testSetTarget() {
        // Arrange: create appender and attach a real context so we can inspect statuses.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Act & Assert: valid target "System.out"
        appender.setTarget("System.out");
        assertEquals("System.out", appender.getTarget());

        // Act & Assert: valid target "System.err"
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // Capture the number of status messages before feeding an invalid value.
        int statusCountBefore = context.getStatusManager().getCopyOfStatusList().size();

        // Act: invalid target value
        appender.setTarget("invalidTarget");

        // Assert: target must remain unchanged (still "System.err")
        assertEquals("System.err", appender.getTarget());

        // Assert: a WarnStatus should have been added to the context's status manager.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertThat(statuses.size(), Matchers.greaterThan(statusCountBefore));

        Status lastStatus = statuses.get(statuses.size() - 1);
        assertTrue("Expected a WarnStatus for an unknown target", lastStatus instanceof WarnStatus);
        assertThat(lastStatus.getMessage(), Matchers.containsString("invalidTarget"));
    }
}
