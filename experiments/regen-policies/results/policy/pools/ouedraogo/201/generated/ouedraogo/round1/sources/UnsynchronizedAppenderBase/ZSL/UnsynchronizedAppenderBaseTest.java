package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link UnsynchronizedAppenderBase}.
 */
public class UnsynchronizedAppenderBaseTest {

    /**
     * Simple concrete appender used for the tests.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        final List<String> errorMessages = new ArrayList<>();
        final List<Status> statusMessages = new ArrayList<>();
        int appendCount = 0;
        boolean throwOnAppend = false;

        @Override
        protected void append(String event) {
            appendCount++;
            if (throwOnAppend) {
                throw new RuntimeException("forced failure");
            }
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addStatus(Status status) {
            statusMessages.add(status);
        }
    }

    /**
     * Appender that deliberately re‑enters {@code doAppend} from within {@code append}
     * to test the guard logic.
     */
    private static class GuardAppender extends TestAppender {
        @Override
        protected void append(String event) {
            // first normal handling
            super.append(event);
            // attempt re‑entry – should be ignored by the guard
            this.doAppend(event);
        }
    }

    /**
     * Simple filter that returns a configurable {@link FilterReply}.
     */
    private static class SimpleFilter extends Filter<String> {
        private final FilterReply reply;

        SimpleFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    @Test
    public void testNameAndToString() {
        TestAppender appender = new TestAppender();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
        assertEquals(TestAppender.class.getName() + "[myAppender]", appender.toString());
    }

    @Test
    public void testStartStopLifecycle() {
        TestAppender appender = new TestAppender();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testDoAppendWhenNotStartedAddsWarnStatusUpToLimit() {
        TestAppender appender = new TestAppender();
        appender.setName("notStarted");

        // Four calls – only three warnings should be recorded (ALLOWED_REPEATS = 3)
        for (int i = 0; i < 4; i++) {
            appender.doAppend("event");
        }

        // Verify that no append happened
        assertEquals(0, appender.appendCount);

        // Verify that exactly three WarnStatus objects were added
        assertEquals(3, appender.statusMessages.size());
        for (Status s : appender.statusMessages) {
            assertTrue(s instanceof WarnStatus);
        }
    }

    @Test
    public void testGuardPreventsReentry() {
        GuardAppender appender = new GuardAppender();
        appender.setName("guard");
        appender.start();

        appender.doAppend("event");

        // append should have been executed exactly once despite the recursive call
        assertEquals(1, appender.appendCount);
    }

    @Test
    public void testFilterDenyStopsAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("filterDeny");
        appender.addFilter(new SimpleFilter(FilterReply.DENY));
        appender.start();

        appender.doAppend("event");

        // Append must not be called because the filter denied the event
        assertEquals(0, appender.appendCount);
    }

    @Test
    public void testFilterNeutralAllowsAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("filterNeutral");
        appender.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        appender.start();

        appender.doAppend("event");

        // Append should be called once (NEUTRAL does not stop the flow)
        assertEquals(1, appender.appendCount);
    }

    @Test
    public void testAppendExceptionAddsErrorUpToLimit() {
        TestAppender appender = new TestAppender();
        appender.setName("exceptionAppender");
        appender.throwOnAppend = true;
        appender.start();

        // Four calls – only three error messages should be recorded (ALLOWED_REPEATS = 3)
        for (int i = 0; i < 4; i++) {
            appender.doAppend("event");
        }

        // Verify that three error messages were captured
        assertEquals(3, appender.errorMessages.size());
        for (String msg : appender.errorMessages) {
            assertTrue(msg.contains("Appender [exceptionAppender] failed to append."));
        }
    }

    @Test
    public void testFilterAttachableMethods() {
        TestAppender appender = new TestAppender();

        // Initially empty
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        SimpleFilter f1 = new SimpleFilter(FilterReply.NEUTRAL);
        SimpleFilter f2 = new SimpleFilter(FilterReply.DENY);

        appender.addFilter(f1);
        appender.addFilter(f2);

        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, filters.size());
        assertTrue(filters.contains(f1));
        assertTrue(filters.contains(f2));

        // Clear filters and verify list is empty again
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }
}
