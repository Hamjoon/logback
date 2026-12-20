package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link OnPrintStreamStatusListenerBase}.
 *
 * The tests use lightweight concrete implementations of {@link Context},
 * {@link StatusManager} and {@link Status} that are defined at the bottom of this
 * file.  No external mocking framework is used, respecting the constraint to
 * rely only on the APIs shown in the problem statement.
 */
public class OnPrintStreamStatusListenerBaseTest {

    /** Simple concrete subclass that supplies a {@link PrintStream}. */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream out;

        TestListener(PrintStream out) {
            this.out = out;
        }

        @Override
        protected PrintStream getPrintStream() {
            return out;
        }
    }

    /** Minimal {@link Context} implementation needed for retrospective printing. */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // The remaining Context methods are not used by the class under test.
        // They are provided only to satisfy the interface.
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public void addLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void addStatusListener(StatusListener listener) {}
        @Override public void removeStatusListener(StatusListener listener) {}
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaxCallerDataDepth(int maxCallerDataDepth) {}
        @Override public int getMaxCallerDataDepth() { return 0; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
    }

    /** Minimal {@link StatusManager} implementation. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public List<Status> getCopyOfStatusList() {
            // Return a shallow copy to mimic the real contract.
            return new ArrayList<>(statusList);
        }

        // Helper for tests to add a status.
        void add(Status s) {
            statusList.add(s);
        }

        // The remaining methods are not required for the current tests.
        @Override public void add(Status status) {}
        @Override public void add(Status status, int level) {}
        @Override public void add(Status status, int level, Throwable t) {}
        @Override public List<Status> getCopyOfStatusList(boolean filterByLevel) { return getCopyOfStatusList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int level, String origin) {}
    }

    /** Minimal {@link Status} implementation used by the tests. */
    private static class SimpleStatus implements Status {
        private final long timestamp;
        private final String message;
        private final int level;

        SimpleStatus(long timestamp, String message, int level) {
            this.timestamp = timestamp;
            this.message = message;
            this.level = level;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }
        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    private ByteArrayOutputStream baos;
    private PrintStream ps;
    private TestListener listener;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        ps = new PrintStream(baos);
        listener = new TestListener(ps);
    }

    /* --------------------------------------------------------------------- */
    /*  PUBLIC METHOD LIST (extracted from the source)                     */
    /* --------------------------------------------------------------------- */
    // void addStatusEvent(Status status)
    // void start()
    // String getPrefix()
    // void setPrefix(String prefix)
    // void setRetrospective(long retrospective)
    // long getRetrospective()
    // void stop()
    // boolean isStarted()
    // boolean isResetResistant()
    // void setResetResistant(boolean resetResistant)

    /* --------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY TESTS                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddStatusEvent_NotStarted_ShouldNotPrint() {
        // Listener is not started yet.
        SimpleStatus status = new SimpleStatus(System.currentTimeMillis(), "msg1", Status.INFO);
        listener.addStatusEvent(status);
        assertEquals("No output expected when listener is not started", 0, baos.size());
    }

    @Test
    public void testAddStatusEvent_AfterStart_ShouldPrintMessage() {
        listener.start(); // now isStarted == true
        SimpleStatus status = new SimpleStatus(System.currentTimeMillis(), "hello world", Status.INFO);
        listener.addStatusEvent(status);
        String out = baos.toString();
        assertTrue("Output should contain the status message", out.contains("hello world"));
    }

    @Test
    public void testPrefixHandling() {
        listener.setPrefix("[PREFIX] ");
        listener.start();
        SimpleStatus status = new SimpleStatus(System.currentTimeMillis(), "msg-with-prefix", Status.INFO);
        listener.addStatusEvent(status);
        String out = baos.toString();
        assertTrue("Output should start with the configured prefix", out.startsWith("[PREFIX] "));
    }

    @Test
    public void testGetSetPrefix() {
        assertNull("Default prefix should be null", listener.getPrefix());
        listener.setPrefix("test");
        assertEquals("Prefix getter should return the value set via setter", "test", listener.getPrefix());
    }

    @Test
    public void testGetSetRetrospective() {
        long newThreshold = 1234L;
        listener.setRetrospective(newThreshold);
        assertEquals("Retrospective getter should reflect the value set", newThreshold, listener.getRetrospective());
    }

    @Test
    public void testStartAndStopLifecycle() {
        assertFalse("Initially listener is not started", listener.isStarted());
        listener.start();
        assertTrue("After start() listener should be started", listener.isStarted());
        listener.stop();
        assertFalse("After stop() listener should not be started", listener.isStarted());
    }

    @Test
    public void testResetResistantFlag() {
        assertFalse("Default resetResistant should be false", listener.isResetResistant());
        listener.setResetResistant(true);
        assertTrue("After setting, resetResistant should be true", listener.isResetResistant());
    }

    /* --------------------------------------------------------------------- */
    /*  EDGE CASES AND RETROSPECTIVE PRINTING                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRetrospectivePrint_WithRecentStatus_ShouldPrintOnStart() {
        // Prepare context with a status whose timestamp is within the default threshold (300 ms)
        SimpleContext ctx = new SimpleContext();
        long now = System.currentTimeMillis();
        SimpleStatus recent = new SimpleStatus(now - 100, "recent-status", Status.INFO);
        ((SimpleStatusManager) ctx.getStatusManager()).add(recent);
        listener.setContext(ctx); // ContextAwareBase method

        // Ensure retrospective threshold is the default (300 ms)
        listener.start(); // start triggers retrospectivePrint()
        String out = baos.toString();
        assertTrue("Retrospective recent status should be printed on start", out.contains("recent-status"));
    }

    @Test
    public void testRetrospectivePrint_WithOldStatus_ShouldNotPrint() {
        SimpleContext ctx = new SimpleContext();
        long now = System.currentTimeMillis();
        // Older than default threshold (e.g., 1000 ms ago)
        SimpleStatus old = new SimpleStatus(now - 1000, "old-status", Status.INFO);
        ((SimpleStatusManager) ctx.getStatusManager()).add(old);
        listener.setContext(ctx);
        listener.start();
        String out = baos.toString();
        assertFalse("Old status should NOT be printed during retrospectivePrint", out.contains("old-status"));
    }

    @Test
    public void testRetrospectivePrint_WithZeroThreshold_ShouldSkipPrinting() {
        SimpleContext ctx = new SimpleContext();
        long now = System.currentTimeMillis();
        SimpleStatus recent = new SimpleStatus(now - 10, "should-not-print", Status.INFO);
        ((SimpleStatusManager) ctx.getStatusManager()).add(recent);
        listener.setContext(ctx);
        listener.setRetrospective(0L); // disable retrospective printing
        listener.start();
        String out = baos.toString();
        assertFalse("With zero retrospective threshold, no retrospective messages should be printed", out.contains("should-not-print"));
    }

    @Test
    public void testRetrospectivePrint_WithNullContext_ShouldNotThrow() {
        // No context is set (remains null)
        // The listener should simply ignore retrospective printing without NPE.
        listener.start(); // should not throw
        // No output expected because there is no context and no statuses.
        assertEquals(0, baos.size());
    }

    @Test
    public void testIsElapsedTimeLongerThanThreshold_Logic() throws Exception {
        // Use reflection to invoke the private method for direct verification.
        java.lang.reflect.Method m = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        m.setAccessible(true);

        // elapsed = now - timestamp
        long now = System.currentTimeMillis();

        // Case 1: elapsed < threshold (e.g., 200 < 300) => should return true
        boolean result1 = (boolean) m.invoke(listener, now, now - 200);
        assertTrue("When elapsed time is less than threshold, method should return true", result1);

        // Case 2: elapsed == threshold (300) => false because elapsed < threshold is required
        boolean result2 = (boolean) m.invoke(listener, now, now - 300);
        assertFalse("When elapsed time equals threshold, method should return false", result2);

        // Case 3: elapsed > threshold (400) => false
        boolean result3 = (boolean) m.invoke(listener, now, now - 400);
        assertFalse("When elapsed time is greater than threshold, method should return false", result3);
    }
}
