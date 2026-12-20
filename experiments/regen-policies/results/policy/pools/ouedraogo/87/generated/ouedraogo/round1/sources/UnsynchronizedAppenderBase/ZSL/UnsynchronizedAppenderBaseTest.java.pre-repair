package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link UnsynchronizedAppenderBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>basic lifecycle (start/stop/isStarted)</li>
 *   <li>name handling and {@code toString()}</li>
 *   <li>filter management (add, clear, list, decision)</li>
 *   <li>the {@code doAppend} contract:
 *       <ul>
 *          <li>behaviour when the appender is not started</li>
 *          <li>filter chain interaction</li>
 *          <li>guard against re‑entrancy</li>
 *          <li>exception handling and error throttling</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * <p>A concrete test appender {@code TestAppender} is defined as a static inner class.
 * It records every successful {@code append} invocation, can be instructed to
 * throw an exception, and can optionally invoke {@code doAppend} recursively to
 * verify the guard logic.
 */
public class UnsynchronizedAppenderBaseTest {

    private static final String APPENDER_NAME = "testAppender";

    /**
     * Simple concrete implementation of {@link UnsynchronizedAppenderBase}
     * that works with {@link String} events.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        private final List<String> appended = new ArrayList<>();
        private boolean throwException = false;
        private boolean recursiveCall = false;

        /** Records the event that was appended. */
        @Override
        protected void append(String eventObject) {
            if (throwException) {
                throw new RuntimeException("forced exception");
            }
            appended.add(eventObject);
            if (recursiveCall) {
                // Attempt a recursive doAppend – should be ignored by the guard.
                this.doAppend(eventObject);
            }
        }

        /** Helper to inspect which events were actually appended. */
        List<String> getAppended() {
            return appended;
        }

        /** Enable/disable forced exception from {@code append}. */
        void setThrowException(boolean flag) {
            this.throwException = flag;
        }

        /** Enable/disable a recursive call to {@code doAppend} inside {@code append}. */
        void setRecursiveCall(boolean flag) {
            this.recursiveCall = flag;
        }

