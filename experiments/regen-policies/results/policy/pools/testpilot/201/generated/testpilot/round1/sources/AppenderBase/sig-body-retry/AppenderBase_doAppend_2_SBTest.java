package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the behaviour of {@link AppenderBase#doAppend(Object)}.
 * The test covers:
 * <ul>
 *   <li>Appending when the appender is not started (a WarnStatus is added).</li>
 *   <li>Filter chain denial (append is not invoked).</li>
 *   <li>Successful append when filters allow it.</li>
 *   <li>Exception handling – an error status is added when {@code append} throws.</li>
 * </ul>
 */
public class AppenderBase_doAppend_2_SBTest {

    /** Simple concrete appender that records calls to {@code append}. */
    private static class RecordingAppender extends AppenderBase<String> {
        int appendCount = 0;
        boolean shouldThrow = false;
        RuntimeException exceptionToThrow = new RuntimeException("boom");

        @Override
        protected void append(String eventObject) {
            appendCount++;
            if (shouldThrow) {
                throw exceptionToThrow;
            }
        }
    }

    @Test
    public void testDoAppend() {
        // --------------------------------------------------------------------
        // 1. Appender not started – should emit a WarnStatus and not call append
        // --------------------------------------------------------------------
        RecordingAppender appender = new RecordingAppender();
        // not started on purpose
        appender.doAppend("first");
        assertEquals("append must not be called when not started", 0, appender.appendCount);
        StatusManager sm = appender.getStatusManager();
        assertNotNull("StatusManager must be present", sm);
        // there should be exactly one WarnStatus about non‑started appender
        Status warn = sm.getCopyOfStatusList().stream()
                .filter(s -> s instanceof WarnStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("A WarnStatus should have been added", warn);
        assertThat(warn.getMessage(), containsString("non started appender"));

        // --------------------------------------------------------------------
        // 2. Started appender with a DENY filter – append must be skipped
        // --------------------------------------------------------------------
        appender.start(); // now the appender is started
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);
        appender.clearAllFilters();
        appender.addFilter(denyFilter);

        appender.doAppend("second");
        assertEquals("append must not be called when filter denies", 0, appender.appendCount);
        // No new error or warn status should be added by the deny path
        assertThat(sm.getCopyOfStatusList().size(), is(1)); // only the previous warn

        // --------------------------------------------------------------------
        // 3. Started appender with a NEUTRAL filter – append must be invoked
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        appender.clearAllFilters();
        appender.addFilter(neutralFilter);
        // reset counter
        appender.appendCount = 0;

        appender.doAppend("third");
        assertEquals("append must be called once when filter allows", 1, appender.appendCount);
        // No extra status should have been added
        assertThat(sm.getCopyOfStatusList().size(), is(1));

        // --------------------------------------------------------------------
        // 4. Append throws an exception – an error status must be recorded
        // --------------------------------------------------------------------
        appender.clearAllFilters(); // no filter interference
        appender.appendCount = 0;
        appender.shouldThrow = true; // make append throw
        appender.doAppend("fourth");

        // append was attempted (counter incremented before exception)
        assertEquals("append should have been entered before throwing", 1, appender.appendCount);
        // an error status must have been added
        Status error = sm.getCopyOfStatusList().stream()
                .filter(s -> s.getLevel() == Status.ERROR)
                .findFirst()
                .orElse(null);
        assertNotNull("An error status should have been added after exception", error);
        assertThat(error.getMessage(), containsString("failed to append"));
        // use getThrowable() – the Status class does not expose getThrowableProxy()
        assertNotNull("Throwable should be attached to the error status", error.getThrowable());
        assertThat(error.getThrowable().getMessage(), containsString("boom"));
    }
}
