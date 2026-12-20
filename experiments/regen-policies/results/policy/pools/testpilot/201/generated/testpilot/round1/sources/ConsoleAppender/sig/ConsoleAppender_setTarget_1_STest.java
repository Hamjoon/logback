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
public class ConsoleAppender_setTarget_1_STest {

    @Test
    public void testSetTarget() {
        // ----- valid values -------------------------------------------------
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // default target should be System.out
        assertEquals(ConsoleTarget.SYSTEM_OUT.getName(), appender.getTarget());

        // set to System.err (case‑sensitive)
        appender.setTarget("System.err");
        assertEquals(ConsoleTarget.SYSTEM_ERR.getName(), appender.getTarget());

        // set to System.out using a different case (case‑insensitive)
        appender.setTarget("system.out");
        assertEquals(ConsoleTarget.SYSTEM_OUT.getName(), appender.getTarget());

        // ----- invalid value ------------------------------------------------
        ConsoleAppender<Object> badAppender = new ConsoleAppender<>();

        // invoke with an unexpected value
        badAppender.setTarget("bogus");

        // a WarnStatus should have been added to the status manager
        List<Status> statusList = badAppender.getStatusManager().getCopyOfStatusList();
        assertThat(statusList, Matchers.hasItem(Matchers.instanceOf(WarnStatus.class)));

        // the warning message must contain the supplied bogus value
        boolean messageMatches = statusList.stream()
                .filter(s -> s instanceof WarnStatus)
                .anyMatch(s -> s.getMessage().contains("bogus"));
        assertTrue("WarnStatus message should mention the invalid target", messageMatches);
    }
}
