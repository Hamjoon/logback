package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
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
 * Tests for {@link UnsynchronizedAppenderBase#doAppend(Object)}.
 */
public class UnsynchronizedAppenderBase_doAppend_2_STest {

    // Simple concrete appender that records whether {@code append} was invoked.
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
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
        //    early and logs a WarnStatus.
        // --------------------------------------------------------------------
        TestAppender app = new TestAppender();
        app.setName("TEST");
        // No context is set yet – we still want to be able to inspect the status
        // manager, so we provide a ContextBase.
        ContextBase ctx = new ContextBase();
        app.setContext(ctx);

        // Not started → should not invoke append()
        app.doAppend("event-not-started");
        assertFalse("append() must not be called when appender is not started", app.appended);

        // The status manager should contain a WarnStatus about the non‑started appender.
        boolean foundNotStartedWarn = ctx.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("non started"));
        assertTrue("A WarnStatus about a non‑started appender must be recorded", foundNotStartedWarn);

        // --------------------------------------------------------------------
        // 2. Start the appender and attach a DENY filter – doAppend must skip
        //    the event and must not call append().
        // --------------------------------------------------------------------
        app.start();
        assertTrue("Appender must be started", app.isStarted());

        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);
        app.addFilter(denyFilter);

        // Reset flag before the call.
        app.appended = false;
        app.doAppend("event-denied");
        assertFalse("append() must not be called when filter returns DENY", app.appended);

        // --------------------------------------------------------------------
        // 3. Replace the filter with an ACCEPT filter – doAppend must invoke
        //    append().
        // --------------------------------------------------------------------
        app.clearAllFilters(); // remove the deny filter
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);
        app.addFilter(acceptFilter);

        // Reset flag again.
        app.appended = false;
        app.doAppend("event-accepted");
        assertTrue("append() must be called when filter returns ACCEPT", app.appended);

        // --------------------------------------------------------------------
        // 4. Verify that a null event also results in a WarnStatus and no append().
        //    Filters must not interfere with the null‑event handling, therefore
        //    we clear them before the check.
        // --------------------------------------------------------------------
        app.clearAllFilters(); // ensure filter chain does not affect null handling
        app.appended = false;
        app.doAppend(null);
        assertFalse("append() must not be called for a null event", app.appended);
        boolean foundNullEventWarn = ctx.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("Null event"));
        assertTrue("A WarnStatus about a null event must be recorded", foundNullEventWarn);
    }
}