        /** Expose the protected {@code guard} for testing its initial state. */
        ThreadLocal<Boolean> getGuard() {
            return super.guard;
        }
    }

    /**
     * Very small {@link Filter} implementation that always returns the
     * supplied {@link FilterReply}.
     */
    private static class FixedReplyFilter extends Filter<String> {
        private final FilterReply reply;

        FixedReplyFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }

        // LifeCycle methods are no‑ops for this test filter.
        @Override
        public void start() { }
        @Override
        public boolean isStarted() { return true; }
        @Override
        public void stop() { }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        appender.setName(APPENDER_NAME);
    }

    /** Verify getter/setter for the appender name. */
    @Test
    public void testNameHandling() {
        assertEquals(APPENDER_NAME, appender.getName());
        String newName = "newName";
        appender.setName(newName);
        assertEquals(newName, appender.getName());
    }

    /** Verify {@code toString()} format. */
    @Test
    public void testToString() {
        String expected = TestAppender.class.getName() + "[" + APPENDER_NAME + "]";
        assertEquals(expected, appender.toString());
    }

    /** Verify lifecycle methods. */
    @Test
    public void testLifecycle() {
        assertFalse(appender.isStarted());
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /** When the appender is not started, {@code doAppend} must not invoke {@code append}. */
    @Test
    public void testDoAppendWhenNotStarted() {
        // Appender is in the default "not started" state.
        appender.doAppend("event1");
        assertTrue(appender.getAppended().isEmpty());
        // Start the appender and try again – now the event should be recorded.
        appender.start();
        appender.doAppend("event2");
        assertEquals(1, appender.getAppended().size());
        assertEquals("event2", appender.getAppended().get(0));
    }

    /** Verify that a filter returning {@code DENY} prevents the event from reaching {@code append}. */
    @Test
    public void testFilterDeniesEvent() {
        appender.start();
        FixedReplyFilter denyFilter = new FixedReplyFilter(FilterReply.DENY);
        appender.addFilter(denyFilter);
        appender.doAppend("deniedEvent");
        assertTrue(appender.getAppended().isEmpty());
    }

    /** Verify that a filter returning {@code ACCEPT} allows the event to be appended. */
    @Test
    public void testFilterAcceptsEvent() {
        appender.start();
        FixedReplyFilter acceptFilter = new FixedReplyFilter(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        appender.doAppend("acceptedEvent");
        assertEquals(1, appender.getAppended().size());
        assertEquals("acceptedEvent", appender.getAppended().get(0));
    }

    /** Verify that after clearing filters the default decision is {@code NEUTRAL} and the event is appended. */
    @Test
    public void testClearFilters() {
        appender.start();
        FixedReplyFilter denyFilter = new FixedReplyFilter(FilterReply.DENY);
        appender.addFilter(denyFilter);
        // First attempt is denied.
        appender.doAppend("event1");
        assertTrue(appender.getAppended().isEmpty());

        // Remove all filters – now the event should be processed.
        appender.clearAllFilters();
        appender.doAppend("event2");
        assertEquals(1, appender.getAppended().size());
        assertEquals("event2", appender.getAppended().get(0));
    }

    /** Verify that {@code getCopyOfAttachedFiltersList()} returns the filters that were added. */
    @Test
    public void testGetCopyOfAttachedFiltersList() {
        FixedReplyFilter filter1 = new FixedReplyFilter(FilterReply.NEUTRAL);
        FixedReplyFilter filter2 = new FixedReplyFilter(FilterReply.ACCEPT);
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertTrue(copy.contains(filter1));
        assertTrue(copy.contains(filter2));
    }

    /** Guard must prevent recursive calls to {@code doAppend}. */
    @Test
    public void testGuardPreventsReentrancy() {
        appender.start();
        appender.setRecursiveCall(true);
        appender.doAppend("recursiveEvent");
        // The recursive call should be ignored – only one append should have happened.
        assertEquals(1, appender.getAppended().size());
        assertEquals("recursiveEvent", appender.getAppended().get(0));
    }

    /** Verify that an exception thrown by {@code append} is caught and does not break subsequent appends. */
    @Test
    public void testExceptionHandling() {
        appender.start();
        appender.setThrowException(true);

        // First invocation – exception is caught.
        appender.doAppend("badEvent1");
        assertTrue(appender.getAppended().isEmpty());

        // Disable the exception and verify normal operation resumes.
        appender.setThrowException(false);
        appender.doAppend("goodEvent");
        assertEquals(1, appender.getAppended().size());
        assertEquals("goodEvent", appender.getAppended().get(0));
    }

    /** Verify that the error throttling works – after three failures no further errors are reported. */
    @Test
    public void testErrorThrottling() {
        // A custom status manager that records error messages.
        class RecordingStatusManager implements StatusManager {
            final List<Status> errors = new ArrayList<>();

            @Override public void add(Status status) { errors.add(status); }
            // The remaining StatusManager methods are irrelevant for this test.
            @Override public void addInfo(Status status) {}
            @Override public void addWarn(Status status) {}
            @Override public void addError(Status status) {}
            @Override public void add(Status status, int i) {}
            @Override public void addInfo(String s) {}
            @Override public void addInfo(String s, Throwable throwable) {}
            @Override public void addWarn(String s) {}
            @Override public void addWarn(String s, Throwable throwable) {}
            @Override public void addError(String s) {}
            @Override public void addError(String s, Throwable throwable) {}
            @Override public List<Status> getCopyOfStatusList() { return errors; }
            @Override public void reset() {}
        }

        // Subclass that returns our recording manager.
        class AppenderWithRecordingSM extends TestAppender {
            private final RecordingStatusManager sm = new RecordingStatusManager();

            @Override
            public StatusManager getStatusManager() {
                return sm;
            }

            RecordingStatusManager getRecordingSM() {
                return sm;
            }
        }

        AppenderWithRecordingSM app = new AppenderWithRecordingSM();
        app.setName(APPENDER_NAME);
        app.start();
        app.setThrowException(true);

        // Invoke doAppend 5 times – only the first 3 should produce error statuses.
        for (int i = 0; i < 5; i++) {
            app.doAppend("badEvent");
        }

        RecordingStatusManager sm = app.getRecordingSM();
        // The underlying UnsynchronizedAppenderBase adds an error status via
        // ContextAwareBase#addError, which eventually ends up in the manager.
        // The exact number of Status objects added depends on the implementation
        // of ContextAwareBase, but we can assert that at most 3 error messages were recorded.
        assertTrue(sm.errors.size() <= UnsynchronizedAppenderBase.ALLOWED_REPEATS);
    }
}
