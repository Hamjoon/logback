package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * JUnit‑4 test suite for {@link BasicStatusManager}.
 * The tests cover normal behaviour, edge cases and the few
 * exception scenarios that the implementation can produce.
 */
public class BasicStatusManagerTest {

    /* --------------------------------------------------------------------- *
     * Helper concrete implementations of the library interfaces            *
     * --------------------------------------------------------------------- */

    /** Very small {@link Status} implementation used only for testing. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int INFO()  { return Status.INFO; }
        @Override public int WARN()  { return Status.WARN; }
        @Override public int ERROR() { return Status.ERROR; }

        @Override public int getLevel()               { return level; }
        @Override public int getEffectiveLevel()      { return level; }
        @Override public Object getOrigin()           { return null; }
        @Override public String getMessage()          { return message; }
        @Override public Throwable getThrowable()    { return null; }
        @Override public Long getDate()               { return null; }
        @Override public long getTimestamp()          { return System.currentTimeMillis(); }
        @Override public boolean hasChildren()       { return false; }
        @Override public void add(Status child)      {}
        @Override public boolean remove(Status child){ return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** Simple listener that records every status it receives. */
    private static class RecordingStatusListener implements StatusListener {
        private final List<Status> received = new ArrayList<>();

        @Override public void addStatusEvent(Status status) {
            received.add(status);
        }

        public List<Status> getReceived() {
            return Collections.unmodifiableList(received);
        }
    }

    /* --------------------------------------------------------------------- *
     * 1. add(Status) – basic functionality                                 *
     * --------------------------------------------------------------------- */
    @Test
    public void testAddStatusIncrementsCountAndStoresStatus() {
        BasicStatusManager m = new BasicStatusManager();
        SimpleStatus s = new SimpleStatus(Status.INFO, "info message");

        m.add(s);

        assertEquals(1, m.getCount());
        assertEquals(Status.INFO, m.getLevel());
        List<Status> copy = m.getCopyOfStatusList();
        assertEquals(1, copy.size());
        assertSame(s, copy.get(0));
    }

    /* --------------------------------------------------------------------- *
     * 2. getCopyOfStatusList – snapshot semantics                           *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetCopyOfStatusListIsSnapshot() {
        BasicStatusManager m = new BasicStatusManager();
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "first");
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "second");
        m.add(s1);
        m.add(s2);

        List<Status> snapshot = m.getCopyOfStatusList();
        assertEquals(2, snapshot.size());
        assertSame(s1, snapshot.get(0));
        assertSame(s2, snapshot.get(1));

        // mutate manager after snapshot
        m.clear();
        assertTrue(snapshot.size() == 2); // snapshot unchanged
    }

    /* --------------------------------------------------------------------- *
     * 3. clear() – resets internal state                                    *
     * --------------------------------------------------------------------- */
    @Test
    public void testClearResetsCountAndLists() {
        BasicStatusManager m = new BasicStatusManager();
        for (int i = 0; i < 10; i++) {
            m.add(new SimpleStatus(Status.INFO, "msg " + i));
        }
        assertTrue(m.getCount() > 0);
        assertFalse(m.getCopyOfStatusList().isEmpty());

        m.clear();

        assertEquals(0, m.getCount());
        assertTrue(m.getCopyOfStatusList().isEmpty());
        assertEquals(Status.INFO, m.getLevel()); // level goes back to default INFO
    }

    /* --------------------------------------------------------------------- *
     * 4. getLevel() – highest level seen                                     *
     * --------------------------------------------------------------------- */
    @Test
    public void testLevelIsHighestAddedLevel() {
        BasicStatusManager m = new BasicStatusManager();
        m.add(new SimpleStatus(Status.INFO, "info"));
        assertEquals(Status.INFO, m.getLevel());

        m.add(new SimpleStatus(Status.WARN, "warn"));
        assertEquals(Status.WARN, m.getLevel());

        m.add(new SimpleStatus(Status.ERROR, "error"));
        assertEquals(Status.ERROR, m.getLevel());

        // Adding a lower level does not change the stored level
        m.add(new SimpleStatus(Status.INFO, "another info"));
        assertEquals(Status.ERROR, m.getLevel());
    }

    /* --------------------------------------------------------------------- *
     * 5. getCount() – matches number of added statuses                        *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetCountReflectsNumberOfAddedStatuses() {
        BasicStatusManager m = new BasicStatusManager();
        int n = 7;
        for (int i = 0; i < n; i++) {
            m.add(new SimpleStatus(Status.INFO, "msg"));
        }
        assertEquals(n, m.getCount());
    }

    /* --------------------------------------------------------------------- *
     * 6. add(StatusListener) – normal listener                              *
     * --------------------------------------------------------------------- */
    @Test
    public void testAddStatusListenerSucceeds() {
        BasicStatusManager m = new BasicStatusManager();
        RecordingStatusListener l = new RecordingStatusListener();

        boolean added = m.add(l);
        assertTrue(added);
        List<StatusListener> listeners = m.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(l, listeners.get(0));
    }

