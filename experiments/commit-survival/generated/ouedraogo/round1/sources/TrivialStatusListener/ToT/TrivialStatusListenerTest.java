package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Comprehensive JUnit 4 test suite for {@link TrivialStatusListener}.
 *
 * The suite is built from the perspective of three “experts”, each contributing
 * one test case per public method of the class.  The final set therefore
 * exercises:
 *
 * <ul>
 *   <li>{@link TrivialStatusListener#start()}</li>
 *   <li>{@link TrivialStatusListener#stop()}</li>
 *   <li>{@link TrivialStatusListener#isStarted()}</li>
 *   <li>{@link TrivialStatusListener#addStatusEvent(Status)}</li>
 * </ul>
 *
 * The tests use a minimal concrete implementation of {@link Status}
 * (named {@code SimpleStatus}) because the interface cannot be instantiated
 * directly and the problem statement forbids the use of mocks or external
 * subclasses of library classes.  Only the methods required for the tests are
 * implemented; the remaining methods return benign defaults.
 */
public class TrivialStatusListenerTest {

    /** Simple concrete {@link Status} implementation for testing purposes. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int INFO()  { return 0; }
        @Override public int WARN()  { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return null; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return System.currentTimeMillis(); }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op for test */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return null; }
    }

    /**
     * Expert 1 – verifies that {@code start()} correctly toggles the internal
     * state and that {@code isStarted()} reflects the change.
     */
    @Test
    public void testStartChangesState() {
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Initially not started", listener.isStarted());

        listener.start();
        assertTrue("After start() should be started", listener.isStarted());

        // calling start() again must keep the state true (idempotent)
        listener.start();
        assertTrue("Repeated start() must stay started", listener.isStarted());
    }

    /**
     * Expert 2 – verifies that {@code stop()} resets the state and that
     * {@code isStarted()} returns {@code false} afterwards.
     */
    @Test
    public void testStopResetsState() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // bring the listener to a started state first
        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse("After stop() should not be started", listener.isStarted());

        // calling stop() again must stay false (idempotent)
        listener.stop();
        assertFalse("Repeated stop() must stay not started", listener.isStarted());
    }

    /**
     * Expert 3 – validates the contract of {@code addStatusEvent(Status)} under
     * various conditions:
     *
     * <ul>
     *   <li>When the listener is not started, the status is ignored.</li>
     *   <li>When started, the status is stored in the public {@code list}.</li>
     *   <li>Passing {@code null} does not throw an exception and results in a
     *       {@code null} entry (the implementation adds it directly).</li>
     * </ul>
     */
    @Test
    public void testAddStatusEventBehavior() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // 1. Listener not started – event should be ignored
        Status ignored = new SimpleStatus(Status.INFO(), "ignored");
        listener.addStatusEvent(ignored);
        assertTrue("List must stay empty when not started", listener.list.isEmpty());

        // 2. Start the listener and add a real status
        listener.start();
        Status first = new SimpleStatus(Status.WARN(), "first warning");
        listener.addStatusEvent(first);
        assertEquals("List size after one addition", 1, listener.list.size());
        assertSame("Stored status must be the same instance", first, listener.list.get(0));

        // 3. Add a second status
        Status second = new SimpleStatus(Status.ERROR(), "second error");
        listener.addStatusEvent(second);
        assertEquals("List size after two additions", 2, listener.list.size());
        assertSame("Second element must be the second status", second, listener.list.get(1));

        // 4. Add a null status – should not throw and should be stored as null
        try {
            listener.addStatusEvent(null);
        } catch (Exception e) {
            fail("addStatusEvent(null) must not throw, but threw: " + e);
        }
        assertEquals("List size after adding null", 3, listener.list.size());
        assertNull("Third element must be null", listener.list.get(2));

        // 5. Stop the listener and ensure further events are ignored
        listener.stop();
        Status afterStop = new SimpleStatus(Status.INFO(), "after stop");
        listener.addStatusEvent(afterStop);
        assertEquals("List size must not change after stop", 3, listener.list.size());
    }

    /**
     * Additional sanity check – the listener implements both {@link StatusListener}
     * and {@link LifeCycle}.  This test ensures the object can be used through
     * those interfaces without a {@code ClassCastException}.
     */
    @Test
    public void testInterfaceCompliance() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // treat as LifeCycle
        LifeCycle lc = listener;
        lc.start();
        assertTrue(lc.isStarted());

        // treat as StatusListener
        StatusListener sl = listener;
        Status s = new SimpleStatus(Status.INFO(), "via interface");
        sl.addStatusEvent(s);
        assertEquals(1, listener.list.size());
        assertSame(s, listener.list.get(0));
    }
}
