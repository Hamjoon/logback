package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class BasicStatusManagerTest {

    /** --------------------------------------------------------------------
     *  Helper implementations
     *  ----------------------------------------------------------------- */

    /** Minimal concrete Status implementation used in the tests. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int INFO() { return Status.INFO; }
        @Override public int WARN() { return Status.WARN; }
        @Override public int ERROR() { return Status.ERROR; }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return null; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return System.currentTimeMillis(); }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() {
            return new ArrayList<Status>().iterator();
        }
    }

    /** Listener that records all received Status objects. */
    private static class RecordingListener implements StatusListener {
        private final List<Status> received = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            received.add(status);
        }

        public List<Status> getReceived() {
            return received;
        }
    }

    /** --------------------------------------------------------------------
     *  Public method signatures of BasicStatusManager
     *  ----------------------------------------------------------------- *
     *
     *  void add(Status newStatus)
     *  List<Status> getCopyOfStatusList()
     *  void clear()
     *  int getLevel()
     *  int getCount()
     *  boolean add(StatusListener listener)
     *  void remove(StatusListener listener)
     *  List<StatusListener> getCopyOfStatusListenerList()
     */

    /** --------------------------------------------------------------------
     *  Basic functionality tests
     *  ----------------------------------------------------------------- */

    @Test
    public void testAddStatusUpdatesCountLevelAndList() {
        BasicStatusManager manager = new BasicStatusManager();
        SimpleStatus status = new SimpleStatus(Status.WARN, "warn message");

        manager.add(status);

        assertEquals("Count must be 1 after adding a status", 1, manager.getCount());
        assertEquals("Level must be updated to WARN", Status.WARN, manager.getLevel());

        List<Status> copy = manager.getCopyOfStatusList();
        assertEquals("List size must be 1", 1, copy.size());
        assertSame("The stored status must be the one that was added", status, copy.get(0));
    }

    @Test
    public void testAddBeyondHeaderCountGoesToTailBuffer() {
        BasicStatusManager manager = new BasicStatusManager();

        // Add MAX_HEADER_COUNT statuses – they should fill the header list
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            manager.add(new SimpleStatus(Status.INFO, "header-" + i));
        }

        // Add additional statuses – they should be stored in the tail buffer
        int extra = 10;
        for (int i = 0; i < extra; i++) {
            manager.add(new SimpleStatus(Status.INFO, "tail-" + i));
        }

        assertEquals("Total count must equal header + extra", BasicStatusManager.MAX_HEADER_COUNT + extra, manager.getCount());

        List<Status> copy = manager.getCopyOfStatusList();
        assertEquals("Copy size must be header + extra", BasicStatusManager.MAX_HEADER_COUNT + extra, copy.size());

        // Verify first and last elements are correct
        assertEquals("First element should be the very first added", "header-0", copy.get(0).getMessage());
        assertEquals("Last element should be the last extra status", "tail-9", copy.get(copy.size() - 1).getMessage());
    }

    @Test
    public void testAddStatusFiresListenerEvent() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingListener listener = new RecordingListener();
        manager.add(listener); // add the listener

        SimpleStatus status = new SimpleStatus(Status.ERROR, "error occurred");
        manager.add(status);

        List<Status> received = listener.getReceived();
        assertEquals("Listener must receive exactly one event", 1, received.size());
        assertSame("The event received must be the status that was added", status, received.get(0));
    }

    @Test
    public void testAddOnConsoleStatusListenerDuplicatePrevention() {
        BasicStatusManager manager = new BasicStatusManager();

        OnConsoleStatusListener first = new OnConsoleStatusListener() {
            // No extra behaviour needed for the test
        };
        OnConsoleStatusListener second = new OnConsoleStatusListener() {
            // Same concrete class as the first (anonymous subclass, but class differs)
        };

        // The first addition must succeed
        assertTrue("First OnConsoleStatusListener should be added", manager.add(first));

        // Adding another instance of the same concrete class must be rejected
        assertFalse("Second OnConsoleStatusListener of same class should be rejected", manager.add(first.getClass().cast(first)));

        // Adding a different listener type must succeed
        RecordingListener other = new RecordingListener();
        assertTrue("A non‑OnConsole listener should be added", manager.add(other));
    }

    @Test
    public void testRemoveListenerStopsReceivingEvents() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingListener listener = new RecordingListener();
        manager.add(listener);
        manager.remove(listener);

        manager.add(new SimpleStatus(Status.INFO, "msg"));
        assertTrue("Removed listener must not receive events", listener.getReceived().isEmpty());
    }

    @Test
    public void testClearResetsStatusDataButKeepsListeners() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingListener listener = new RecordingListener();
        manager.add(listener);

        // Populate with a few statuses
        manager.add(new SimpleStatus(Status.INFO, "a"));
        manager.add(new SimpleStatus(Status.WARN, "b"));

        // Verify pre‑clear state
        assertEquals(2, manager.getCount());
        assertEquals(2, manager.getCopyOfStatusList().size());

        // Clear
        manager.clear();

        // After clear, status data must be empty, count zero, level back to INFO
        assertEquals("Count must be zero after clear", 0, manager.getCount());
        assertTrue("Status list must be empty after clear", manager.getCopyOfStatusList().isEmpty());
        assertEquals("Level must revert to INFO after clear", Status.INFO, manager.getLevel());

        // Listeners are *not* cleared – they should still receive events
        manager.add(new SimpleStatus(Status.ERROR, "c"));
        assertEquals("Listener should still receive events after clear", 1, listener.getReceived().size());
    }

    @Test
    public void testGetCopyOfStatusListenerListReturnsIndependentCopy() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingListener listener = new RecordingListener();
        manager.add(listener);

        List<StatusListener> copy = manager.getCopyOfStatusListenerList();
        assertEquals(1, copy.size());
        assertSame(listener, copy.get(0));

        // Modifying the returned list must not affect the manager's internal list
        copy.clear();
        assertEquals("Internal list must remain unchanged after external modification", 1, manager.getCopyOfStatusListenerList().size());
    }

    /** --------------------------------------------------------------------
     *  Edge‑case / exception tests
     *  ----------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAddNullListenerThrowsNPE() {
        BasicStatusManager manager = new BasicStatusManager();
        manager.add((StatusListener) null); // should throw NPE because of instanceof check
    }

    @Test
    public void testAddDuplicateNonConsoleListenerIsAllowed() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingListener first = new RecordingListener();
        RecordingListener second = new RecordingListener();

        assertTrue(manager.add(first));
        assertTrue("Duplicate non‑OnConsole listeners should be allowed", manager.add(second));

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(2, listeners.size());
    }

    @Test
    public void testGetLevelReflectsHighestSeveritySeen() {
        BasicStatusManager manager = new BasicStatusManager();

        // initial level is INFO
        assertEquals(Status.INFO, manager.getLevel());

        manager.add(new SimpleStatus(Status.WARN, "warn"));
        assertEquals(Status.WARN, manager.getLevel());

        manager.add(new SimpleStatus(Status.ERROR, "error"));
        assertEquals(Status.ERROR, manager.getLevel());

        // Adding a lower level must not lower the stored level
        manager.add(new SimpleStatus(Status.INFO, "info"));
        assertEquals(Status.ERROR, manager.getLevel());
    }
}
