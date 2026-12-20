package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Public methods of {@link TrivialStatusListener}:
 * <ul>
 *   <li>void addStatusEvent(Status status)</li>
 *   <li>void start()</li>
 *   <li>void stop()</li>
 *   <li>boolean isStarted()</li>
 * </ul>
 *
 * The tests below cover normal behaviour, edge cases (null status, multiple start/stop calls) and
 * verify that the internal list is correctly populated only when the listener is started.
 */
public class TrivialStatusListenerTest {

    /**
     * Minimal concrete implementation of {@link Status} used only for testing.
     */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final long timestamp;

        SimpleStatus(String message) {
            this(message, null, System.currentTimeMillis());
        }

        SimpleStatus(String message, Throwable throwable, long timestamp) {
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return INFO(); }
        @Override public int getEffectiveLevel() { return INFO(); }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return timestamp; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op for test */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() {
            return new Iterator<Status>() {
                private boolean hasNext = false;
                @Override public boolean hasNext() { return hasNext; }
                @Override public Status next() { throw new NoSuchElementException(); }
            };
        }
    }

    /** Verify that a newly created listener is not started and its list is empty. */
    @Test
    public void testInitialState() {
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Listener should not be started initially", listener.isStarted());
        assertTrue("Internal list should be empty initially", listener.list.isEmpty());
    }

    /** start() should set the started flag to true. */
    @Test
    public void testStartSetsStartedFlag() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());
    }

    /** stop() should set the started flag to false. */
    @Test
    public void testStopResetsStartedFlag() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /** Adding a status event while started should store the status in the internal list. */
    @Test
    public void testAddStatusEventWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        Status s = new SimpleStatus("test message");
        listener.addStatusEvent(s);
        assertEquals("List should contain exactly one status", 1, listener.list.size());
        assertSame("Stored status should be the one added", s, listener.list.get(0));
    }

    /** Adding a status event when not started must be ignored. */
    @Test
    public void testAddStatusEventWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        Status s = new SimpleStatus("ignored");
        listener.addStatusEvent(s);
        assertTrue("List must stay empty when listener is not started", listener.list.isEmpty());
    }

    /** Adding a null status while started should add a null entry (no NPE expected). */
    @Test
    public void testAddNullStatusWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        listener.addStatusEvent(null);
        assertEquals("List should contain one element (null) after adding null", 1, listener.list.size());
        assertNull("The stored element must be null", listener.list.get(0));
    }

    /** Adding a null status when not started must be ignored (no change to the list). */
    @Test
    public void testAddNullStatusWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.addStatusEvent(null);
        assertTrue("List must remain empty when adding null and listener is not started", listener.list.isEmpty());
    }

    /** Repeated calls to start() must keep the listener in the started state without side effects. */
    @Test
    public void testMultipleStarts() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        listener.start(); // second call
        assertTrue("Listener should stay started after multiple start() calls", listener.isStarted());

        // Adding a status should still work
        Status s = new SimpleStatus("after multiple starts");
        listener.addStatusEvent(s);
        assertEquals("List should contain the status after multiple starts", 1, listener.list.size());
        assertSame(s, listener.list.get(0));
    }

    /** Calling stop() without a prior start() should simply leave the listener stopped. */
    @Test
    public void testStopWithoutStart() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.stop(); // no prior start
        assertFalse("Listener should remain not started after stop() without start()", listener.isStarted());
    }

    /** Verify that stop() clears the started flag but does NOT clear the internal list. */
    @Test
    public void testStopDoesNotClearList() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        Status s = new SimpleStatus("persist after stop");
        listener.addStatusEvent(s);
        listener.stop();
        assertFalse("Listener should be stopped", listener.isStarted());
        assertEquals("List should still contain the previously added status", 1, listener.list.size());
        assertSame(s, listener.list.get(0));
    }
}
