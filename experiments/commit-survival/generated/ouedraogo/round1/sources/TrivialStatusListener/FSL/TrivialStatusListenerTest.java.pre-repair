package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListenerTest {

    /**
     * Minimal concrete implementation of {@link Status} used only for testing
     * the {@link TrivialStatusListener} behaviour. All methods return fixed,
     * harmless values because the listener stores the object without inspecting
     * its content.
     */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override
        public int INFO() { return 0; }

        @Override
        public int WARN() { return 1; }

        @Override
        public int ERROR() { return 2; }

        @Override
        public int getLevel() { return INFO(); }

        @Override
        public int getEffectiveLevel() { return INFO(); }

        @Override
        public Object getOrigin() { return null; }

        @Override
        public String getMessage() { return message; }

        @Override
        public Throwable getThrowable() { return null; }

        @Override
        public Long getDate() { return null; }

        @Override
        public long getTimestamp() { return 0L; }

        @Override
        public boolean hasChildren() { return false; }

        @Override
        public void add(Status child) { /* no‑op */ }

        @Override
        public boolean remove(Status child) { return false; }

        @Override
        public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    @Test
    public void testLifecycleStartStop() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // initially not started
        assertFalse("Listener should be stopped initially", listener.isStarted());

        // start and verify
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // stop and verify
        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    @Test
    public void testAddStatusEventWhenNotStartedDoesNothing() {
        TrivialStatusListener listener = new TrivialStatusListener();
        SimpleStatus status = new SimpleStatus("not started");

        // listener is not started
        assertFalse(listener.isStarted());

        listener.addStatusEvent(status);
        assertTrue("List must stay empty when listener is not started", listener.list.isEmpty());
    }

    @Test
    public void testAddStatusEventWhenStartedCollectsStatuses() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue(listener.isStarted());

        SimpleStatus s1 = new SimpleStatus("first");
        SimpleStatus s2 = new SimpleStatus("second");
        SimpleStatus s3 = new SimpleStatus("third");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        List<Status> stored = listener.list;
        assertEquals("Three statuses should have been stored", 3, stored.size());
        assertSame("First stored status must be s1", s1, stored.get(0));
        assertSame("Second stored status must be s2", s2, stored.get(1));
        assertSame("Third stored status must be s3", s3, stored.get(2));
    }

    @Test
    public void testAddStatusEventAfterStopDoesNotCollect() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        SimpleStatus beforeStop = new SimpleStatus("before stop");
        listener.addStatusEvent(beforeStop);
        assertEquals(1, listener.list.size());

        listener.stop();
        assertFalse(listener.isStarted());

        SimpleStatus afterStop = new SimpleStatus("after stop");
        listener.addStatusEvent(afterStop);
        assertEquals("No new status should be added after stop()", 1, listener.list.size());
    }

    @Test
    public void testAddNullStatusWhenStartedIsAccepted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        listener.addStatusEvent(null);
        assertEquals("List should contain a single null element", 1, listener.list.size());
        assertNull("The stored element must be null", listener.list.get(0));
    }

    @Test
    public void testListIsModifiableExternally() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        SimpleStatus s = new SimpleStatus("modifiable");
        listener.addStatusEvent(s);
        assertEquals(1, listener.list.size());

        // external code clears the list
        listener.list.clear();
        assertTrue("List should be empty after clear()", listener.list.isEmpty());

        // add again to verify list is still functional
        listener.addStatusEvent(s);
        assertEquals(1, listener.list.size());
    }

    @Test
    public void testListenerImplementsInterfacesCorrectly() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // compile‑time type checks (no runtime assertions needed)
        LifeCycle lc = listener;
        StatusListener sl = listener;

        // verify that the same object is used for both interfaces
        assertSame("Object should be the same when viewed as LifeCycle and StatusListener", lc, sl);
    }
}
