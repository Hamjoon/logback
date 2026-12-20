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

    /* -------------------------------------------------------------
     * Simple concrete implementations of the library interfaces
     * ------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used in the tests. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return null; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return 0L; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return new ArrayList<Status>().iterator(); }
    }

    /** Listener that records every status it receives. */
    private static class RecordingStatusListener implements StatusListener {
        final List<Status> received = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            received.add(status);
        }
    }

    /* -------------------------------------------------------------
     * 1. Tests for add(Status) – basic functionality
     * ------------------------------------------------------------- */

    @Test
    public void testAddStatusUpdatesCountLevelAndList() {
        BasicStatusManager mgr = new BasicStatusManager();
        SimpleStatus s1 = new SimpleStatus(0, "info");
        SimpleStatus s2 = new SimpleStatus(2, "error");

        mgr.add(s1);
        assertEquals(1, mgr.getCount());
        assertEquals(0, mgr.getLevel()); // level is max level seen so far

        mgr.add(s2);
        assertEquals(2, mgr.getCount());
        assertEquals(2, mgr.getLevel()); // updated to higher level

        List<Status> copy = mgr.getCopyOfStatusList();
        assertEquals(2, copy.size());
        assertTrue(copy.contains(s1));
        assertTrue(copy.contains(s2));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullStatusThrowsNPE() {
        BasicStatusManager mgr = new BasicStatusManager();
        mgr.add(null); // should NPE when trying to call getLevel()
    }

    @Test
    public void testAddStatusFiresListenerEvent() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();
        mgr.add(listener); // register listener

        SimpleStatus s = new SimpleStatus(1, "warn");
        mgr.add(s);

        assertEquals(1, listener.received.size());
        assertSame(s, listener.received.get(0));
    }

    /* -------------------------------------------------------------
     * 2. Tests for header‑vs‑tail handling (MAX_HEADER_COUNT)
     * ------------------------------------------------------------- */

    @Test
    public void testAddStatusBeyondHeaderGoesToTailBuffer() {
        BasicStatusManager mgr = new BasicStatusManager();

        // Fill exactly MAX_HEADER_COUNT entries
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            mgr.add(new SimpleStatus(0, "h" + i));
        }

        // The header list should be full
        List<Status> afterHeader = mgr.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, afterHeader.size());

        // Add one more – it must go to the tail buffer
        SimpleStatus extra = new SimpleStatus(0, "extra");
        mgr.add(extra);

        List<Status> combined = mgr.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, combined.size());
        assertTrue(combined.contains(extra));
    }

    /* -------------------------------------------------------------
     * 3. Tests for listener management
     * ------------------------------------------------------------- */

    @Test
    public void testAddListenerReturnsTrueAndIsStored() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingStatusListener l = new RecordingStatusListener();

        assertTrue(mgr.add(l));

        List<StatusListener> listeners = mgr.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(l, listeners.get(0));
    }

    @Test
    public void testAddOnConsoleStatusListenerDisallowsDuplicates() {
        BasicStatusManager mgr = new BasicStatusManager();

        OnConsoleStatusListener console1 = new OnConsoleStatusListener();
        OnConsoleStatusListener console2 = new OnConsoleStatusListener();

        assertTrue(mgr.add(console1));   // first installation succeeds
        assertFalse(mgr.add(console2)); // second installation of same class fails
    }

    @Test
    public void testRemoveListenerActuallyRemovesIt() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingStatusListener l = new RecordingStatusListener();
        mgr.add(l);
        assertEquals(1, mgr.getCopyOfStatusListenerList().size());

        mgr.remove(l);
        assertTrue(mgr.getCopyOfStatusListenerList().isEmpty());
    }

    @Test
    public void testGetCopyOfStatusListenerListIsDefensiveCopy() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingStatusListener l = new RecordingStatusListener();
        mgr.add(l);

        List<StatusListener> copy = mgr.getCopyOfStatusListenerList();
        assertNotSame(copy, mgr.getCopyOfStatusListenerList());

        // Modifying the returned list must not affect the manager
        copy.clear();
        assertEquals(1, mgr.getCopyOfStatusListenerList().size());
    }

    /* -------------------------------------------------------------
     * 4. Tests for clear()
     * ------------------------------------------------------------- */

    @Test
    public void testClearResetsCountAndListsButKeepsLevel() {
        BasicStatusManager mgr = new BasicStatusManager();

        mgr.add(new SimpleStatus(2, "error"));
        mgr.add(new SimpleStatus(1, "warn"));
        assertEquals(2, mgr.getCount());
        assertEquals(2, mgr.getLevel());

        mgr.clear();

        assertEquals(0, mgr.getCount());
        assertTrue(mgr.getCopyOfStatusList().isEmpty());
        assertTrue(mgr.getCopyOfStatusListenerList().isEmpty());

        // level is *not* reset by clear() – this is the documented behaviour
        assertEquals(2, mgr.getLevel());
    }

    /* -------------------------------------------------------------
     * 5. Defensive copy for status list
     * ------------------------------------------------------------- */

    @Test
    public void testGetCopyOfStatusListIsIndependent() {
        BasicStatusManager mgr = new BasicStatusManager();
        SimpleStatus s = new SimpleStatus(0, "msg");
        mgr.add(s);

        List<Status> copy = mgr.getCopyOfStatusList();
        assertEquals(1, copy.size());

        // Removing from the copy must not affect the manager
        copy.remove(0);
        assertEquals(1, mgr.getCopyOfStatusList().size());
    }
}
