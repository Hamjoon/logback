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
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * JUnit‑4 test suite for {@link BasicStatusManager}.
 *
 * The tests purposefully use only the public API and the
 * protected members that are visible because the test class lives in the
 * same package as {@code BasicStatusManager}.  Simple concrete implementations
 * of {@link Status} and {@link StatusListener} are provided as inner classes.
 */
public class BasicStatusManagerTest {

    /** Minimal {@link Status} implementation used by the tests. */
    private static class SimpleStatus implements Status {
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;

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
            return new ArrayList<Status>().iterator();
        }
    }

    /** Simple {@link StatusListener} that records every event it receives. */
    private static class RecordingStatusListener implements StatusListener {
        final List<Status> received = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            received.add(status);
        }
    }

    /** Helper to create a status with a given level and a deterministic message. */
    private SimpleStatus makeStatus(int level, int index) {
        String msg = "status-" + index + "-lvl-" + level;
        return new SimpleStatus(level, msg);
    }

    @Test
    public void testAddStatusUpdatesCountLevelAndNotifiesListeners() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        // register listener
        assertTrue(manager.add(listener));

        // initially empty
        assertEquals(0, manager.getCount());
        assertEquals(Status.INFO, manager.getLevel());

        // add a WARN status
        SimpleStatus warnStatus = makeStatus(SimpleStatus.WARN, 1);
        manager.add(warnStatus);

        // count incremented
        assertEquals(1, manager.getCount());

        // level should now be WARN (greater than INFO)
        assertEquals(SimpleStatus.WARN, manager.getLevel());

        // listener must have received exactly one event – the status we just added
        assertEquals(1, listener.received.size());
        assertSame(warnStatus, listener.received.get(0));
    }

    @Test
    public void testHeaderAndTailBufferBehavior() {
        BasicStatusManager manager = new BasicStatusManager();

        // Fill up the header (MAX_HEADER_COUNT) with INFO statuses
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            manager.add(makeStatus(SimpleStatus.INFO, i));
        }

        // Verify header is full and tail is still empty
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, manager.statusList.size());
        assertEquals(0, manager.tailBuffer.length());

        // Add one more status – this must go into the tail buffer
        SimpleStatus extra = makeStatus(SimpleStatus.ERROR, 999);
        manager.add(extra);

        // Header size unchanged
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, manager.statusList.size());

        // Tail buffer now contains the extra status
        assertEquals(1, manager.tailBuffer.length());
        assertSame(extra, manager.tailBuffer.get(0));

        // The combined view returned by getCopyOfStatusList should contain all
        List<Status> all = manager.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, all.size());
        // the last element must be the extra status
        assertSame(extra, all.get(all.size() - 1));
    }

    @Test
    public void testGetCopyOfStatusListIsIndependent() {
        BasicStatusManager manager = new BasicStatusManager();
        manager.add(makeStatus(SimpleStatus.INFO, 1));
        manager.add(makeStatus(SimpleStatus.WARN, 2));

        List<Status> copy = manager.getCopyOfStatusList();
        assertEquals(2, copy.size());

        // Mutate the copy – it must not affect the manager's internal state
        copy.clear();
        assertEquals(0, copy.size());
        assertEquals(2, manager.getCopyOfStatusList().size());
    }

    @Test
    public void testClearResetsStateButLeavesListenersIntact() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();
        manager.add(listener);

        // Add a few statuses
        manager.add(makeStatus(SimpleStatus.INFO, 1));
        manager.add(makeStatus(SimpleStatus.ERROR, 2));

        // Verify state before clear
        assertEquals(2, manager.getCount());
        assertEquals(SimpleStatus.ERROR, manager.getLevel());
        assertEquals(2, manager.getCopyOfStatusList().size());
        assertEquals(1, manager.getCopyOfStatusListenerList().size());

        // Perform clear
        manager.clear();

        // Counters reset
        assertEquals(0, manager.getCount());
        assertEquals(Status.INFO, manager.getLevel());

        // No statuses left
        assertTrue(manager.getCopyOfStatusList().isEmpty());

        // Listeners are **not** cleared by clear()
        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(listener, listeners.get(0));
    }

    @Test
    public void testAddOnConsoleStatusListenerPreventsDuplicates() {
        BasicStatusManager manager = new BasicStatusManager();

        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();

        // First addition should succeed
        assertTrue(manager.add(consoleListener1));

        // Second addition of the same class should be rejected
        assertFalse(manager.add(consoleListener2));

        // The manager should contain exactly one listener
        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertTrue(listeners.get(0) instanceof OnConsoleStatusListener);
    }

    @Test
    public void testAddAndRemoveCustomListener() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        // Add custom listener – should succeed
        assertTrue(manager.add(listener));
        assertEquals(1, manager.getCopyOfStatusListenerList().size());

        // Remove it
        manager.remove(listener);
        assertTrue(manager.getCopyOfStatusListenerList().isEmpty());
    }

    @Test
    public void testGetCopyOfStatusListenerListIsIndependent() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();
        manager.add(listener);

        List<StatusListener> copy = manager.getCopyOfStatusListenerList();
        assertEquals(1, copy.size());

        // Mutate the copy – it must not affect the manager's internal list
        copy.clear();
        assertTrue(copy.isEmpty());
        assertEquals(1, manager.getCopyOfStatusListenerList().size());
    }

    @Test
    public void testLevelNeverDecreasesWhenAddingLowerLevelStatus() {
        BasicStatusManager manager = new BasicStatusManager();

        // Add an ERROR status first – level becomes ERROR
        manager.add(makeStatus(SimpleStatus.ERROR, 1));
        assertEquals(SimpleStatus.ERROR, manager.getLevel());

        // Add an INFO status – level must stay ERROR
        manager.add(makeStatus(SimpleStatus.INFO, 2));
        assertEquals(SimpleStatus.ERROR, manager.getLevel());
    }
}
