package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#doAppend(Object)}.
 */
public class UnsynchronizedAppenderBase_doAppend_2_SBTest {

    @Test
    public void testDoAppend() {
        // a shared LoggerContext provides a non‑null StatusManager for all appenders
        LoggerContext loggerContext = new LoggerContext();

        // -------------------------------------------------
        // 1. Not started – should not append and should log a WarnStatus
        // -------------------------------------------------
        TestAppender appNotStarted = new TestAppender();
        appNotStarted.setContext(loggerContext);
        appNotStarted.setName("appNotStarted");
        appNotStarted.doAppend("event1");
        assertFalse("append must not be invoked when appender is not started", appNotStarted.appended);
        List<ch.qos.logback.core.status.Status> statuses1 =
                appNotStarted.getStatusManager().getCopyOfStatusList();
        assertThat("a WarnStatus must be added for non‑started appender",
                statuses1,
                Matchers.hasItem(
                        Matchers.hasProperty("message",
                                Matchers.containsString("Attempted to append to non started appender"))));

        // -------------------------------------------------
        // 2. Started + filter DENY – should not invoke append
        // -------------------------------------------------
        TestAppender appDenied = new TestAppender();
        appDenied.setContext(loggerContext);
        appDenied.setName("appDenied");
        appDenied.start();

        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.any())).thenReturn(FilterReply.DENY);
        appDenied.addFilter(denyFilter);

        appDenied.doAppend("event2");
        assertFalse("append must not be invoked when filter denies", appDenied.appended);
        Mockito.verify(denyFilter).decide("event2");

        // -------------------------------------------------
        // 3. Started + filter (or no filter) ACCEPT – should invoke append
        // -------------------------------------------------
        TestAppender appAccepted = new TestAppender();
        appAccepted.setContext(loggerContext);
        appAccepted.setName("appAccepted");
        appAccepted.start();
        appAccepted.doAppend("event3");
        assertTrue("append must be invoked when appender is started and filter allows", appAccepted.appended);

        // -------------------------------------------------
        // 4. Guard re‑entrancy – recursive doAppend must be ignored
        // -------------------------------------------------
        ReentrantAppender appReentrant = new ReentrantAppender();
        appReentrant.setContext(loggerContext);
        appReentrant.setName("appReentrant");
        appReentrant.start();
        appReentrant.doAppend("first");
        assertEquals("append must be executed only once despite recursive call", 1, appReentrant.appendCount);

        // -------------------------------------------------
        // 5. Exception handling – append throws, an ErrorStatus must be recorded
        // -------------------------------------------------
        ExceptionAppender appException = new ExceptionAppender();
        appException.setContext(loggerContext);
        appException.setName("appException");
        appException.start();
        appException.doAppend("event5");
        List<ch.qos.logback.core.status.Status> statuses5 =
                appException.getStatusManager().getCopyOfStatusList();
        assertThat("an ErrorStatus must be added when append throws",
                statuses5,
                Matchers.hasItem(
                        Matchers.hasProperty("message",
                                Matchers.containsString("failed to append"))));
    }

    // -------------------------------------------------------------------------
    // Helper appender implementations
    // -------------------------------------------------------------------------

    /** Simple appender that records whether {@code append} was called. */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        boolean appended = false;

        @Override
        protected void append(String eventObject) {
            appended = true;
        }
    }

    /** Appender that attempts a recursive call to {@code doAppend} from within {@code append}. */
    private static class ReentrantAppender extends UnsynchronizedAppenderBase<String> {
        int appendCount = 0;

        @Override
        protected void append(String eventObject) {
            appendCount++;
            // Attempt a recursive append – the guard should prevent the second execution.
            if (appendCount == 1) {
                doAppend("second");
            }
        }
    }

    /** Appender whose {@code append} method always throws an exception. */
    private static class ExceptionAppender extends UnsynchronizedAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            throw new RuntimeException("boom");
        }
    }
}
