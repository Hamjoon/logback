package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the behaviour of {@link UnsynchronizedAppenderBase#doAppend(Object)}.
 */
public class UnsynchronizedAppenderBase_doAppend_2_SBTest {

    @Test
    public void testDoAppend() {
        // -----------------------------------------------------------------
        // A minimal concrete appender that records whether append() was called.
        // -----------------------------------------------------------------
        class TestAppender extends UnsynchronizedAppenderBase<String> {
            boolean appended = false;

            @Override
            protected void append(String eventObject) {
                appended = true;
            }
        }

        TestAppender appender = new TestAppender();

        // --------------------------------------------------------------
        // 1) When the appender is NOT started, doAppend should NOT invoke
        //    append() and must add a WarnStatus about the non‑started state.
        // --------------------------------------------------------------
        appender.doAppend("event1");
        assertFalse("append() must not be called when appender is not started", appender.appended);

        assertEquals("Exactly one status should have been added", 1,
                appender.getStatusManager().getCopyOfStatusList().size());
        assertTrue("The status must be a WarnStatus",
                appender.getStatusManager().getCopyOfStatusList().get(0) instanceof WarnStatus);
        assertThat(appender.getStatusManager().getCopyOfStatusList().get(0).getMessage(),
                Matchers.containsString("non started appender"));

        // --------------------------------------------------------------
        // 2) Start the appender and add a filter that DENIES the event.
        //    The event must be dropped and append() must not be called.
        // --------------------------------------------------------------
        appender.start();
        appender.appended = false; // reset flag

        Filter<String> denyFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.DENY;
            }
        };
        appender.addFilter(denyFilter);

        appender.doAppend("event2");
        assertFalse("append() must not be called when filter returns DENY", appender.appended);
        // No new status should have been added.
        assertEquals("Status count must remain unchanged after a denied event", 1,
                appender.getStatusManager().getCopyOfStatusList().size());

        // --------------------------------------------------------------
        // 3) Remove the filter (so the chain returns NEUTRAL) and invoke doAppend
        //    again. This time append() must be executed.
        // --------------------------------------------------------------
        appender.clearAllFilters();
        appender.appended = false; // reset flag

        appender.doAppend("event3");
        assertTrue("append() must be called when filter chain allows the event", appender.appended);
        // Still only the original WarnStatus should be present.
        assertEquals("No additional status should have been added after successful append", 1,
                appender.getStatusManager().getCopyOfStatusList().size());
    }
}
