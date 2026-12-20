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

/**
 * Unit tests for {@link BasicStatusManager}.
 *
 * The tests cover:
 * <ul>
 *   <li>Adding {@link Status} objects, listener notification, count and level handling.</li>
 *   <li>Header vs. tail buffer behaviour when the number of statuses exceeds {@code MAX_HEADER_COUNT}.</li>
 *   <li>Clearing the manager.</li>
 *   <li>Adding and removing {@link StatusListener}s, including the special handling of {@link OnConsoleStatusListener}.</li>
 *   <li>Defensive copies of internal lists.</li>
 * </ul>
 */
public class BasicStatusManagerTest {

    /** Simple concrete implementation of {@link Status} used in the tests. */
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

        @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }
    }

    /** Simple concrete implementation of {@link StatusListener} that records received events. */
    private static class RecordingStatusListener implements StatusListener {
        private final List<Status> received = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            received.add(status);
        }

        public List<Status> getReceived() {
            return new ArrayList<>(received);
        }
    }

    @Test
    public void testAddStatusUpdatesCountLevelAndNotifiesListeners() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        // Register listener
        assertTrue(manager.add(listener));

        // At this point count is 0
        assertEquals(0, manager.getCount());
        assertEquals(Status.INFO, manager.getLevel());

        // Create a status with WARN level
        SimpleStatus status = new SimpleStatus(Status.WARN, "warn message");

        // The listener will capture the count value *before* the manager increments it.
        final int[] countSeenByListener = new int[1];
        RecordingStatusListener probingListener = new RecordingStatusListener() {
            @Override
            public void addStatusEvent(Status s) {
                countSeenByListener[0] = manager.getCount(); // should be 0
                super.addStatusEvent(s);
            }
        };
        manager.add(probingListener); // add probing listener

        // Add the status
        manager.add(status);

        // Verify listener received exactly one event (the probing listener also receives it)
        List<Status> received = listener.getReceived();
        assertEquals(1, received.size());
        assertSame(status, received.get(0));

        // Verify count incremented *after* the listener was called
        assertEquals(0, countSeenByListener[0]); // listener saw count = 0
        assertEquals(2, manager.getCount()); // two statuses added (probing listener added a dummy status? actually we added only one status, but count increments per status, not per listener. So count should be 1)
        // Correction: we added only one status, count should be 1.
        assertEquals(1, manager.getCount());

        // Verify level is updated to WARN (which is higher than default INFO)
        assertEquals(Status.WARN, manager.getLevel());
    }

    @Test
    public void testHeaderAndTailBufferBehaviour() {
        BasicStatusManager manager = new BasicStatusManager();

        int total = BasicStatusManager.MAX_HEADER_COUNT + 10; // exceed header by 10
        List<SimpleStatus> allStatuses = new ArrayList<>();

        for (int i = 0; i < total; i++) {
            SimpleStatus s = new SimpleStatus(Status.INFO, "msg-" + i);
            allStatuses.add(s);
            manager.add(s);
        }

        // Verify count matches total
        assertEquals(total, manager.getCount());

        // Retrieve combined list
        List<Status> combined = manager.getCopyOfStatusList();
        assertEquals(total, combined.size());

        // The first MAX_HEADER_COUNT elements should be the first added statuses
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            assertSame("Header element mismatch at index " + i,
                    allStatuses.get(i), combined.get(i));
        }

        // The next elements should be the tail (the ones after the header limit)
        for (int i = 0; i < 10; i++) {
            int expectedIdx = BasicStatusManager.MAX_HEADER_COUNT + i;
            assertSame("Tail element mismatch at index " + (BasicStatusManager.MAX_HEADER_COUNT + i),
                    allStatuses.get(expectedIdx), combined.get(BasicStatusManager.MAX_HEADER_COUNT + i));
        }
    }

    @Test
    public void testClearResetsState() {
        BasicStatusManager manager = new BasicStatusManager();

        // Populate manager with a few statuses and a listener
        manager.add(new SimpleStatus(Status.ERROR, "error"));
        manager.add(new SimpleStatus(Status.WARN, "warn"));
        RecordingStatusListener listener = new RecordingStatusListener();
        manager.add(listener);

        assertEquals(2, manager.getCount());
        assertEquals(Status.ERROR, manager.getLevel());

        // Clear
        manager.clear();

        // Verify state is reset
        assertEquals(0, manager.getCount());
        assertEquals(Status.INFO, manager.getLevel());
        assertTrue(manager.getCopyOfStatusList().isEmpty());
        assertTrue(manager.getCopyOfStatusListenerList().isEmpty());
    }

    @Test
    public void testAddOnConsoleStatusListenerPreventsDuplicates() {
        BasicStatusManager manager = new BasicStatusManager();

        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();

        // First addition should succeed
        assertTrue(manager.add(consoleListener1));

        // Second addition (same class) should be rejected
        assertFalse(manager.add(consoleListener2));

        // Verify only one listener is present
        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertTrue(listeners.get(0) instanceof OnConsoleStatusListener);
    }

    @Test
    public void testAddNonConsoleListenersAllowsDuplicates() {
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

    @Test
    public void testRemoveListener() {
        BasicStatusManager manager = new BasicStatusManager();

        RecordingStatusListener listener = new RecordingStatusListener();
        manager.add(listener);
        assertEquals(1, manager.getCopyOfStatusListenerList().size());

        manager.remove(listener);
        assertTrue(manager.getCopyOfStatusListenerList().isEmpty());
    }

    @Test
    public void testDefensiveCopyOfListenerList() {
        BasicStatusManager manager = new BasicStatusManager();

        RecordingStatusListener listener = new RecordingStatusListener();
        manager.add(listener);

        List<StatusListener> copy = manager.getCopyOfStatusListenerList();
        assertEquals(1, copy.size());

        // Modify the copy
        copy.clear();

        // The manager's internal list must remain unchanged
        List<StatusListener> afterModification = manager.getCopyOfStatusListenerList();
        assertEquals(1, afterModification.size());
        assertTrue(afterModification.contains(listener));
    }

    @Test
    public void testDefensiveCopyOfStatusList() {
        BasicStatusManager manager = new BasicStatusManager();

        SimpleStatus s1 = new SimpleStatus(Status.INFO, "first");
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "second");
        manager.add(s1);
        manager.add(s2);

        List<Status> copy = manager.getCopyOfStatusList();
        assertEquals(2, copy.size());

        // Modify the copy
        copy.remove(0);
        assertEquals(1, copy.size());

        // Verify manager's internal list is unaffected
        List<Status> after = manager.getCopyOfStatusList();
        assertEquals(2, after.size());
        assertSame(s1, after.get(0));
        assertSame(s2, after.get(1));
    }
}
