package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class TrivialStatusListenerTest {

    /**
     * A minimal concrete {@link Status} implementation used only for testing
     * {@link TrivialStatusListener}.  All methods return fixed or supplied values;
     * child‑related methods are stubbed because they are not exercised by the
     * listener.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;

        SimpleStatus(int level, String message, long timestamp) {
            this.level = level;
            this.message = message;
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
        public Object getOrigin() { return null; }

        @Override
        public String getMessage() { return message; }

        @Override
        public Throwable getThrowable() { return null; }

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
        public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }
    }

    @Test
    public void testLifecycleStartAndStop() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // initially not started
        assertFalse("Listener should be stopped initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    @Test
    public void testAddStatusEventWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus status = new SimpleStatus(0, "info message", System.currentTimeMillis());
        listener.addStatusEvent(status);

        assertEquals("List should contain exactly one status after addition", 1, listener.list.size());
        assertSame("The stored status should be the one that was added", status, listener.list.get(0));
    }

    @Test
    public void testAddStatusEventWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener(); // not started

        SimpleStatus status = new SimpleStatus(1, "warn message", System.currentTimeMillis());
        listener.addStatusEvent(status);

        assertTrue("List must stay empty when listener is not started", listener.list.isEmpty());
    }

    @Test
    public void testMultipleStatusAddsPreserveOrder() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus s1 = new SimpleStatus(0, "first", 1000L);
        SimpleStatus s2 = new SimpleStatus(1, "second", 2000L);
        SimpleStatus s3 = new SimpleStatus(2, "third", 3000L);

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        assertEquals("Three statuses should be stored", 3, listener.list.size());
        assertSame(s1, listener.list.get(0));
        assertSame(s2, listener.list.get(1));
        assertSame(s3, listener.list.get(2));
    }

    @Test
    public void testAddNullStatusWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        // Adding a null reference should not throw; the underlying list accepts null.
        listener.addStatusEvent(null);

        assertEquals("List should contain a single null element", 1, listener.list.size());
        assertNull("The stored element must be null", listener.list.get(0));
    }

    @Test
    public void testNoFurtherAddsAfterStop() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus first = new SimpleStatus(0, "first", 123L);
        listener.addStatusEvent(first);
        assertEquals(1, listener.list.size());

        listener.stop(); // stop the listener

        SimpleStatus second = new SimpleStatus(1, "second", 456L);
        listener.addStatusEvent(second);

        // List must still contain only the first status
        assertEquals("No new status should be added after stop()", 1, listener.list.size());
        assertSame(first, listener.list.get(0));
    }
}
