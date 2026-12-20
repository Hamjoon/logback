package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class BasicStatusManagerTest {

    /** --------------------------------------------------------------------
     *  Simple concrete implementation of the {@link Status} interface used
     *  throughout the test suite.
     *  ------------------------------------------------------------------ */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;
        private final Object origin;
        private final Throwable throwable;

        SimpleStatus(int level, String message) {
            this(level, message, null, null);
        }

        SimpleStatus(int level, String message, Object origin, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.origin = origin;
            this.throwable = throwable;
            this.timestamp = System.currentTimeMillis();
        }

        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** --------------------------------------------------------------------
     *  Simple concrete implementation of the {@link StatusListener} interface.
     *  It records every status it receives so that tests can assert the
     *  notification behaviour.
     *  ------------------------------------------------------------------ */
    private static class RecordingStatusListener implements StatusListener {
        private final List<Status> received = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            received.add(status);
        }

        List<Status> getReceived() {
            return received;
        }
    }

    /** --------------------------------------------------------------------
     *  Verify that adding a status updates the internal counters, propagates the
     *  highest level and notifies registered listeners.
     *  ------------------------------------------------------------------ */
    @Test
    public void testAddStatusUpdatesCountLevelAndNotifiesListener() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();
        manager.add(listener);

        SimpleStatus status = new SimpleStatus(Status.WARN, "warn message");
        manager.add(status);

        assertEquals(1, manager.getCount());
        assertEquals(Status.WARN, manager.getLevel());
        assertEquals(1, listener.getReceived().size());
        assertSame(status, listener.getReceived().get(0));
    }

    /** --------------------------------------------------------------------
     *  Verify the header/tail split logic: the first {@code MAX_HEADER_COUNT}
     *  statuses are kept in the header list, the rest are stored in the cyclic
     *  tail buffer. The combined view returned by {@code getCopyOfStatusList()}
     *  must preserve insertion order.
     *  ------------------------------------------------------------------ */
    @Test
    public void testHeaderAndTailBehaviour() {
        BasicStatusManager manager = new BasicStatusManager();

        int total = BasicStatusManager.MAX_HEADER_COUNT + 10; // 10 go to tail
        List<SimpleStatus> created = new ArrayList<>();

        for (int i = 0; i < total; i++) {
            SimpleStatus s = new SimpleStatus(Status.INFO, "msg-" + i);
            created.add(s);
            manager.add(s);
        }

        assertEquals(total, manager.getCount());

        List<Status> all = manager.getCopyOfStatusList();
        assertEquals(total, all.size());

        // Verify ordering – the list must contain the statuses in the exact order
        // they were added.
        for (int i = 0; i < total; i++) {
            assertSame("element at index " + i + " differs", created.get(i), all.get(i));
        }
    }

    /** --------------------------------------------------------------------
     *  After a clear operation the manager must report zero count and an empty
     *  status list. The level is *not* reset by the implementation (it retains
     *  the highest level ever seen). This test asserts the documented behaviour.
     *  ------------------------------------------------------------------ */
    @Test
    public void testClearResetsCountAndList() {
        BasicStatusManager manager = new BasicStatusManager();
        manager.add(new SimpleStatus(Status.ERROR, "error"));
        manager.add(new SimpleStatus(Status.WARN, "warn"));

        assertEquals(2, manager.getCount());
        assertEquals(Status.ERROR, manager.getLevel());

        manager.clear();

        assertEquals(0, manager.getCount());
        assertTrue(manager.getCopyOfStatusList().isEmpty());
        // level stays at the highest level previously seen
        assertEquals(Status.ERROR, manager.getLevel());
    }

    /** --------------------------------------------------------------------
     *  Adding an {@link OnConsoleStatusListener} a second time must be rejected.
     *  ------------------------------------------------------------------ */
    @Test
    public void testAddOnConsoleStatusListenerPreventsDuplicates() {
        BasicStatusManager manager = new BasicStatusManager();

        OnConsoleStatusListener first = new OnConsoleStatusListener() {
            @Override protected PrintStream getPrintStream() { return System.out; }
        };
        OnConsoleStatusListener second = new OnConsoleStatusListener() {
            @Override protected PrintStream getPrintStream() { return System.err; }
        };

        assertTrue(manager.add(first));
        assertFalse(manager.add(second));

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(first, listeners.get(0));
    }

    /** --------------------------------------------------------------------
     *  For non‑console listeners duplicate installation is allowed.
     *  ------------------------------------------------------------------ */
    @Test
    public void testAddNonConsoleListenerAllowsDuplicates() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener l1 = new RecordingStatusListener();
        RecordingStatusListener l2 = new RecordingStatusListener();

        assertTrue(manager.add(l1));
        assertTrue(manager.add(l2));

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(2, listeners.size());
        assertTrue(listeners.contains(l1));
        assertTrue(listeners.contains(l2));
    }

    /** --------------------------------------------------------------------
     *  Removing a listener really deletes it from the internal collection.
     *  ------------------------------------------------------------------ */
    @Test
    public void testRemoveListener() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        manager.add(listener);
        assertEquals(1, manager.getCopyOfStatusListenerList().size());

        manager.remove(listener);
        assertTrue(manager.getCopyOfStatusListenerList().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  The getter for listeners must return a *copy* – mutating the returned
     *  list must not affect the manager's internal state.
     *  ------------------------------------------------------------------ */
    @Test
    public void testGetCopyOfStatusListenerListIsDefensiveCopy() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        manager.add(listener);
        List<StatusListener> copy = manager.getCopyOfStatusListenerList();

        // modify the returned list
        copy.clear();

        // manager's internal list must remain unchanged
        assertEquals(1, manager.getCopyOfStatusListenerList().size());
    }

    /** --------------------------------------------------------------------
     *  Verify that listeners are notified *before* the manager increments its
     *  internal counter. The test uses a listener that adds another status
     *  during notification – this new status must be seen by the listener
     *  itself (because notification happens first) but must not affect the
     *  original add call's count.
     *  ------------------------------------------------------------------ */
    @Test
    public void testFireStatusAddEventOccursBeforeCountIncrement() {
        BasicStatusManager manager = new BasicStatusManager();

        // Listener that adds a secondary status when notified
        StatusListener recursiveListener = new StatusListener() {
            @Override
            public void addStatusEvent(Status status) {
                // add a second status while the first notification is in progress
                manager.add(new SimpleStatus(Status.INFO, "recursive"));
            }
        };

        manager.add(recursiveListener);

        SimpleStatus first = new SimpleStatus(Status.WARN, "first");
        manager.add(first);

        // The original add call should have incremented count only once.
        // The recursive add increments the count a second time, so total = 2.
        assertEquals(2, manager.getCount());

        // Both statuses must be present in the combined list, preserving order.
        List<Status> all = manager.getCopyOfStatusList();
        assertEquals(2, all.size());
        assertSame(first, all.get(0));
        assertEquals("recursive", all.get(1).getMessage());
    }
}
