package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TrivialStatusListenerTest {

    /**
     * Simple concrete implementation of {@link Status} used only for testing.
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
        public int INFO() { return 0; }

        @Override
        public int WARN() { return 1; }

        @Override
        public int ERROR() { return 2; }

        @Override
        public int getLevel() { return level; }

        @Override
        public int getEffectiveLevel() { return level; }

        @Override
        public Object getOrigin() { return origin; }

        @Override
        public String getMessage() { return message; }

        @Override
        public Throwable getThrowable() { return throwable; }

        @Override
        public Long getDate() { return null; }

        @Override
        public long getTimestamp() { return timestamp; }

        @Override
        public boolean hasChildren() { return false; }

        @Override
        public void add(Status child) { /* no‑op for test */ }

        @Override
        public boolean remove(Status child) { return false; }

        @Override
        public Iterator<Status> iterator() { return new ArrayList<Status>().iterator(); }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleStatus)) return false;
            SimpleStatus that = (SimpleStatus) o;
            return level == that.level &&
                    timestamp == that.timestamp &&
                    (message != null ? message.equals(that.message) : that.message == null) &&
                    (origin != null ? origin.equals(that.origin) : that.origin == null) &&
                    (throwable != null ? throwable.equals(that.throwable) : that.throwable == null);
        }

        @Override
        public int hashCode() {
            int result = level;
            result = 31 * result + (message != null ? message.hashCode() : 0);
            result = 31 * result + (origin != null ? origin.hashCode() : 0);
            result = 31 * result + (throwable != null ? throwable.hashCode() : 0);
            result = 31 * result + (int) (timestamp ^ (timestamp >>> 32));
            return result;
        }

        @Override
        public String toString() {
            return "SimpleStatus{" +
                    "level=" + level +
                    ", message='" + message + '\'' +
                    ", origin=" + origin +
                    ", throwable=" + throwable +
                    ", timestamp=" + timestamp +
                    '}';
        }
    }

    @Test
    public void testLifecycleStartStop() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // initially not started
        assertFalse("Listener should not be started initially", listener.isStarted());

        // start and verify
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // stop and verify
        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    @Test
    public void testAddStatusEventWhenNotStartedDoesNothing() {
        TrivialStatusListener listener = new TrivialStatusListener();
        SimpleStatus status = new SimpleStatus(0, "not started");

        // listener is not started
        assertFalse(listener.isStarted());

        listener.addStatusEvent(status);

        // list must stay empty
        assertTrue("List must remain empty when listener is not started", listener.list.isEmpty());
    }

    @Test
    public void testAddStatusEventWhenStartedAddsToList() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue(listener.isStarted());

        SimpleStatus status = new SimpleStatus(0, "first");
        listener.addStatusEvent(status);

        assertEquals("List should contain exactly one element", 1, listener.list.size());
        assertSame("The stored status must be the same instance that was added", status, listener.list.get(0));
    }

    @Test
    public void testAddMultipleStatusEventsPreservesOrder() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus s1 = new SimpleStatus(0, "first");
        SimpleStatus s2 = new SimpleStatus(1, "second");
        SimpleStatus s3 = new SimpleStatus(2, "third");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        List<Status> captured = listener.list;
        assertThat(captured, contains(s1, s2, s3));
    }

    @Test
    public void testAddNullStatusWhenStartedIsRecorded() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        listener.addStatusEvent(null);

        assertEquals("List should contain a single null entry", 1, listener.list.size());
        assertNull("The stored element should be null", listener.list.get(0));
    }

    @Test
    public void testDefaultIsResetResistantReturnsFalse() {
        TrivialStatusListener listener = new TrivialStatusListener();
        // The default method in the interface returns false; we just verify the contract.
        assertFalse("Default isResetResistant should be false", ((StatusListener) listener).isResetResistant());
    }

    @Test
    public void testListenerImplementsBothInterfaces() {
        TrivialStatusListener listener = new TrivialStatusListener();

        assertTrue("Listener should be instance of StatusListener", listener instanceof StatusListener);
        assertTrue("Listener should be instance of LifeCycle", listener instanceof LifeCycle);
    }
}
