package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link UnsynchronizedAppenderBase}.
 * <p>
 * The suite covers:
 * <ul>
 *   <li>All public API methods (signature check & basic behaviour)</li>
 *   <li>Edge cases such as appending when the appender is not started, filter denial,
 *       re‑entrancy guard and exception handling inside {@code append(..)}</li>
 * </ul>
 */
public class UnsynchronizedAppenderBaseTest {

    /**
     * Simple concrete implementation of {@link UnsynchronizedAppenderBase}
     * that records the events it receives.  It also allows us to inject
     * failures and recursive calls to test the guard logic.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        private final List<String> appended = new ArrayList<>();
        /** When true {@code append(..)} throws a RuntimeException. */
        private boolean failOnAppend = false;
        /** When true {@code append(..)} calls {@code doAppend(..)} again. */
        private boolean recursiveAppend = false;

        @Override
        protected void append(String eventObject) {
            if (failOnAppend) {
                throw new RuntimeException("forced failure");
            }
            appended.add(eventObject);
            if (recursiveAppend) {
                // this second call must be ignored by the guard
                doAppend(eventObject);
            }
        }

        List<String> getAppended() {
            return Collections.unmodifiableList(appended);
        }

        void setFailOnAppend(boolean flag) {
            this.failOnAppend = flag;
        }

        void setRecursiveAppend(boolean flag) {
            this.recursiveAppend = flag;
        }
    }

    /**
     * Minimal {@link Context} implementation that supplies a very small
     * {@link StatusManager} used only to verify that status objects are added
     * by the base class (e.g. warning when the appender is not started).
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        List<Status> getStatuses() {
            return Collections.unmodifiableList(statuses);
        }

        // The remaining methods of StatusManager are not needed for the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public void add(StatusManager sm) {}
        @Override public void remove(StatusManager sm) {}
    }

    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void reset() {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void register(Object obj) {}
        @Override public void deregister(Object obj) {}
    }

    /**
     * Simple filter that always returns {@link FilterReply#DENY}.
     */
    private static class DenyFilter extends Filter<String> {
        private boolean started = false;

        @Override
        public FilterReply decide(String event) {
            return FilterReply.DENY;
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    private TestAppender appender;
    private SimpleContext context;

    @Before
    public void setUp() {
        appender = new TestAppender();
        context = new SimpleContext();
        appender.setContext(context);
    }

    /* ==============================================================
       1. Public API – signatures & basic behaviour
       ============================================================== */

    @Test
    public void testGetSetName() {
        assertNull(appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
    }

    @Test
    public void testStartStopIsStarted() {
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testToStringContainsClassNameAndAppenderName() {
        appender.setName("demo");
        String s = appender.toString();
        assertTrue(s.contains(UnsynchronizedAppenderBaseTest.TestAppender.class.getName()));
        assertTrue(s.contains("demo"));
    }

    @Test
    public void testAddClearAndRetrieveFilters() {
        DenyFilter filter = new DenyFilter();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        appender.addFilter(filter);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size());
        assertSame(filter, list.get(0));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /* ==============================================================
       2. doAppend – normal flow
       ============================================================== */

    @Test
    public void testDoAppendAppendsWhenStartedAndNoFilters() {
        appender.setName("normal");
        appender.start();

        appender.doAppend("event1");
        assertEquals(1, appender.getAppended().size());
        assertEquals("event1", appender.getAppended().get(0));
    }

    /* ==============================================================
       3. Edge cases
       ============================================================== */

    @Test
    public void testDoAppendIgnoredWhenAppenderNotStarted() {
        // appender is NOT started
        appender.doAppend("ignored");
        assertTrue(appender.getAppended().isEmpty());

        // a warning status should have been added (optional verification)
        List<Status> statuses = ((SimpleStatusManager) context.getStatusManager()).getStatuses();
        assertFalse(statuses.isEmpty());
        assertTrue(statuses.get(0).getMessage().contains("Attempted to append to non started appender"));
    }

    @Test
    public void testDoAppendHonorsFilterDeny() {
        DenyFilter deny = new DenyFilter();
        deny.start();
        appender.addFilter(deny);
        appender.start();

        appender.doAppend("shouldBeFiltered");
        assertTrue(appender.getAppended().isEmpty());
    }

    @Test
    public void testGuardPreventsReentrantDoAppend() {
        appender.setRecursiveAppend(true);
        appender.start();

        // This call would recursively invoke doAppend() from inside append().
        // The guard must stop the second invocation, therefore only one event
        // should be recorded.
        appender.doAppend("recursive");
        assertEquals(1, appender.getAppended().size());
        assertEquals("recursive", appender.getAppended().get(0));
    }

    @Test
    public void testExceptionDuringAppendIsHandledGracefully() {
        appender.setFailOnAppend(true);
        appender.start();

        // The exception thrown by append() must be caught inside doAppend()
        // and must not propagate to the caller.
        appender.doAppend("badEvent");
        assertTrue(appender.getAppended().isEmpty());

        // Verify that an error status has been recorded.
        List<Status> statuses = ((SimpleStatusManager) context.getStatusManager()).getStatuses();
        assertFalse(statuses.isEmpty());
        assertTrue(statuses.get(0).getMessage().contains("failed to append"));
    }

    @Test
    public void testSubsequentAppendSucceedsAfterPreviousFailure() {
        // first invocation fails
        appender.setFailOnAppend(true);
        appender.start();
        appender.doAppend("first");

        // second invocation succeeds
        appender.setFailOnAppend(false);
        appender.doAppend("second");

        assertEquals(1, appender.getAppended().size());
        assertEquals("second", appender.getAppended().get(0));
    }

    /* ==============================================================
       4. Public method signatures (compile‑time check)
       ============================================================== */
    // The following dummy method ensures that all public methods are reachable
    // with the expected signatures.  If any signature changes, this code
    // will not compile, signalling the need to update the tests.
    @SuppressWarnings("unused")
    private void compileTimeSignatureCheck() {
        UnsynchronizedAppenderBase<String> a = appender;
        String n = a.getName();
        a.setName(n);
        a.start();
        a.stop();
        boolean b = a.isStarted();
        String s = a.toString();
        a.doAppend("event");
        a.addFilter(new DenyFilter());
        a.clearAllFilters();
        List<Filter<String>> f = a.getCopyOfAttachedFiltersList();
        FilterReply r = a.getFilterChainDecision("event");
    }
}
