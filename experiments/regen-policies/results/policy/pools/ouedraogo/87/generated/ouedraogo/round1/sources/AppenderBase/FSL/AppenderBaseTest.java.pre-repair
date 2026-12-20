package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderBaseTest {

    /*** Helper concrete appender used in the tests ***/
    private static class TestAppender extends AppenderBase<String> {
        final List<String> appended = new ArrayList<>();
        final List<Status> statusList = new ArrayList<>();
        final List<String> errorMessages = new ArrayList<>();

        // flag used to detect recursive calls
        boolean recursiveCallDetected = false;

        @Override
        protected void append(String eventObject) {
            // For the recursive‑call test we deliberately invoke doAppend again.
            if ("RECURSE".equals(eventObject) && !recursiveCallDetected) {
                recursiveCallDetected = true; // mark that we are inside the first append
                // this second call must be ignored because of the guard
                this.doAppend(eventObject + "-inner");
            } else {
                appended.add(eventObject);
            }
        }

        @Override
        public void addStatus(Status status) {
            statusList.add(status);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }
    }

    /*** Simple filter that always returns the supplied reply ***/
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
    public void testAppendWhenStartedAndNoFilters() {
        TestAppender appender = new TestAppender();
        appender.setName("myAppender");
        appender.start();

        appender.doAppend("hello");
        assertEquals(1, appender.appended.size());
        assertEquals("hello", appender.appended.get(0));
    }

    @Test
    public void testAppendWhenNotStartedAddsWarnStatusAndDoesNotAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("notStarted");

        // first five calls should generate a WarnStatus each
        for (int i = 0; i < 5; i++) {
            appender.doAppend("msg" + i);
            assertEquals(i + 1, appender.statusList.size());
            assertTrue(appender.statusList.get(i) instanceof WarnStatus);
            assertTrue(appender.appended.isEmpty());
        }

        // sixth call must NOT add another warning (ALLOWED_REPEATS == 5)
        appender.doAppend("msg6");
        assertEquals(5, appender.statusList.size());
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testGuardPreventsRecursiveAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("guardTest");
        appender.start();

        appender.doAppend("RECURSE");
        // The outer call should have appended the original event,
        // the inner recursive call must be ignored because of the guard.
        assertEquals(1, appender.appended.size());
        assertEquals("RECURSE", appender.appended.get(0));
        // Ensure that the recursive branch was entered (so the guard was really exercised)
        assertTrue(appender.recursiveCallDetected);
    }

    @Test
    public void testFilterDenyPreventsAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("filterDeny");
        appender.addFilter(new SimpleFilter(FilterReply.DENY));
        appender.start();

        appender.doAppend("shouldBeFiltered");
        assertTrue(appender.appended.isEmpty());
    }

    @Test
    public void testFilterNeutralAllowsAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("filterNeutral");
        appender.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        appender.start();

        appender.doAppend("neutralMsg");
        assertEquals(1, appender.appended.size());
        assertEquals("neutralMsg", appender.appended.get(0));
    }

    @Test
    public void testFilterAcceptAllowsAppend() {
        TestAppender appender = new TestAppender();
        appender.setName("filterAccept");
        appender.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        appender.start();

        appender.doAppend("acceptMsg");
        assertEquals(1, appender.appended.size());
        assertEquals("acceptMsg", appender.appended.get(0));
    }

    @Test
    public void testExceptionHandlingLimitsErrorReports() {
        // Appender whose append method always throws
        TestAppender appender = new TestAppender() {
            @Override
            protected void append(String eventObject) {
                throw new RuntimeException("forced failure");
            }
        };
        appender.setName("exceptionAppender");
        appender.start();

        // The allowed number of error reports is 5 (ALLOWED_REPEATS)
        for (int i = 0; i < 7; i++) {
            appender.doAppend("msg" + i);
        }
        // Only the first five attempts should have produced an error entry
        assertEquals(5, appender.errorMessages.size());
        for (String msg : appender.errorMessages) {
            assertTrue(msg.contains("Appender [exceptionAppender] failed to append."));
        }
    }

    @Test
    public void testNameGetterSetterAndToString() {
        TestAppender appender = new TestAppender();
        appender.setName("theName");
        assertEquals("theName", appender.getName());

        String toString = appender.toString();
        assertTrue(toString.contains(TestAppender.class.getName()));
        assertTrue(toString.contains("theName"));
    }

    @Test
    public void testStartStopIsStarted() {
        TestAppender appender = new TestAppender();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testFilterChainManagement() {
        TestAppender appender = new TestAppender();
        SimpleFilter filter1 = new SimpleFilter(FilterReply.NEUTRAL);
        SimpleFilter filter2 = new SimpleFilter(FilterReply.DENY);

        appender.addFilter(filter1);
        appender.addFilter(filter2);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();

        assertEquals(2, list.size());
        assertSame(filter1, list.get(0));
        assertSame(filter2, list.get(1));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }
}
