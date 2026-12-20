package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class TrivialStatusListenerTest {

    /**
     * Minimal concrete implementation of {@link Status} used only for testing
     * {@link TrivialStatusListener}. All methods not needed for the tests return
     * simple, deterministic values.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Object origin;
        private final Throwable throwable;
        private final long timestamp;

        SimpleStatus(int level, String message) {
            this(level, message, null, null, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Object origin, Throwable throwable, long timestamp) {
            this.level = level;
            this.message = message;
            this.origin = origin;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            // For this simple implementation the effective level is the same as the level
            return level;
        }

        @Override
        public Object getOrigin() {
            return origin;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return throwable;
        }

        @Override
        public long getTimestamp() {
            return timestamp;
        }

        @Override
        public boolean hasChildren() {
            return false;
        }

        @Override
        public void add(Status child) {
            // No‑op – this simple status does not keep children
        }

        @Override
        public boolean remove(Status child) {
            // No‑op – always returns false because there are no children
            return false;
        }

        @Override
        public Iterator<Status> iterator() {
            // Empty iterator – no children
            return new Iterator<Status>() {
                @Override
                public boolean hasNext() {
                    return false;
                }

                @Override
                public Status next() {
                    throw new NoSuchElementException();
                }
            };
        }

        // The default methods from the interfaces are sufficient (e.g., getDate()).
    }

    @Test
    public void testInitialState() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // Listener should not be started immediately
        assertFalse("Listener must be stopped initially", listener.isStarted());

        // The internal list must be empty
        assertTrue("List must be empty initially", listener.list.isEmpty());
    }

    @Test
    public void testStartStopLifecycle() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // Start the listener and verify state
        listener.start();
        assertTrue("Listener must be started after start()", listener.isStarted());

        // Stop the listener and verify state
        listener.stop();
        assertFalse("Listener must be stopped after stop()", listener.isStarted());
    }

    @Test
    public void testAddStatusEventWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();

        SimpleStatus status = new SimpleStatus(Status.INFO, "not started");
        listener.addStatusEvent(status);

        // Because the listener is not started, the status must NOT be recorded
        assertTrue("List must remain empty when listener is not started", listener.list.isEmpty());
    }

    @Test
    public void testAddStatusEventWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus status = new SimpleStatus(Status.WARN, "first");
        listener.addStatusEvent(status);

        assertEquals("List must contain exactly one element after a single add", 1, listener.list.size());
        assertSame("The stored status must be the same instance that was added", status, listener.list.get(0));
    }

    @Test
    public void testMultipleAddStatusEventsPreserveOrder() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg1");
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "msg2");
        SimpleStatus s3 = new SimpleStatus(Status.ERROR, "msg3");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        assertEquals("List must contain three elements", 3, listener.list.size());
        assertSame("First element must be s1", s1, listener.list.get(0));
        assertSame("Second element must be s2", s2, listener.list.get(1));
        assertSame("Third element must be s3", s3, listener.list.get(2));
    }

    @Test
    public void testAddNullStatusWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        listener.addStatusEvent(null);

        assertEquals("List must contain one element (null) after adding null", 1, listener.list.size());
        assertNull("The stored element must be null", listener.list.get(0));
    }

    @Test
    public void testAddStatusEventAfterStopDoesNotRecord() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus status1 = new SimpleStatus(Status.INFO, "before stop");
        listener.addStatusEvent(status1);
        assertEquals(1, listener.list.size());

        // Stop the listener and try to add another status
        listener.stop();
        SimpleStatus status2 = new SimpleStatus(Status.WARN, "after stop");
        listener.addStatusEvent(status2);

        // List size must remain unchanged
        assertEquals("List size must stay the same after stop()", 1, listener.list.size());
        assertSame("Only the first status should be present", status1, listener.list.get(0));
    }
}