    /* --------------------------------------------------------------------- *
     * 7. remove(StatusListener) – removal works                              *
     * --------------------------------------------------------------------- */
    @Test
    public void testRemoveStatusListener() {
        BasicStatusManager m = new BasicStatusManager();
        RecordingStatusListener l = new RecordingStatusListener();
        m.add(l);
        assertEquals(1, m.getCopyOfStatusListenerList().size());

        m.remove(l);
        assertTrue(m.getCopyOfStatusListenerList().isEmpty());
    }

    /* --------------------------------------------------------------------- *
     * 8. getCopyOfStatusListenerList – snapshot semantics                     *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetCopyOfStatusListenerListIsSnapshot() {
        BasicStatusManager m = new BasicStatusManager();
        RecordingStatusListener l1 = new RecordingStatusListener();
        RecordingStatusListener l2 = new RecordingStatusListener();
        m.add(l1);
        m.add(l2);

        List<StatusListener> snapshot = m.getCopyOfStatusListenerList();
        assertEquals(2, snapshot.size());

        // modify manager after snapshot
        m.remove(l1);
        assertEquals(2, snapshot.size()); // snapshot unchanged
    }

    /* --------------------------------------------------------------------- *
     * Edge case 1 – header overflow (MAX_HEADER_COUNT = 150)                 *
     * --------------------------------------------------------------------- */
    @Test
    public void testHeaderOverflowUsesTailBuffer() {
        BasicStatusManager m = new BasicStatusManager();
        final int total = BasicStatusManager.MAX_HEADER_COUNT + 1; // 151
        for (int i = 0; i < total; i++) {
            m.add(new SimpleStatus(Status.INFO, "msg-" + i));
        }
        assertEquals(total, m.getCount());
        List<Status> all = m.getCopyOfStatusList();
        assertEquals(total, all.size());

        // Verify the first element is the very first inserted status
        assertEquals("msg-0", all.get(0).getMessage());
        // Verify the last element is the one that went into the tail buffer
        assertEquals("msg-150", all.get(150).getMessage());
    }

    /* --------------------------------------------------------------------- *
     * Edge case 2 – duplicate OnConsoleStatusListener                         *
     * --------------------------------------------------------------------- */
    @Test
    public void testDuplicateOnConsoleStatusListenerIsRejected() {
        BasicStatusManager m = new BasicStatusManager();
        OnConsoleStatusListener l1 = new OnConsoleStatusListener() {};
        OnConsoleStatusListener l2 = new OnConsoleStatusListener() {};

        assertTrue(m.add(l1));   // first addition succeeds
        assertFalse(m.add(l2));  // second addition of same class fails

        List<StatusListener> listeners = m.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(l1, listeners.get(0));
    }

    /* --------------------------------------------------------------------- *
     * Edge case 3 – adding null Status throws NPE                             *
     * --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAddNullStatusThrowsNPE() {
        BasicStatusManager m = new BasicStatusManager();
        m.add(null); // should NPE when dereferencing getLevel()
    }

    /* --------------------------------------------------------------------- *
     * Edge case 4 – adding null listener is accepted (returns true)          *
     * --------------------------------------------------------------------- */
    @Test
    public void testAddNullListenerIsAccepted() {
        BasicStatusManager m = new BasicStatusManager();
        boolean result = m.add((StatusListener) null);
        assertTrue(result);
        List<StatusListener> listeners = m.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertNull(listeners.get(0));
    }

    /* --------------------------------------------------------------------- *
     * Edge case 5 – removing a non‑present listener does nothing             *
     * --------------------------------------------------------------------- */
    @Test
    public void testRemoveNonExistingListenerDoesNotFail() {
        BasicStatusManager m = new BasicStatusManager();
        RecordingStatusListener l = new RecordingStatusListener();
        // not added previously
        m.remove(l); // should not throw
        assertTrue(m.getCopyOfStatusListenerList().isEmpty());
    }

    /* --------------------------------------------------------------------- *
     * Edge case 6 – clear after overflow resets everything                     *
     * --------------------------------------------------------------------- */
    @Test
    public void testClearAfterOverflowResetsAllState() {
        BasicStatusManager m = new BasicStatusManager();
        final int total = BasicStatusManager.MAX_HEADER_COUNT + 10;
        for (int i = 0; i < total; i++) {
            m.add(new SimpleStatus(Status.WARN, "msg-" + i));
        }
        assertEquals(total, m.getCount());
        assertEquals(Status.WARN, m.getLevel());

        m.clear();

        assertEquals(0, m.getCount());
        assertTrue(m.getCopyOfStatusList().isEmpty());
        assertEquals(Status.INFO, m.getLevel()); // back to default
    }

}
