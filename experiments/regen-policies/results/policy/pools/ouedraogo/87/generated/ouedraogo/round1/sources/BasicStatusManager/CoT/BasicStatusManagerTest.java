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

import static org.junit.Assert.*;

public class BasicStatusManagerTest {

    /* ----------------------------------------------------------------------
     * Helper classes – simple concrete implementations of the library interfaces
     * ---------------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used only for testing. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }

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
        @Override public Iterator<Status> iterator() { return new ArrayList<Status>().iterator(); }
    }

    /** Listener that records every {@link Status} it receives. */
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

    /* ----------------------------------------------------------------------
     * Public methods of BasicStatusManager (as required by the task)
     *
     *   void add(Status newStatus)
     *   List<Status> getCopyOfStatusList()
     *   void clear()
     *   int getLevel()
     *   int getCount()
     *   boolean add(StatusListener listener)
     *   void remove(StatusListener listener)
     *   List<StatusListener> getCopyOfStatusListenerList()
     * ---------------------------------------------------------------------- */

    /** 1. Basic add – count, level, and listener notification. */
    @Test
    public void testAddStatusUpdatesCountLevelAndNotifiesListeners() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingListener listener = new RecordingListener();
        assertTrue(mgr.add(listener));

        SimpleStatus info = new SimpleStatus(Status.INFO, "info");
        SimpleStatus error = new SimpleStatus(Status.ERROR, "error");

        mgr.add(info);
        assertEquals(1, mgr.getCount());
        assertEquals(Status.INFO, mgr.getLevel());
        assertEquals(1, listener.getReceived().size());
        assertSame(info, listener.getReceived().get(0));

        mgr.add(error);
        assertEquals(2, mgr.getCount());
        // level should be the highest (ERROR)
        assertEquals(Status.ERROR, mgr.getLevel());
        assertEquals(2, listener.getReceived().size());
        assertSame(error, listener.getReceived().get(1));
    }

    /** 2. Adding more than MAX_HEADER_COUNT moves excess entries to the tail buffer. */
    @Test
    public void testAddBeyondHeaderCountMovesToTailBuffer() {
        BasicStatusManager mgr = new BasicStatusManager();
        // Fill the header list completely
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            mgr.add(new SimpleStatus(Status.INFO, "header-" + i));
        }
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, mgr.getCopyOfStatusList().size());

        // One more status should go to the tail buffer
        SimpleStatus tailStatus = new SimpleStatus(Status.WARN, "tail");
        mgr.add(tailStatus);

        List<Status> all = mgr.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, all.size());
        // The last element must be the tail status
        assertSame(tailStatus, all.get(all.size() - 1));
    }

    /** 3. clear() resets count and empties the stored status collections. */
    @Test
    public void testClearResetsManagerState() {
        BasicStatusManager mgr = new BasicStatusManager();
        mgr.add(new SimpleStatus(Status.INFO, "msg"));
        assertEquals(1, mgr.getCount());
        assertFalse(mgr.getCopyOfStatusList().isEmpty());

        mgr.clear();

        assertEquals(0, mgr.getCount());
        assertTrue(mgr.getCopyOfStatusList().isEmpty());
        // level is not cleared by implementation – it stays at the highest level seen.
        // Adding a low‑level status after clear should not raise the level.
        mgr.add(new SimpleStatus(Status.INFO, "after clear"));
        assertEquals(Status.INFO, mgr.getLevel());
    }

    /** 4. Adding the same OnConsoleStatusListener twice returns false the second time. */
    @Test
    public void testAddConsoleListenerPreventsDuplicates() {
        BasicStatusManager mgr = new BasicStatusManager();
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener() {
            // The abstract base class is not visible here, but we can create an anonymous subclass.
        };
        assertTrue(mgr.add(consoleListener));
        // Second addition of the *same* class should be rejected
        assertFalse(mgr.add(new OnConsoleStatusListener() {}));
        // Different listener types are allowed
        RecordingListener other = new RecordingListener();
        assertTrue(mgr.add(other));
        assertEquals(2, mgr.getCopyOfStatusListenerList().size());
    }

    /** 5. Non‑console listeners can be added multiple times (no duplicate check). */
    @Test
    public void testAddNonConsoleListenersAllowsDuplicates() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingListener l1 = new RecordingListener();
        RecordingListener l2 = new RecordingListener();

        assertTrue(mgr.add(l1));
        assertTrue(mgr.add(l2));
        // Adding the same instance again is also allowed because the code only checks class for console listeners
        assertTrue(mgr.add(l1));

        List<StatusListener> listeners = mgr.getCopyOfStatusListenerList();
        assertEquals(3, listeners.size());
    }

    /** 6. remove(StatusListener) actually removes the listener. */
    @Test
    public void testRemoveListener() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingListener listener = new RecordingListener();
        mgr.add(listener);
        assertEquals(1, mgr.getCopyOfStatusListenerList().size());

        mgr.remove(listener);
        assertTrue(mgr.getCopyOfStatusListenerList().isEmpty());
    }

    /** 7. The lists returned by the “getCopy…” methods are independent copies. */
    @Test
    public void testReturnedListsAreCopies() {
        BasicStatusManager mgr = new BasicStatusManager();
        SimpleStatus s = new SimpleStatus(Status.INFO, "orig");
        mgr.add(s);

        List<Status> copy = mgr.getCopyOfStatusList();
        assertEquals(1, copy.size());
        copy.clear(); // modify the copy
        // manager's internal list must stay untouched
        assertEquals(1, mgr.getCopyOfStatusList().size());

        RecordingListener listener = new RecordingListener();
        mgr.add(listener);
        List<StatusListener> listenerCopy = mgr.getCopyOfStatusListenerList();
        assertEquals(1, listenerCopy.size());
        listenerCopy.clear();
        assertEquals(1, mgr.getCopyOfStatusListenerList().size());
    }

    /** 8. Adding a null Status should raise a NullPointerException (as per current implementation). */
    @Test(expected = NullPointerException.class)
    public void testAddNullStatusThrowsNPE() {
        BasicStatusManager mgr = new BasicStatusManager();
        mgr.add(null); // Expected NPE when accessing newStatus.getLevel()
    }

    /** 9. Adding a null listener returns true (no duplicate check) and stores the null – 
     *    subsequent removal works without exception. */
    @Test
    public void testAddAndRemoveNullListener() {
        BasicStatusManager mgr = new BasicStatusManager();
        // The implementation does not guard against null, so it will be added.
        assertTrue(mgr.add(null));
        assertEquals(1, mgr.getCopyOfStatusListenerList().size());
        // Removal of the same null reference should succeed
        mgr.remove(null);
        assertTrue(mgr.getCopyOfStatusListenerList().isEmpty());
    }

}
