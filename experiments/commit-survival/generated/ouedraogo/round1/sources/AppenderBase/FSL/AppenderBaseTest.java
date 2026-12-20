package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderBaseTest {

    /**
     * Simple concrete appender used for the tests.
     */
    private static class TestAppender extends AppenderBase<String> {
        final List<String> events = new ArrayList<>();
        boolean throwException = false;
        boolean reenter = false; // when true, append will call doAppend again

        @Override
        protected void append(String eventObject) {
            if (throwException) {
                throw new RuntimeException("forced exception");
            }
            events.add(eventObject);
            if (reenter) {
                // attempt re‑entry – guard must stop the second call
                super.doAppend(eventObject);
            }
        }
    }

    /**
     * Minimal filter that returns a predefined {@link FilterReply}.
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

    /**
     * Very small {@link StatusManager} implementation that simply records the
     * statuses it receives.  Only the {@code add(Status)} method is required
     * for the tests.
     */
    private static class RecordingStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The remaining methods of the interface are not needed for the tests.
        // They are provided with dummy implementations to satisfy the compiler.
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statuses); }
        @Override public List<Status> getCopyOfStatusList(int threshold) { return getCopyOfStatusList(); }
        @Override public void clear() {}
        @Override public void reset() {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void addAll(List<Status> list) {}
        @Override public void addAll(List<Status> list, int i) {}
        @Override public void addAll(List<Status> list, int i, boolean b) {}
        @Override public void add(Status status, boolean b) {}
        @Override public void add(Status status, int i, boolean b, boolean b2) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void addAllReverse(List<Status> list) {}
        @Override public void addAllReverse(List<Status> list, int i) {}
        @Override public void addAllReverse(List<Status> list, int i, boolean b) {}
        @Override public List<Status> getCopyOfStatusListReversed() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusListReversed(int threshold) { return Collections.emptyList(); }
        @Override public void setLevel(int level) {}
        @Override public int getLevel() { return 0; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
    }

    /**
     * Minimal {@link Context} implementation that returns the
     * {@link RecordingStatusManager} above.
     */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // Dummy implementations for the rest of the interface – they are not used
        // by the code under test.
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void addInstanceListener(InstanceListener listener) {}
        @Override public void removeInstanceListener(InstanceListener listener) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void register(Object o) {}
        @Override public void deregister(Object o) {}
        @Override public List<InstanceListener> getInstanceListenerList() { return Collections.emptyList(); }
    }

    @Test
    public void testNameAndToString() {
        TestAppender appender = new TestAppender();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
        assertTrue(appender.toString().endsWith("[myAppender]"));
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNotInvokeAppend() throws Exception {
        TestAppender appender = new TestAppender();
        appender.setName("notStarted");
        // appender is NOT started (default)
        appender.doAppend("event1");
        assertTrue(appender.events.isEmpty());

        // Verify that the internal statusRepeatCount has been incremented once
        Field f = AppenderBase.class.getDeclaredField("statusRepeatCount");
        f.setAccessible(true);
        int count = (int) f.get(appender);
        assertEquals(1, count);
    }

    @Test
    public void testDoAppendWhenStartedInvokesAppend() throws Exception {
        TestAppender appender = new TestAppender();
        appender.start(); // set started = true
        appender.doAppend("hello");
        assertEquals(1, appender.events.size());
        assertEquals("hello", appender.events.get(0));
    }

    @Test
    public void testFilterDenyPreventsAppend() throws Exception {
        TestAppender appender = new TestAppender();
        appender.addFilter(new SimpleFilter(FilterReply.DENY));
        appender.start();
        appender.doAppend("blocked");
        assertTrue(appender.events.isEmpty());
    }

    @Test
    public void testFilterAcceptAllowsAppend() throws Exception {
        TestAppender appender = new TestAppender();
        appender.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        appender.start();
        appender.doAppend("allowed");
        assertEquals(1, appender.events.size());
        assertEquals("allowed", appender.events.get(0));
    }

    @Test
    public void testFilterNeutralFallsThroughToAppend() throws Exception {
        TestAppender appender = new TestAppender();
        appender.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        appender.start();
        appender.doAppend("neutral");
        assertEquals(1, appender.events.size());
        assertEquals("neutral", appender.events.get(0));
    }

    @Test
    public void testExceptionDuringAppendIsHandledAndErrorCountIncrements() throws Exception {
        TestAppender appender = new TestAppender();
        appender.throwException = true;
        appender.start();

        // First call – should catch the exception and increment exceptionCount
        appender.doAppend("bad");
        Field f = AppenderBase.class.getDeclaredField("exceptionCount");
        f.setAccessible(true);
        int countAfterFirst = (int) f.get(appender);
        assertEquals(1, countAfterFirst);

        // Second call – count should become 2
        appender.doAppend("badAgain");
        int countAfterSecond = (int) f.get(appender);
        assertEquals(2, countAfterSecond);
    }

    @Test
    public void testGuardPreventsReentry() throws Exception {
        TestAppender appender = new TestAppender();
        appender.reenter = true; // append will call doAppend again
        appender.start();

        appender.doAppend("once");
        // Only one event should be recorded because the second call is blocked by the guard
        assertEquals(1, appender.events.size());
        assertEquals("once", appender.events.get(0));
    }

    @Test
    public void testStatusRepeatCountStopsAfterAllowedRepeats() throws Exception {
        TestAppender appender = new TestAppender();
        // appender is not started, call doAppend 7 times (ALLOWED_REPEATS = 5)
        for (int i = 0; i < 7; i++) {
            appender.doAppend("msg" + i);
        }

        // Using reflection to read the private field
        Field f = AppenderBase.class.getDeclaredField("statusRepeatCount");
        f.setAccessible(true);
        int finalCount = (int) f.get(appender);
        // The counter should have been incremented 7 times, but the code only
        // adds a WarnStatus for the first 5 attempts. The counter itself still
        // reflects the number of attempts.
        assertEquals(7, finalCount);
    }

    @Test
    public void testAppenderUsesContextStatusManagerForWarnStatus() throws Exception {
        TestAppender appender = new TestAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        // not started – each call should add a WarnStatus to the status manager
        for (int i = 0; i < 3; i++) {
            appender.doAppend("x");
        }
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        // The status manager should contain three statuses (all WarnStatus)
        assertEquals(3, sm.statuses.size());
        for (Status s : sm.statuses) {
            assertTrue(s.getClass().getSimpleName().contains("Warn"));
        }
    }
}
