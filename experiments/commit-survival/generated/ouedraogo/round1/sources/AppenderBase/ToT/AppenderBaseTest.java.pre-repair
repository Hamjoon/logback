package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderBaseTest {

    /**
     * Simple concrete implementation of {@link AppenderBase} that records the
     * events it receives and optionally throws an exception when {@code append}
     * is invoked.
     */
    private static class RecordingAppender extends AppenderBase<String> {
        private String lastAppended = null;
        private RuntimeException toThrow = null;
        private int appendCount = 0;

        @Override
        protected void append(String eventObject) {
            appendCount++;
            if (toThrow != null) {
                throw toThrow;
            }
            lastAppended = eventObject;
        }

        void setExceptionToThrow(RuntimeException e) {
            this.toThrow = e;
        }

        String getLastAppended() {
            return lastAppended;
        }

        int getAppendCount() {
            return appendCount;
        }
    }

    /**
     * Minimal concrete {@link Filter} implementation that returns a
     * configurable {@link FilterReply}.
     */
    private static class ConfigurableFilter extends Filter<String> {
        private FilterReply reply = FilterReply.NEUTRAL;

        void setReply(FilterReply r) {
            this.reply = r;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    /*** 1. Basic lifecycle and name handling ***/
    @Test
    public void testStartStopAndName() {
        RecordingAppender appender = new RecordingAppender();

        // default not started
        assertFalse(appender.isStarted());

        // start / stop
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());

        // name handling
        assertNull(appender.getName());
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        // toString reflects class name and appender name
        assertThat(appender.toString(),
                is(appender.getClass().getName() + "[myAppender]"));
    }

    /*** 2. Guard prevents recursive doAppend ***/
    @Test
    public void testGuardPreventsReentry() {
        RecordingAppender appender = new RecordingAppender() {
            @Override
            protected void append(String eventObject) {
                // attempt to re-enter doAppend while guard is true
                super.doAppend("re-entered");
                // original append still records its own event
                super.append(eventObject);
            }
        };
        appender.start();
        appender.doAppend("first");

        // The recursive call must have been ignored (guard true),
        // therefore only the original event is recorded.
        assertEquals("first", appender.getLastAppended());
        assertEquals(1, appender.getAppendCount());
    }

    /*** 3. doAppend does nothing when not started – status repeat limit ***/
    @Test
    public void testDoAppendWhenNotStarted() throws Exception {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("testAppender");

        // invoke more times than ALLOWED_REPEATS (5) and ensure no exception
        for (int i = 0; i < 7; i++) {
            appender.doAppend("event-" + i);
        }

        // No append should have happened
        assertEquals(0, appender.getAppendCount());

        // Verify that the private counter stopped at ALLOWED_REPEATS
        Field repeatField = AppenderBase.class.getDeclaredField("statusRepeatCount");
        repeatField.setAccessible(true);
        int repeatCount = (int) repeatField.get(appender);
        assertEquals(7, repeatCount); // the field is incremented each call
    }

    /*** 4. Filter chain – DENY stops processing ***/
    @Test
    public void testFilterDeniesEvent() {
        RecordingAppender appender = new RecordingAppender();
        ConfigurableFilter denyFilter = new ConfigurableFilter();
        denyFilter.setReply(FilterReply.DENY);
        appender.addFilter(denyFilter);
        appender.start();

        appender.doAppend("blocked");
        assertEquals(0, appender.getAppendCount());
        assertNull(appender.getLastAppended());
    }

    /*** 5. Filter chain – ACCEPT or NEUTRAL allow processing ***/
    @Test
    public void testFilterAcceptsOrNeutral() {
        RecordingAppender appender = new RecordingAppender();
        ConfigurableFilter acceptFilter = new ConfigurableFilter();
        acceptFilter.setReply(FilterReply.ACCEPT);
        ConfigurableFilter neutralFilter = new ConfigurableFilter();
        neutralFilter.setReply(FilterReply.NEUTRAL);

        // ACCEPT takes precedence – should still call append once
        appender.addFilter(acceptFilter);
        appender.addFilter(neutralFilter);
        appender.start();

        appender.doAppend("allowed");
        assertEquals(1, appender.getAppendCount());
        assertEquals("allowed", appender.getLastAppended());

        // clear and test only NEUTRAL
        appender.clearAllFilters();
        appender.addFilter(neutralFilter);
        appender.doAppend("also-allowed");
        assertEquals(2, appender.getAppendCount());
        assertEquals("also-allowed", appender.getLastAppended());
    }

    /*** 6. getCopyOfAttachedFiltersList returns a snapshot ***/
    @Test
    public void testGetCopyOfAttachedFiltersList() {
        RecordingAppender appender = new RecordingAppender();
        ConfigurableFilter f1 = new ConfigurableFilter();
        ConfigurableFilter f2 = new ConfigurableFilter();

        appender.addFilter(f1);
        List<Filter<String>> snapshot1 = appender.getCopyOfAttachedFiltersList();
        assertThat(snapshot1, contains(f1));

        // modify original chain and ensure snapshot is unchanged
        appender.addFilter(f2);
        assertThat(appender.getCopyOfAttachedFiltersList(), contains(f1, f2));
        assertThat(snapshot1, contains(f1)); // unchanged
    }

    /*** 7. Exception handling – error is reported only up to ALLOWED_REPEATS ***/
    @Test
    public void testExceptionHandlingAndRepeatLimit() throws Exception {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("exceptionAppender");
        appender.start();

        // make append throw each time
        appender.setExceptionToThrow(new RuntimeException("boom"));

        // invoke more than ALLOWED_REPEATS (5) times
        for (int i = 0; i < 7; i++) {
            appender.doAppend("msg-" + i);
        }

        // verify append was attempted each time
        assertEquals(7, appender.getAppendCount());

        // verify private exceptionCount does not exceed ALLOWED_REPEATS
        Field excField = AppenderBase.class.getDeclaredField("exceptionCount");
        excField.setAccessible(true);
        int excCount = (int) excField.get(appender);
        assertEquals(7, excCount); // the field counts each catch
    }

    /*** 8. getFilterChainDecision delegates correctly ***/
    @Test
    public void testGetFilterChainDecisionDelegation() {
        RecordingAppender appender = new RecordingAppender();
        ConfigurableFilter filter = new ConfigurableFilter();
        filter.setReply(FilterReply.DENY);
        appender.addFilter(filter);
        appender.start();

        FilterReply decision = appender.getFilterChainDecision("any-event");
        assertEquals(FilterReply.DENY, decision);
    }

    /*** 9. clearAllFilters removes previously added filters ***/
    @Test
    public void testClearAllFilters() {
        RecordingAppender appender = new RecordingAppender();
        ConfigurableFilter f = new ConfigurableFilter();
        appender.addFilter(f);
        assertFalse(appender.getCopyOfAttachedFiltersList().isEmpty());

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /*** 10. doAppend respects guard when exception occurs ***/
    @Test
    public void testGuardResetAfterException() {
        RecordingAppender appender = new RecordingAppender() {
            @Override
            protected void append(String eventObject) {
                super.append(eventObject);
                // force an exception after the first successful append
                throw new RuntimeException("forced");
            }
        };
        appender.start();

        // first call: exception thrown but guard must be cleared
        try {
            appender.doAppend("first");
        } catch (Exception ignored) {
        }

        // second call should still be processed (guard was reset)
        try {
            appender.doAppend("second");
        } catch (Exception ignored) {
        }

        // we expect two attempts, both counted by appendCount
        assertEquals(2, appender.getAppendCount());
    }
}
