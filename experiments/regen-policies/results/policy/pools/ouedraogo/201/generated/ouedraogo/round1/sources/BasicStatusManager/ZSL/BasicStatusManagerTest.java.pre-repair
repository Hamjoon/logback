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

    /**
     * Minimal concrete implementation of {@link Status} used only for testing.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            return level;
        }

        @Override
        public Object getOrigin() {
            return null;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public long getTimestamp() {
            return System.currentTimeMillis();
        }

        @Override
        public boolean hasChildren() {
            return false;
        }

        @Override
        public void add(Status child) {
            // no‑op for test
        }

        @Override
        public boolean remove(Status child) {
            return false;
        }

        @Override
        public Iterator<Status> iterator() {
            return new ArrayList<Status>().iterator();
        }

        // The constants are defined in the interface; we just expose them for readability.
        static final int INFO = Status.INFO;
        static final int WARN = Status.WARN;
        static final int ERROR = Status.ERROR;
    }

    /**
     * Simple {@link StatusListener} that records every {@link Status} it receives.
     */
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

    @Test
    public void testAddStatusUpdatesCountLevelAndNotifiesListeners() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();
        assertTrue(manager.add(listener));

        SimpleStatus infoStatus = new SimpleStatus(Status.INFO, "info");
        manager.add(infoStatus);

        assertEquals(1, manager.getCount());
        assertEquals(Status.INFO, manager.getLevel());
        assertEquals(1, listener.getReceived().size());
        assertSame(infoStatus, listener.getReceived().get(0));

        SimpleStatus warnStatus = new SimpleStatus(Status.WARN, "warn");
        manager.add(warnStatus);

        assertEquals(2, manager.getCount());
        // level should be the highest level seen so far
        assertEquals(Status.WARN, manager.getLevel());
        assertEquals(2, listener.getReceived().size());
        assertSame(warnStatus, listener.getReceived().get(1));
    }

    @Test
    public void testHeaderAndTailBehavior() {
        BasicStatusManager manager = new BasicStatusManager();
        int total = BasicStatusManager.MAX_HEADER_COUNT + 10; // 10 go to the tail buffer

        for (int i = 0; i < total; i++) {
            manager.add(new SimpleStatus(Status.INFO, "msg-" + i));
        }

        assertEquals(total, manager.getCount());

        List<Status> all = manager.getCopyOfStatusList();
        assertEquals(total, all.size());

        // first element should be the very first inserted
        assertEquals("msg-0", all.get(0).getMessage());

        // last element of the header (index MAX_HEADER_COUNT-1) should be msg-149
        assertEquals("msg-149", all.get(BasicStatusManager.MAX_HEADER_COUNT - 1).getMessage());

        // first element of the tail (index MAX_HEADER_COUNT) should be msg-150
        assertEquals("msg-150", all.get(BasicStatusManager.MAX_HEADER_COUNT).getMessage());

        // final element should be msg-159
        assertEquals("msg-159", all.get(total - 1).getMessage());
    }

    @Test
    public void testClearResetsCountAndEmptiesLists() {
        BasicStatusManager manager = new BasicStatusManager();
        manager.add(new SimpleStatus(Status.INFO, "a"));
        manager.add(new SimpleStatus(Status.WARN, "b"));
        assertEquals(2, manager.getCount());

        manager.clear();

        assertEquals(0, manager.getCount());
        assertTrue(manager.getCopyOfStatusList().isEmpty());

        // Level is *not* reset by clear() – it stays at the highest level seen.
        assertEquals(Status.WARN, manager.getLevel());
    }

    @Test
    public void testAddOnConsoleStatusListenerDuplicatePrevention() {
        BasicStatusManager manager = new BasicStatusManager();

        // First console listener – should be accepted
        OnConsoleStatusListener console1 = new OnConsoleStatusListener() {
            // No additional behaviour needed for the test
        };
        assertTrue(manager.add(console1));

        // Second instance of the same concrete class – should be rejected
        OnConsoleStatusListener console2 = new OnConsoleStatusListener() {
        };
        assertFalse(manager.add(console2));

        // Adding a different kind of listener must succeed
        RecordingStatusListener other = new RecordingStatusListener();
        assertTrue(manager.add(other));

        // Verify that the manager actually holds exactly two listeners
        List<StatusListener> copy = manager.getCopyOfStatusListenerList();
        assertEquals(2, copy.size());
        assertTrue(copy.contains(console1));
        assertTrue(copy.contains(other));
    }

    @Test
    public void testRemoveListenerStopsReceivingEvents() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();
        manager.add(listener);

        SimpleStatus first = new SimpleStatus(Status.INFO, "first");
        manager.add(first);
        assertEquals(1, listener.getReceived().size());

        manager.remove(listener);

        SimpleStatus second = new SimpleStatus(Status.WARN, "second");
        manager.add(second);
        // No new events should have been recorded after removal
        assertEquals(1, listener.getReceived().size());
    }

    @Test
    public void testGetCopyOfStatusListenerListIsIndependent() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();
        manager.add(listener);

        List<StatusListener> snapshot = manager.getCopyOfStatusListenerList();
        assertEquals(1, snapshot.size());

        // Remove the original listener from the manager
        manager.remove(listener);
        // Snapshot must remain unchanged
        assertEquals(1, snapshot.size());
        assertSame(listener, snapshot.get(0));
    }
}
