package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit4 test suite for {@link TrivialStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>Lifecycle management (start, stop, isStarted)</li>
 *   <li>Behaviour of {@code addStatusEvent} before start, after start and after stop</li>
 *   <li>Handling of {@code null} status objects</li>
 * </ul>
 *
 * A minimal concrete implementation of {@link Status} is provided as an inner
 * class because the library only supplies the {@code Status} interface.
 */
public class TrivialStatusListenerTest {

    /**
     * Very small concrete {@link Status} implementation sufficient for the
     * tests. It stores a message and a level; child‑related methods are no‑ops.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override
        public int INFO() { return 0; }

        @Override
        public int WARN() { return 1; }

        @Override
        public int ERROR() { return 2; }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            return level;
        }

        @Override
        public Object getOrigin() {
            return this;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public long getTimestamp() {
            return System.currentTimeMillis();
        }

        @Override
        public boolean hasChildren() {
            return false;
        }

        @Override
        public void add(Status child) {
            // No‑op for this simple implementation
        }

        @Override
        public boolean remove(Status child) {
            return false;
        }

        @Override
        public Iterator<Status> iterator() {
            return new Iterator<Status>() {
                private boolean done = false;
                @Override public boolean hasNext() { return !done; }
                @Override public Status next() {
                    if (done) throw new NoSuchElementException();
                    done = true;
                    return SimpleStatus.this;
                }
            };
        }
    }

    /**
     * Verify that a newly created listener is not started and its internal list is empty.
     */
    @Test
    public void testInitialState() {
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Listener should not be started initially", listener.isStarted());
        assertTrue("Internal list should be empty initially", listener.list.isEmpty());
    }

    /**
     * After calling {@code start()}, {@code isStarted()} must return true.
     */
    @Test
    public void testStartChangesState() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());
    }

    /**
     * After calling {@code stop()}, {@code isStarted()} must return false.
     */
    @Test
    public void testStopChangesState() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start(); // first start it
        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /**
     * When the listener is not started, {@code addStatusEvent} must ignore the status.
     */
    @Test
    public void testAddStatusEventIgnoredWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        SimpleStatus status = new SimpleStatus(0, "ignored");
        listener.addStatusEvent(status);
        assertTrue("List must stay empty when listener is not started", listener.list.isEmpty());
    }

    /**
     * When the listener is started, {@code addStatusEvent} must store the status.
     */
    @Test
    public void testAddStatusEventStoredWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        SimpleStatus status1 = new SimpleStatus(1, "first");
        SimpleStatus status2 = new SimpleStatus(2, "second");
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);

        assertEquals("Two statuses should have been added", 2, listener.list.size());
        assertSame("First status must be the one added first", status1, listener.list.get(0));
        assertSame("Second status must be the one added second", status2, listener.list.get(1));
    }

    /**
     * After stopping, further calls to {@code addStatusEvent} must be ignored again.
     */
    @Test
    public void testAddStatusEventIgnoredAfterStop() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        SimpleStatus statusA = new SimpleStatus(0, "A");
        listener.addStatusEvent(statusA);
        listener.stop(); // now stopped
        SimpleStatus statusB = new SimpleStatus(0, "B");
        listener.addStatusEvent(statusB);

        assertEquals("Only the status added before stop should be present", 1, listener.list.size());
        assertSame("The retained status must be the first one", statusA, listener.list.get(0));
    }

    /**
     * Adding a {@code null} status while started should result in a {@code null}
     * entry in the list (the class does not guard against nulls).
     */
    @Test
    public void testAddNullStatusWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        listener.addStatusEvent(null);
        assertEquals("List size should be 1 after adding null", 1, listener.list.size());
        assertNull("The stored element must be null", listener.list.get(0));
    }

    /**
     * Verify that the listener implements both {@link StatusListener} and {@link LifeCycle}
     * interfaces correctly (compile‑time check via casting).
     */
    @Test
    public void testInterfaceImplementation() {
        TrivialStatusListener listener = new TrivialStatusListener();
        // Casts succeed if the class implements the interfaces
        StatusListener sl = (StatusListener) listener;
        LifeCycle lc = (LifeCycle) listener;

        // Use the interface references to invoke methods and verify behaviour
        assertFalse("Initially not started via LifeCycle view", lc.isStarted());
        lc.start();
        assertTrue("Started via LifeCycle view", lc.isStarted());
        sl.addStatusEvent(new SimpleStatus(0, "via interface"));
        assertEquals("Status added via interface view", 1, listener.list.size());
        lc.stop();
        assertFalse("Stopped via LifeCycle view", lc.isStarted());
    }
}
