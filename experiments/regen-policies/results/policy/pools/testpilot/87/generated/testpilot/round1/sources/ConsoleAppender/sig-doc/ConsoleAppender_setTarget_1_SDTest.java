package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#setTarget(String)}.
 */
public class ConsoleAppender_setTarget_1_SDTest {

    @Test
    public void testSetTarget() throws Exception {
        // create appender and give it a context so that a StatusManager is available
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setContext(new ContextBase());

        // --------------------------------------------------------------------
        // 1. Verify default target is System.out
        // --------------------------------------------------------------------
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        ConsoleTarget defaultTarget = (ConsoleTarget) targetField.get(appender);
        assertEquals("Default target should be System.out", ConsoleTarget.SystemOut, defaultTarget);

        // --------------------------------------------------------------------
        // 2. Set a valid target "System.err" (case‑insensitive) and verify change
        // --------------------------------------------------------------------
        appender.setTarget("System.err");
        ConsoleTarget afterErr = (ConsoleTarget) targetField.get(appender);
        assertEquals("Target should be changed to System.err", ConsoleTarget.SystemErr, afterErr);

        // --------------------------------------------------------------------
        // 3. Set an invalid target and verify that the target is unchanged
        //    and that a WarnStatus is added to the status manager.
        // --------------------------------------------------------------------
        int statusCountBefore = appender.getStatusManager().getCopyOfStatusList().size();
        appender.setTarget("invalidTargetValue");
        ConsoleTarget afterInvalid = (ConsoleTarget) targetField.get(appender);
        assertEquals("Target must remain unchanged after invalid value", ConsoleTarget.SystemErr, afterInvalid);

        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        assertThat("A new status should have been added", statusList.size(), Matchers.is(statusCountBefore + 1));
        Status lastStatus = statusList.get(statusList.size() - 1);
        assertTrue("The added status must be a WarnStatus", lastStatus instanceof WarnStatus);
        assertThat("WarnStatus message should contain the invalid value",
                lastStatus.getMessage(), Matchers.containsString("invalidTargetValue"));
    }
}
