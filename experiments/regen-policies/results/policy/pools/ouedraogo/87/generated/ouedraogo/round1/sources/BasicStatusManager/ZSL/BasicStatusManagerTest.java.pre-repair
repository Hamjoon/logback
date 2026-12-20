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

    /** Simple concrete implementation of {@link Status} used only for testing. */
    private static class SimpleStatus implements Status {
        // constants required by the interface (they are static in the real library,
        // we just expose them here for convenience)
        public static final int INFO = 0;
        public static final int WARN = 1;
        public static final int ERROR = 2;

        private final int level;
        private final String message;
        private final long timestamp;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            // For this test the effective level is the same as the explicit level.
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
            return timestamp;
        }

        @Override
        public boolean hasChildren() {
            return false;
        }

        @Override
        public void add(Status child) {
            throw new UnsupportedOperationException("Not needed for tests");
        }

        @Override
        public boolean remove(Status child) {
            throw new UnsupportedOperationException("Not needed for tests");
        }

        @Override
        public Iterator<Status> iterator() {
            throw new UnsupportedOperationException("Not needed for tests");
        }

        // The default methods defined in the interface (getDate, isResetResistant) are
        // inherited automatically; no need to override them for these tests.
    }

    /** Simple {@link StatusListener} that records every status it receives. */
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
    public void testAddUpdatesCountAndLevel() {
        BasicStatusManager manager = new BasicStatusManager();

        SimpleStatus info = new SimpleStatus(SimpleStatus.INFO, "info message");
        SimpleStatus warn = new SimpleStatus(SimpleStatus.WARN, "warn message");
        SimpleStatus error = new SimpleStatus(SimpleStatus.ERROR, "error message");

        manager.add(info);
        assertEquals(1, manager.getCount());
        assertEquals(SimpleStatus.INFO, manager.getLevel());

        manager.add(warn);
        assertEquals(2, manager.getCount());
        assertEquals(SimpleStatus.WARN, manager.getLevel());

        manager.add(error);
        assertEquals(3, manager.getCount());
        assertEquals(SimpleStatus.ERROR, manager.getLevel());
    }

    @Test
    public void testHeaderAndTailBufferBehaviour() {
        BasicStatusManager manager = new BasicStatusManager();

        // Fill exactly MAX_HEADER_COUNT entries
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            manager.add(new SimpleStatus(SimpleStatus.INFO, "header-" + i));
        }
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, manager.getCopyOfStatusList().size());

        // Add one more entry – this should go to the tail buffer
        SimpleStatus tailStatus = new SimpleStatus(SimpleStatus.ERROR, "tail-status");
        manager.add(tailStatus);

        List<Status> all = manager.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, all.size());

        // The last element should be the one we added after the header became full
        Status last = all.get(all.size() - 1);
        assertSame(tailStatus, last);
    }

    @Test
    public void testClearResetsCountAndEmptiesLists() {
        BasicStatusManager manager = new BasicStatusManager();

        manager.add(new SimpleStatus(SimpleStatus.WARN, "msg1"));
        manager.add(new SimpleStatus(SimpleStatus.ERROR, "msg2"));
        assertEquals(2, manager.getCount());
        assertFalse(manager.getCopyOfStatusList().isEmpty());

        manager.clear();

        assertEquals(0, manager.getCount());
        assertTrue(manager.getCopyOfStatusList().isEmpty());
        // level is *not* reset by clear (implementation detail) – we only verify count/list.
    }

    @Test
    public void testListenersAreNotifiedOnAdd() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        assertTrue(manager.add(listener)); // add returns true for non‑console listeners
        SimpleStatus status = new SimpleStatus(SimpleStatus.WARN, "listener test");
        manager.add(status);

        List<Status> received = listener.getReceived();
        assertEquals(1, received.size());
        assertSame(status, received.get(0));
    }

    @Test
    public void testAddDuplicateOnConsoleStatusListenerIsRejected() {
        BasicStatusManager manager = new BasicStatusManager();

        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();

        // First addition should succeed
        assertTrue(manager.add(consoleListener1));

        // Second addition of the same concrete class should be rejected
        assertFalse(manager.add(consoleListener2));

        // The internal list must contain exactly one listener
        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertTrue(listeners.get(0) instanceof OnConsoleStatusListener);
    }

    @Test
    public void testRemoveListenerStopsNotification() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        manager.add(listener);
        manager.remove(listener);

        manager.add(new SimpleStatus(SimpleStatus.INFO, "after removal"));
        assertTrue(listener.getReceived().isEmpty());
    }

    @Test
    public void testGetCopyOfStatusListenerListReturnsIndependentCopy() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        manager.add(listener);
        List<StatusListener> copy = manager.getCopyOfStatusListenerList();

        // Modify the copy – it must not affect the manager's internal list
        copy.clear();

        // The manager should still have the original listener registered
        List<StatusListener> afterClear = manager.getCopyOfStatusListenerList();
        assertEquals(1, afterClear.size());
        assertSame(listener, afterClear.get(0));
    }

    @Test
    public void testAddNonConsoleListenerAlwaysSucceeds() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener1 = new RecordingStatusListener();
        RecordingStatusListener listener2 = new RecordingStatusListener();

        // Adding two distinct non‑console listeners should both succeed
        assertTrue(manager.add(listener1));
        assertTrue(manager.add(listener2));

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(2, listeners.size());
        assertTrue(listeners.contains(listener1));
        assertTrue(listeners.contains(listener2));
    }
}
