package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#doAppend(Object)}.
 */
public class AppenderBase_doAppend_2_STest {

    // Simple concrete appender that records whether {@code append} was invoked.
    private static class TestAppender extends AppenderBase<String> {
        boolean appended = false;

        @Override
        protected void append(String eventObject) {
            appended = true;
        }
    }

    @Test
    public void testDoAppend() {
        // --------------------------------------------------------------------
        // 1. Verify that when the appender is NOT started, doAppend returns
        //    without invoking append() and records a WarnStatus.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();
        // Ensure a StatusManager is available even before the appender is started
        appender.setContext(new ContextBase());

        appender.doAppend("first");
        assertFalse("append() must not be called when appender is not started", appender.appended);
        // a WarnStatus should have been added
        boolean hasNotStartedWarn = appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("non started"));
        assertTrue("A WarnStatus about non‑started appender must be present", hasNotStartedWarn);

        // --------------------------------------------------------------------
        // 2. Start the appender and attach a DENY filter.  The filter should
        //    prevent the event from reaching append().
        // --------------------------------------------------------------------
        appender.start();
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);

        // reset flag
        appender.appended = false;
        appender.doAppend("second");
        assertFalse("append() must not be called when filter returns DENY", appender.appended);

        // --------------------------------------------------------------------
        // 3. Remove the filter (or make it neutral) and verify that the event
        //    is now appended.
        // --------------------------------------------------------------------
        appender.clearAllFilters(); // removes the deny filter
        appender.appended = false;
        appender.doAppend("third");
        assertTrue("append() must be called when no filter denies the event", appender.appended);

        // --------------------------------------------------------------------
        // 4. Verify handling of a null event: append() must not be called and a
        //    WarnStatus about a null event must be recorded.
        // --------------------------------------------------------------------
        appender.appended = false;
        appender.doAppend(null);
        assertFalse("append() must not be called for a null event", appender.appended);
        boolean hasNullEventWarn = appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("null event"));
        assertTrue("A WarnStatus about a null event must be present", hasNullEventWarn);
    }
}
