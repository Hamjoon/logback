package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link AppenderBase#start()}.
 */
public class AppenderBase_start_4_SBTest {

    /**
     * Simple concrete appender used for testing.
     */
    private static class TestAppender extends AppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // no‑op
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. Normal start – a context is supplied, the appender should become started.
        // -------------------------------------------------
        TestAppender withContext = new TestAppender();
        withContext.setContext(new ContextBase());
        withContext.setName("WITH_CONTEXT");
        assertFalse("Appender should not be started before start()", withContext.isStarted());

        withContext.start();

        assertTrue("Appender should be started after start()", withContext.isStarted());

        // -------------------------------------------------
        // 2. Start without a context – a WarnStatus must be added and the appender must stay stopped.
        // -------------------------------------------------
        TestAppender withoutContext = new TestAppender();
        withoutContext.setName("WITHOUT_CONTEXT");
        // ensure no context is set
        assertNull("Context should be null before start()", withoutContext.getContext());

        withoutContext.start();

        assertFalse("Appender must not be started when context is missing", withoutContext.isStarted());

        // Retrieve the status list via the StatusManager (compatible with older Logback versions)
        List<Status> statusList = withoutContext.getStatusManager().getCopyOfStatusList();
        assertThat("A WarnStatus should be recorded", statusList,
                Matchers.hasItem(Matchers.instanceOf(WarnStatus.class)));

        // Verify the warning message mentions the appender name
        WarnStatus warn = (WarnStatus) statusList.stream()
                .filter(s -> s instanceof WarnStatus)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected a WarnStatus"));
        assertThat("WarnStatus message should contain the appender name",
                warn.getMessage(), Matchers.containsString("WITHOUT_CONTEXT"));
    }
}
