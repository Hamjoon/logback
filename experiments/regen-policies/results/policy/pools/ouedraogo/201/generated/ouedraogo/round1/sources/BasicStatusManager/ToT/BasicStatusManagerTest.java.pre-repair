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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BasicStatusManagerTest {

    /** Simple concrete implementation of {@link Status} used only for testing. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Object origin;
        private final long timestamp;

        SimpleStatus(int level, String message) {
            this(level, message, null, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Object origin, long timestamp) {
            this.level = level;
            this.message = message;
            this.origin = origin;
            this.timestamp = timestamp;
        }

        @Override public int INFO = Status.INFO;
        @Override public int WARN = Status.WARN;
        @Override public int ERROR = Status.ERROR;

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return null; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* not needed for tests */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return new ArrayList<Status>().iterator(); }

        @Override public String toString() {
            return "SimpleStatus[level=" + level + ",msg=" + message + "]";
        }
    }

    /** Simple concrete implementation of {@link StatusListener} that records received events. */
    private static class RecordingStatusListener implements StatusListener {
        private final List<Status> received = new ArrayList<>();

        @Override public void addStatusEvent(Status status) {
            received.add(status);
        }

        public List<Status> getReceived() {
            return new ArrayList<>(received);
        }
    }

    @Test
    public void testAddStatusUpdatesCountLevelAndList() {
        BasicStatusManager manager = new BasicStatusManager();

        SimpleStatus s1 = new SimpleStatus(Status.WARN, "first warning");
        manager.add(s1);

        assertEquals(1, manager.getCount());
        assertEquals(Status.WARN, manager.getLevel());

        List<Status> copy = manager.getCopyOfStatusList();
        assertEquals(1, copy.size());
        assertSame(s1, copy.get(0));
    }

    @Test
    public void testTailBufferIsUsedAfterMaxHeaderCount() {
        BasicStatusManager manager = new BasicStatusManager();

        // Fill exactly MAX_HEADER_COUNT entries
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            manager.add(new SimpleStatus(Status.INFO, "msg-" + i));
        }
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, manager.getCopyOfStatusList().size());

        // Add a few more to force tail buffer usage
        int extra = 5;
        for (int i = 0; i < extra; i++) {
            manager.add(new SimpleStatus(Status.INFO, "extra-" + i));
        }

        List<Status> all = manager.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + extra, all.size());

        // Verify that the first and the last added statuses are present
        assertEquals("msg-0", all.get(0).getMessage());
        assertEquals("extra-" + (extra - 1), all.get(all.size() - 1).getMessage());
    }

    @Test
    public void testClearResetsCountAndListsButNotLevel() {
        BasicStatusManager manager = new BasicStatusManager();

        manager.add(new SimpleStatus(Status.ERROR, "error"));
        manager.add(new SimpleStatus(Status.WARN, "warn"));
        assertEquals(2, manager.getCount());
        assertEquals(Status.ERROR, manager.getLevel());

        manager.clear();

        assertEquals(0, manager.getCount());
        assertTrue(manager.getCopyOfStatusList().isEmpty());

        // Level should stay at the highest level previously seen
        assertEquals(Status.ERROR, manager.getLevel());

        // After clear we can add again and everything works
        manager.add(new SimpleStatus(Status.INFO, "info after clear"));
        assertEquals(1, manager.getCount());
        assertEquals(Status.INFO, manager.getCopyOfStatusList().get(0).getLevel());
    }

    @Test
    public void testAddStatusListenerReceivesEvents() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        assertTrue(manager.add(listener));

        SimpleStatus s = new SimpleStatus(Status.INFO, "listener test");
        manager.add(s);

        List<Status> received = listener.getReceived();
        assertEquals(1, received.size());
        assertSame(s, received.get(0));

        // Adding another status should trigger another call
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "second");
        manager.add(s2);
        received = listener.getReceived();
        assertEquals(2, received.size());
        assertSame(s2, received.get(1));
    }

    @Test
    public void testDuplicateOnConsoleStatusListenerIsRejected() {
        BasicStatusManager manager = new BasicStatusManager();

        OnConsoleStatusListener first = new OnConsoleStatusListener();
        OnConsoleStatusListener second = new OnConsoleStatusListener();

        assertTrue(manager.add(first));
        // second is of the same concrete class, should be rejected
        assertFalse(manager.add(second));

        // Verify only one listener is present
        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(first, listeners.get(0));
    }

    @Test
    public void testNonOnConsoleListenersCanBeAddedMultipleTimes() {
        BasicStatusManager manager = new BasicStatusManager();

        RecordingStatusListener l1 = new RecordingStatusListener();
        RecordingStatusListener l2 = new RecordingStatusListener(); // same concrete class but not OnConsole

        assertTrue(manager.add(l1));
        assertTrue(manager.add(l2));

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertThat(listeners, containsInAnyOrder(l1, l2));
    }

    @Test
    public void testRemoveListenerStopsReceivingEvents() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        manager.add(listener);
        manager.remove(listener);

        manager.add(new SimpleStatus(Status.INFO, "should not be received"));
        assertTrue(listener.getReceived().isEmpty());
    }

    @Test
    public void testGetCopyOfStatusListenerListReturnsDefensiveCopy() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        manager.add(listener);
        List<StatusListener> copy = manager.getCopyOfStatusListenerList();

        // Mutate the returned list
        copy.clear();

        // Internal list inside manager must remain unchanged
        List<StatusListener> internal = manager.getCopyOfStatusListenerList();
        assertEquals(1, internal.size());
        assertSame(listener, internal.get(0));
    }

    @Test
    public void testFireStatusAddEventIsInvokedBeforeCountIncrement() {
        BasicStatusManager manager = new BasicStatusManager();
        final List<Integer> callOrder = new ArrayList<>();

        // Listener records when it receives the event
        StatusListener orderingListener = new StatusListener() {
            @Override public void addStatusEvent(Status status) {
                // At this point count should still be 0
                callOrder.add(manager.getCount());
            }
        };

        manager.add(orderingListener);
        manager.add(new SimpleStatus(Status.INFO, "ordering test"));

        // The recorded count inside the listener must be 0,
        // proving that fireStatusAddEvent occurs before count increment.
        assertEquals(1, callOrder.size());
        assertEquals(Integer.valueOf(0), callOrder.get(0));
    }
}
