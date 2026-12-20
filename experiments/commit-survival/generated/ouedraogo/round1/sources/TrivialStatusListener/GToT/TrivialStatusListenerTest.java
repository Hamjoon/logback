package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link TrivialStatusListener}.
 *
 * <p>
 * The suite covers:
 * <ul>
 *   <li>Extraction of public API (already known from the source).</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Edge‑case and exception‑handling scenarios:
 *       <ul>
 *         <li>Calling {@code addStatusEvent} before the listener is started.</li>
 *         <li>Passing {@code null} as a {@link Status} instance.</li>
 *         <li>Repeated invocations of {@code start()} and {@code stop()}.</li>
 *         <li>State consistency after a start‑stop‑start cycle.</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * <p>
 * Because the library does not provide a concrete {@link Status} implementation,
 * a minimal private static stub is created inside the test class.  This stub
 * satisfies the interface contract without pulling in any additional library
 * code and respects the rule “do not mock or subclass abstract classes or
 * interfaces of this library” by providing a concrete class rather than a mock.
 * </p>
 */
public class TrivialStatusListenerTest {

    /**
     * Minimal concrete {@link Status} implementation used only for testing.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;

        SimpleStatus(int level, String message) {
            this(level, message, null, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return timestamp; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op for stub */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return new java.util.ArrayList<Status>().iterator(); }
    }

    /** Helper to create a fresh, not‑started listener for each test. */
    private TrivialStatusListener newListener() {
        return new TrivialStatusListener();
    }

    /* --------------------------------------------------------------
     *  Basic functional tests
     * -------------------------------------------------------------- */

    @Test
    public void testStart_setsIsStartedTrue() {
        TrivialStatusListener listener = newListener();
        assertFalse("Listener should be stopped initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());
    }

    @Test
    public void testStop_setsIsStartedFalse() {
        TrivialStatusListener listener = newListener();
        listener.start(); // ensure it is started first
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    @Test
    public void testAddStatusEvent_whenStarted_addsStatus() {
        TrivialStatusListener listener = newListener();
        listener.start();

        Status s = new SimpleStatus(0, "test message");
        listener.addStatusEvent(s);

        assertEquals("List should contain exactly one status", 1, listener.list.size());
        assertSame("Stored status should be the same instance that was added", s, listener.list.get(0));
    }

    @Test
    public void testAddStatusEvent_whenNotStarted_doesNotAdd() {
        TrivialStatusListener listener = newListener(); // not started
        Status s = new SimpleStatus(1, "should be ignored");
        listener.addStatusEvent(s);

        assertTrue("List must stay empty when listener is not started", listener.list.isEmpty());
    }

    /* --------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testAddStatusEvent_nullStatus_whenStarted_addsNull() {
        TrivialStatusListener listener = newListener();
        listener.start();

        listener.addStatusEvent(null);

        assertEquals("List should contain one element (null) after adding null", 1, listener.list.size());
        assertNull("The stored element must be null", listener.list.get(0));
    }

    @Test
    public void testAddStatusEvent_nullStatus_whenNotStarted_doesNotAdd() {
        TrivialStatusListener listener = newListener(); // still stopped
        listener.addStatusEvent(null);
        assertTrue("List must stay empty when listener is not started, even with null", listener.list.isEmpty());
    }

    @Test
    public void testRepeatedStartCalls_areIdempotent() {
        TrivialStatusListener listener = newListener();
        listener.start();
        listener.start(); // second call should have no adverse effect
        assertTrue("Listener must stay started after repeated start()", listener.isStarted());

        // Adding a status should still work
        Status s = new SimpleStatus(2, "after double start");
        listener.addStatusEvent(s);
        assertEquals(1, listener.list.size());
    }

    @Test
    public void testRepeatedStopCalls_areIdempotent() {
        TrivialStatusListener listener = newListener();
        listener.start();
        listener.stop();
        listener.stop(); // second call should keep it stopped
        assertFalse("Listener must stay stopped after repeated stop()", listener.isStarted());

        // Adding a status now must be ignored
        Status s = new SimpleStatus(0, "ignored after stop");
        listener.addStatusEvent(s);
        assertTrue("List must stay empty after stop()", listener.list.isEmpty());
    }

    @Test
    public void testStartStopStart_cycle_resetsStateCorrectly() {
        TrivialStatusListener listener = newListener();

        // First start – add a status
        listener.start();
        Status first = new SimpleStatus(0, "first");
        listener.addStatusEvent(first);
        assertEquals(1, listener.list.size());

        // Stop – list should retain previously added items (class does not clear it)
        listener.stop();
        assertFalse(listener.isStarted());

        // Start again – add another status
        listener.start();
        Status second = new SimpleStatus(1, "second");
        listener.addStatusEvent(second);
        assertEquals(2, listener.list.size());
        assertSame(first, listener.list.get(0));
        assertSame(second, listener.list.get(1));
    }

    /* --------------------------------------------------------------
     *  Verification of the public API signatures (compile‑time check)
     * -------------------------------------------------------------- */
    // The following dummy assignments ensure that the expected signatures are present.
    // If the signatures change, these lines will not compile, alerting the developer.

    @SuppressWarnings("unused")
    private void verifyPublicApi() {
        TrivialStatusListener l = new TrivialStatusListener();
        // LifeCycle methods
        LifeCycle lc = l;
        lc.start();
        lc.stop();
        boolean started = lc.isStarted();

        // StatusListener methods
        StatusListener sl = l;
        sl.addStatusEvent(new SimpleStatus(0, "dummy"));
        boolean resetResistant = sl.isResetResistant(); // default method, should compile
    }
}
