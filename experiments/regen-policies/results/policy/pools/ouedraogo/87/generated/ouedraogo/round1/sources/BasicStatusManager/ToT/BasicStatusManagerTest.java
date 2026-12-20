package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BasicStatusManager}.
 *
 * The tests cover:
 * <ul>
 *   <li>adding statuses (header vs tail handling, count, level, event firing order)</li>
 *   <li>retrieving status lists</li>
 *   <li>clearing the manager</li>
 *   <li>adding / removing listeners (including duplicate {@link OnConsoleStatusListener} handling)</li>
 *   <li>listener list copy semantics</li>
 * </ul>
 */
public class BasicStatusManagerTest {

    private BasicStatusManager manager;

    @Before
    public void setUp() {
        manager = new BasicStatusManager();
    }

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementations                                        */
    /* --------------------------------------------------------------------- */

    /** Simple mutable {@link Status} implementation used in the tests. */
    private static class SimpleStatus implements Status {
        // constants (the real library defines them, we just need some values)
        public static final int INFO = 0;
        public static final int WARN = 1;
        public static final int ERROR = 2;

        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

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
            return Collections.emptyIterator();
        }

        // The interface declares the constants, but they are not initialised.
        // We expose them via the static fields above.
        @Override public int INFO() { return INFO; }

        @Override public int WARN() { return WARN; }

        @Override public int ERROR() { return ERROR; }
    }

    /** Simple {@link StatusListener} that records received statuses. */
    private static class RecordingListener implements StatusListener {
        final List<Status> received = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            received.add(status);
        }
    }

    /**
     * Listener that checks the {@link BasicStatusManager#getCount()} value
     * *while* the event is being fired. According to the contract, the count
     * should still reflect the state *before* the new status is added.
     */
    private static class CountCheckingListener implements StatusListener {
        final BasicStatusManager manager;
        int countSeen = -1;

        CountCheckingListener(BasicStatusManager manager) {
            this.manager = manager;
        }

        @Override
        public void addStatusEvent(Status status) {
            countSeen = manager.getCount(); // should be the old count
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests for add(Status)                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void addStatus_IncrementsCountAndUpdatesLevel() {
        SimpleStatus info = new SimpleStatus(SimpleStatus.INFO, "info");
        SimpleStatus error = new SimpleStatus(SimpleStatus.ERROR, "error");

        manager.add(info);
        assertEquals(1, manager.getCount());
        assertEquals(SimpleStatus.INFO, manager.getLevel());

        manager.add(error);
        assertEquals(2, manager.getCount());
        assertEquals(SimpleStatus.ERROR, manager.getLevel()); // highest level wins
    }

    @Test
    public void addStatus_FiresEventBeforeCountIsIncremented() {
        CountCheckingListener listener = new CountCheckingListener(manager);
        manager.add(listener); // register listener

        SimpleStatus status = new SimpleStatus(SimpleStatus.WARN, "warn");
        manager.add(status);

        // The listener should have observed count == 0 (old value)
        assertEquals(0, listener.countSeen);
        // After add() finishes, count must be 1
        assertEquals(1, manager.getCount());
    }

    @Test
    public void addStatus_StoresFirstStatusesInHeaderAndLaterInTail() {
        int total = BasicStatusManager.MAX_HEADER_COUNT + 10; // exceed header size
        for (int i = 0; i < total; i++) {
            manager.add(new SimpleStatus(SimpleStatus.INFO, "msg-" + i));
        }
        assertEquals(total, manager.getCount());

        List<Status> all = manager.getCopyOfStatusList();
        assertEquals(total, all.size());

        // Verify ordering: first MAX_HEADER_COUNT messages are the earliest ones
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            assertEquals("msg-" + i, all.get(i).getMessage());
        }
        // The following messages belong to the tail buffer (the most recent ones)
        for (int i = 0; i < 10; i++) {
            int idx = BasicStatusManager.MAX_HEADER_COUNT + i;
            assertEquals("msg-" + (BasicStatusManager.MAX_HEADER_COUNT + i), all.get(idx).getMessage());
        }
    }

    @Test
    public void getCopyOfStatusList_ReturnsMutableCopy() {
        SimpleStatus s1 = new SimpleStatus(SimpleStatus.INFO, "first");
        manager.add(s1);
        List<Status> copy = manager.getCopyOfStatusList();

        // Mutate the copy
        copy.clear();
        // Original list inside manager must stay intact
        List<Status> original = manager.getCopyOfStatusList();
        assertEquals(1, original.size());
        assertEquals(s1, original.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for clear()                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void clear_ResetsCountAndEmptiesBuffers() {
        manager.add(new SimpleStatus(SimpleStatus.WARN, "a"));
        manager.add(new SimpleStatus(SimpleStatus.ERROR, "b"));
        assertEquals(2, manager.getCount());

        manager.clear();

        assertEquals(0, manager.getCount());
        assertTrue(manager.getCopyOfStatusList().isEmpty());
        // Level should revert to the default (Status.INFO)
        assertEquals(Status.INFO, manager.getLevel());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for listener management                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void addListener_ReturnsTrueForRegularListener() {
        RecordingListener rl = new RecordingListener();
        assertTrue(manager.add(rl));
        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(rl, listeners.get(0));
    }

    @Test
    public void addListener_PreventsDuplicateOnConsoleStatusListener() {
        OnConsoleStatusListener c1 = new OnConsoleStatusListener();
        OnConsoleStatusListener c2 = new OnConsoleStatusListener();

        assertTrue(manager.add(c1));
        assertFalse(manager.add(c2)); // duplicate not allowed

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(c1, listeners.get(0));
    }

    @Test
    public void removeListener_ActuallyRemovesIt() {
        RecordingListener rl = new RecordingListener();
        manager.add(rl);
        assertEquals(1, manager.getCopyOfStatusListenerList().size());

        manager.remove(rl);
        assertTrue(manager.getCopyOfStatusListenerList().isEmpty());
    }

    @Test
    public void getCopyOfStatusListenerList_ReturnsIndependentCopy() {
        RecordingListener rl = new RecordingListener();
        manager.add(rl);

        List<StatusListener> copy = manager.getCopyOfStatusListenerList();
        assertEquals(1, copy.size());

        // Mutate the copy
        copy.clear();
        // Original internal list must stay unchanged
        assertEquals(1, manager.getCopyOfStatusListenerList().size());
    }

    @Test
    public void listenersReceiveStatusEvents() {
        RecordingListener rl = new RecordingListener();
        manager.add(rl);

        SimpleStatus s = new SimpleStatus(SimpleStatus.WARN, "event-test");
        manager.add(s);

        assertEquals(1, rl.received.size());
        assertSame(s, rl.received.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity checks                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void getLevel_InitiallyEqualsInfo() {
        // Status.INFO is a constant from the interface; we just assert equality
        assertEquals(Status.INFO, manager.getLevel());
    }

    @Test
    public void getCount_InitiallyZero() {
        assertEquals(0, manager.getCount());
    }
}
