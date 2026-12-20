package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.Iterator;

/**
 * Unit tests for {@link TrivialStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>initial state (not started, empty list)</li>
 *   <li>start/stop lifecycle handling</li>
 *   <li>addStatusEvent behavior when the listener is started vs. not started</li>
 *   <li>order preservation of added {@link Status} objects</li>
 *   <li>handling of {@code null} status objects (allowed by the implementation)</li>
 * </ul>
 */
public class TrivialStatusListenerTest {

    /**
     * Minimal concrete implementation of {@link Status} used for testing.
     */
    private static class SimpleStatus implements Status {
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;

        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message) {
            this(level, message, null);
        }

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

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
            return throwable;
        }

        @Override
        public Long getDate() {
            return System.currentTimeMillis();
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
            // No-op for this simple implementation
        }

        @Override
        public boolean remove(Status child) {
            return false;
        }

        @Override
        public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }
    }

    @Test
    public void testInitialState() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // Listener should not be started immediately.
        assertFalse("Listener must be stopped initially", listener.isStarted());

        // The internal list must be empty.
        assertTrue("Status list should be empty initially", listener.list.isEmpty());
    }

    @Test
    public void testStartAndStopLifecycle() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // Start the listener
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Stop the listener
        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    @Test
    public void testAddStatusEventWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus status = new SimpleStatus(SimpleStatus.INFO, "test message");
        listener.addStatusEvent(status);

        assertEquals("List size must be 1 after adding a status", 1, listener.list.size());
        assertSame("The stored status must be the same instance that was added", status, listener.list.get(0));
    }

    @Test
    public void testAddStatusEventWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();

        SimpleStatus status = new SimpleStatus(SimpleStatus.WARN, "should be ignored");
        listener.addStatusEvent(status);

        assertTrue("List must remain empty when listener is not started", listener.list.isEmpty());
    }

    @Test
    public void testAddAfterStopDoesNotRecord() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus first = new SimpleStatus(SimpleStatus.INFO, "first");
        listener.addStatusEvent(first);

        listener.stop();
        SimpleStatus second = new SimpleStatus(SimpleStatus.ERROR, "second");
        listener.addStatusEvent(second);

        assertEquals("Only the first status should be recorded", 1, listener.list.size());
        assertSame("The recorded status must be the first one", first, listener.list.get(0));
    }

    @Test
    public void testMultipleAddsPreserveOrder() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus s1 = new SimpleStatus(SimpleStatus.INFO, "one");
        SimpleStatus s2 = new SimpleStatus(SimpleStatus.WARN, "two");
        SimpleStatus s3 = new SimpleStatus(SimpleStatus.ERROR, "three");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        assertEquals("Three statuses should have been recorded", 3, listener.list.size());
        assertThat("Statuses must be recorded in insertion order",
                listener.list, contains(s1, s2, s3));
    }

    @Test
    public void testAddNullStatusWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        listener.addStatusEvent(null);

        assertEquals("List should contain a single null entry", 1, listener.list.size());
        assertNull("The stored element must be null", listener.list.get(0));
    }

    @Test
    public void testImplementsInterfaces() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // Verify that the listener is an instance of both interfaces.
        assertTrue("Listener must implement StatusListener", listener instanceof StatusListener);
        assertTrue("Listener must implement LifeCycle", listener instanceof LifeCycle);
    }
}
