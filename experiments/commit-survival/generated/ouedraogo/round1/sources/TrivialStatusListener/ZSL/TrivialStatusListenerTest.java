package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link TrivialStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>initial state of a newly created listener</li>
 *   <li>state transitions via {@code start()} and {@code stop()}</li>
 *   <li>behaviour of {@code addStatusEvent(Status)} before and after the listener is started</li>
 *   <li>idempotency of multiple {@code start()} / {@code stop()} calls</li>
 *   <li>preservation of insertion order in the internal {@code list}</li>
 * </ul>
 *
 * A minimal concrete {@link Status} implementation is provided as an inner class
 * because the library supplies only the {@code Status} interface.
 */
public class TrivialStatusListenerTest {

    /**
     * Simple concrete {@link Status} implementation used only for testing.
     */
    private static class SimpleStatus implements Status {
        // Constants required by the Status interface (normally defined in the real implementation)
        public static final int INFO = 0;
        public static final int WARN = 1;
        public static final int ERROR = 2;

        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, Object origin, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.origin = origin;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            // For the purpose of the test the effective level equals the raw level.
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
            return !children.isEmpty();
        }

        @Override
        public void add(Status child) {
            children.add(child);
        }

        @Override
        public boolean remove(Status child) {
            return children.remove(child);
        }

        @Override
        public Iterator<Status> iterator() {
            return children.iterator();
        }

        // The interface declares default methods for getDate() and isResetResistant(),
        // we rely on those defaults – no need to implement them here.
    }

    @Test
    public void testInitialState() {
        TrivialStatusListener listener = new TrivialStatusListener();
        // Listener should not be started immediately after construction.
        assertFalse("Listener should not be started initially", listener.isStarted());
        // The internal list must be empty.
        assertTrue("Status list should be empty initially", listener.list.isEmpty());
    }

    @Test
    public void testStartEnablesAdd() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        SimpleStatus status = new SimpleStatus(SimpleStatus.INFO, this, "testStartEnablesAdd", null, System.currentTimeMillis());
        listener.addStatusEvent(status);

        assertEquals("Exactly one status should have been recorded", 1, listener.list.size());
        assertSame("Recorded status should be the same instance that was added", status, listener.list.get(0));
    }

    @Test
    public void testStopPreventsAdd() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        listener.stop();

        assertFalse("Listener should not be started after stop()", listener.isStarted());

        SimpleStatus status = new SimpleStatus(SimpleStatus.WARN, this, "testStopPreventsAdd", null, System.currentTimeMillis());
        listener.addStatusEvent(status);

        assertTrue("No status should be recorded when listener is stopped", listener.list.isEmpty());
    }

    @Test
    public void testMultipleAddsPreserveOrder() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus status1 = new SimpleStatus(SimpleStatus.INFO, this, "first", null, 1000L);
        SimpleStatus status2 = new SimpleStatus(SimpleStatus.WARN, this, "second", null, 2000L);
        SimpleStatus status3 = new SimpleStatus(SimpleStatus.ERROR, this, "third", null, 3000L);

        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);
        listener.addStatusEvent(status3);

        assertEquals("Three statuses should have been recorded", 3, listener.list.size());
        assertSame(status1, listener.list.get(0));
        assertSame(status2, listener.list.get(1));
        assertSame(status3, listener.list.get(2));
    }

    @Test
    public void testIdempotentStartStop() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // Call start() multiple times – should remain started.
        listener.start();
        listener.start();
        assertTrue(listener.isStarted());

        // Call stop() multiple times – should remain stopped.
        listener.stop();
        listener.stop();
        assertFalse(listener.isStarted());

        // Verify that after a second start we can still add statuses.
        listener.start();
        SimpleStatus status = new SimpleStatus(SimpleStatus.INFO, this, "after restart", null, System.currentTimeMillis());
        listener.addStatusEvent(status);
        assertEquals(1, listener.list.size());
        assertSame(status, listener.list.get(0));
    }

    @Test
    public void testAddStatusEventIgnoredWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();

        SimpleStatus status = new SimpleStatus(SimpleStatus.ERROR, this, "ignored", null, System.currentTimeMillis());
        // Listener has never been started; addStatusEvent should be a no‑op.
        listener.addStatusEvent(status);

        assertTrue("Status should not be added when listener is not started", listener.list.isEmpty());
    }

    @Test
    public void testLifecycleInterfaceImplementation() {
        // Verify that TrivialStatusListener can be used through the LifeCycle interface.
        LifeCycle lc = new TrivialStatusListener();

        assertFalse(lc.isStarted());
        lc.start();
        assertTrue(lc.isStarted());
        lc.stop();
        assertFalse(lc.isStarted());
    }

    @Test
    public void testStatusListenerInterfaceImplementation() {
        // Verify that TrivialStatusListener can be used through the StatusListener interface.
        StatusListener sl = new TrivialStatusListener();
        // The default method isResetResistant() is inherited; we just ensure the call does not throw.
        assertFalse("Default isResetResistant should be false", sl.isResetResistant());
    }
}
