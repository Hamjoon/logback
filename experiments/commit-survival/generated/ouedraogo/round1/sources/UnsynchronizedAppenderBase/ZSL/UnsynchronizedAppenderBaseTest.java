package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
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
        final List<String> appended = new ArrayList<>();
        final List<Status> warnings = new ArrayList<>();
        final List<String> errors = new ArrayList<>();
        boolean throwExceptionInAppend = false;

        @Override
        protected void append(String eventObject) {
            if (throwExceptionInAppend) {
                throw new RuntimeException("forced failure");
            }
            appended.add(eventObject);
        }

        @Override
        public void addStatus(Status status) {
            // capture only WarnStatus (the only status we generate in this class)
            warnings.add(status);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " - " + ex.getMessage());
        }
    }

    /**
     * Simple filter that always returns the supplied {@link FilterReply}.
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

        // LifeCycle methods – no‑op for the test
        @Override public void start() {}
        @Override public boolean isStarted() { return true; }
        @Override public void stop() {}
    }

    /*** 1. Basic getter / setter and toString ******************************************/
    @Test
    public void testNameAndToString() {
        TestAppender appender = new TestAppender();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
        assertTrue(appender.toString().contains("UnsynchronizedAppenderBaseTest$TestAppender"));
        assertTrue(appender.toString().contains("[myAppender]"));
    }

    /*** 2. Life‑cycle methods **********************************************************/
    @Test
    public void testStartStopIsStarted() {
        TestAppender appender = new TestAppender();
        assertFalse(appender.isStarted());
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /*** 3. doAppend when the appender is NOT started – warnings are added ************/
    @Test
    public void testDoAppendWhenNotStartedAddsWarnings() {
        TestAppender appender = new TestAppender();
        appender.setName("test");
        // invoke four times – only the first three should generate a warning
        for (int i = 0; i < 4; i++) {
            appender.doAppend("event" + i);
        }
        assertEquals(3, appender.warnings.size()); // ALLOWED_REPEATS == 3
        assertTrue(appender.appended.isEmpty());
        // all warnings must be WarnStatus instances and contain the appender name
        for (Status s : appender.warnings) {
            assertTrue(s instanceof WarnStatus);
            assertTrue(s.getMessage().contains("test"));
        }
    }

    /*** 4. doAppend when started and no filters – append is invoked ***************/
    @Test
    public void testDoAppendWhenStartedNoFilters() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.doAppend("msg");
        assertEquals(1, appender.appended.size());
        assertEquals("msg", appender.appended.get(0));
        assertTrue(appender.warnings.isEmpty());
        assertTrue(appender.errors.isEmpty());
    }

    /*** 5. doAppend with a DENY filter – event is dropped **************************/
    @Test
    public void testDoAppendWithDenyFilter() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new SimpleFilter(FilterReply.DENY));
        appender.start();
        appender.doAppend("shouldBeIgnored");
        assertTrue(appender.appended.isEmpty());
    }

    /*** 6. doAppend with an ACCEPT filter – event is processed **********************/
    @Test
    public void testDoAppendWithAcceptFilter() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        appender.start();
        appender.doAppend("processed");
        assertEquals(1, appender.appended.size());
        assertEquals("processed", appender.appended.get(0));
    }

    /*** 7. doAppend with a NEUTRAL filter – event is still processed ***************/
    @Test
    public void testDoAppendWithNeutralFilter() {
        TestAppender appender = new TestAppender();
        appender.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        appender.start();
        appender.doAppend("neutral");
        assertEquals(1, appender.appended.size());
        assertEquals("neutral", appender.appended.get(0));
    }

    /*** 8. Guard prevents re‑entry (recursive doAppend) ******************************/
    @Test
    public void testGuardPreventsReentry() {
        class ReentrantAppender extends TestAppender {
            int appendCalls = 0;

            @Override
            protected void append(String eventObject) {
                appendCalls++;
                // attempt to re‑enter doAppend – should be ignored by the guard
                super.doAppend(eventObject + "-reenter");
            }
        }

        ReentrantAppender appender = new ReentrantAppender();
        appender.start();
        appender.doAppend("first");
        // only the original call should reach append; the recursive call is blocked
        assertEquals(1, appender.appendCalls);
        // only the original event is stored
        assertEquals(1, appender.appended.size());
        assertEquals("first", appender.appended.get(0));
    }

    /*** 9. Exception handling – errors are recorded up to the repeat limit ********/
    @Test
    public void testExceptionHandlingAddsErrors() {
        TestAppender appender = new TestAppender();
        appender.throwExceptionInAppend = true;
        appender.start();
        // invoke four times – only first three should generate an error status
        for (int i = 0; i < 4; i++) {
            appender.doAppend("bad");
        }
        assertEquals(3, appender.errors.size()); // ALLOWED_REPEATS == 3
        // verify that error messages contain the appender name (null name yields "null")
        for (String err : appender.errors) {
            assertTrue(err.contains("Appender"));
        }
        // no event should have been recorded because append always threw
        assertTrue(appender.appended.isEmpty());
    }

    /*** 10. Filter management – add, list, clear ***********************************/
    @Test
    public void testFilterManagement() {
        TestAppender appender = new TestAppender();
        SimpleFilter f1 = new SimpleFilter(FilterReply.NEUTRAL);
        SimpleFilter f2 = new SimpleFilter(FilterReply.DENY);
        appender.addFilter(f1);
        appender.addFilter(f2);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size());
        assertTrue(list.contains(f1));
        assertTrue(list.contains(f2));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }
}
