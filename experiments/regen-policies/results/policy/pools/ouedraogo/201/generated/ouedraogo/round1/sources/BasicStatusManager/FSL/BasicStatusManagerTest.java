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
import java.util.concurrent.atomic.AtomicReference;

/**
 * Comprehensive unit tests for {@link BasicStatusManager}.
 *
 * The tests cover:
 * <ul>
 *   <li>Adding {@link Status} objects and the split between the header list and the tail buffer.</li>
 *   <li>Correct handling of {@code count} and {@code level}.</li>
 *   <li>Listener registration, duplicate {@link OnConsoleStatusListener} prevention and event firing.</li>
 *   <li>Removal of listeners and the copy‑semantics of the getter methods.</li>
 *   <li>Clear operation resetting internal state.</li>
 * </ul>
 */
public class BasicStatusManagerTest {

    /**
     * Minimal concrete implementation of {@link Status} used for testing.
     */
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
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /**
     * Simple {@link StatusListener} that records the last status it received.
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
    public void testAddStatusWithinHeaderLimit() {
        BasicStatusManager mgr = new BasicStatusManager();
        // add fewer than MAX_HEADER_COUNT statuses
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT - 1; i++) {
            mgr.add(new SimpleStatus(Status.INFO, "msg-" + i));
        }

        assertEquals(BasicStatusManager.MAX_HEADER_COUNT - 1, mgr.getCount());
        List<Status> copy = mgr.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT - 1, copy.size());

        // All entries must be present in the header list (tail buffer is still empty)
        for (int i = 0; i < copy.size(); i++) {
            assertEquals("msg-" + i, copy.get(i).getMessage());
        }

        // Level should stay at INFO
        assertEquals(Status.INFO, mgr.getLevel());
    }

    @Test
    public void testAddStatusBeyondHeaderLimit() {
        BasicStatusManager mgr = new BasicStatusManager();

        // Fill the header list completely
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            mgr.add(new SimpleStatus(Status.INFO, "header-" + i));
        }

        // Add one more status – this should go to the tail buffer
        SimpleStatus overflow = new SimpleStatus(Status.WARN, "overflow");
        mgr.add(overflow);

        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, mgr.getCount());

        List<Status> copy = mgr.getCopyOfStatusList();
        // Header (150) + overflow (1) = 151
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, copy.size());

        // Verify the last element is the overflow status
        assertSame(overflow, copy.get(copy.size() - 1));

        // Verify that level has been promoted to WARN
        assertEquals(Status.WARN, mgr.getLevel());
    }

    @Test
    public void testClearResetsState() {
        BasicStatusManager mgr = new BasicStatusManager();

        // Populate with a few entries and a listener
        mgr.add(new SimpleStatus(Status.ERROR, "error"));
        RecordingStatusListener listener = new RecordingStatusListener();
        mgr.add(listener);

        assertEquals(1, mgr.getCount());
        assertEquals(Status.ERROR, mgr.getLevel());
        assertEquals(1, mgr.getCopyOfStatusListenerList().size());

        mgr.clear();

        assertEquals(0, mgr.getCount());
        assertEquals(Status.INFO, mgr.getLevel()); // level resets to default INFO
        assertTrue(mgr.getCopyOfStatusList().isEmpty());
        assertTrue(mgr.getCopyOfStatusListenerList().isEmpty());
    }

    @Test
    public void testLevelUpdatesToMaximum() {
        BasicStatusManager mgr = new BasicStatusManager();

        mgr.add(new SimpleStatus(Status.INFO, "info"));
        assertEquals(Status.INFO, mgr.getLevel());

        mgr.add(new SimpleStatus(Status.WARN, "warn"));
        assertEquals(Status.WARN, mgr.getLevel());

        mgr.add(new SimpleStatus(Status.ERROR, "error"));
        assertEquals(Status.ERROR, mgr.getLevel());

        // Adding a lower level does not downgrade the manager level
        mgr.add(new SimpleStatus(Status.INFO, "another info"));
        assertEquals(Status.ERROR, mgr.getLevel());
    }

    @Test
    public void testAddListenerAndFireEvent() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        assertTrue(mgr.add(listener));
        assertEquals(1, mgr.getCopyOfStatusListenerList().size());

        SimpleStatus status = new SimpleStatus(Status.WARN, "test-event");
        mgr.add(status);

        // Listener should have received exactly one event, the one we just added
        List<Status> received = listener.getReceived();
        assertEquals(1, received.size());
        assertSame(status, received.get(0));
    }

    @Test
    public void testAddDuplicateOnConsoleStatusListener() {
        BasicStatusManager mgr = new BasicStatusManager();

        OnConsoleStatusListener first = new OnConsoleStatusListener();
        OnConsoleStatusListener second = new OnConsoleStatusListener();

        assertTrue(mgr.add(first));
        // Second instance of the same concrete class must be rejected
        assertFalse(mgr.add(second));

        List<StatusListener> listeners = mgr.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(first, listeners.get(0));
    }

    @Test
    public void testAddAndRemoveListener() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        assertTrue(mgr.add(listener));
        assertEquals(1, mgr.getCopyOfStatusListenerList().size());

        mgr.remove(listener);
        assertTrue(mgr.getCopyOfStatusListenerList().isEmpty());
    }

    @Test
    public void testGetCopyOfStatusListIsIndependent() {
        BasicStatusManager mgr = new BasicStatusManager();
        mgr.add(new SimpleStatus(Status.INFO, "a"));
        mgr.add(new SimpleStatus(Status.INFO, "b"));

        List<Status> copy1 = mgr.getCopyOfStatusList();
        List<Status> copy2 = mgr.getCopyOfStatusList();

        assertNotSame(copy1, copy2);
        assertEquals(2, copy1.size());
        assertEquals(2, copy2.size());

        // Mutating the returned list must not affect the manager
        copy1.clear();
        assertEquals(2, mgr.getCopyOfStatusList().size());
    }

    @Test
    public void testGetCopyOfStatusListenerListIsIndependent() {
        BasicStatusManager mgr = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();
        mgr.add(listener);

        List<StatusListener> copy1 = mgr.getCopyOfStatusListenerList();
        List<StatusListener> copy2 = mgr.getCopyOfStatusListenerList();

        assertNotSame(copy1, copy2);
        assertEquals(1, copy1.size());

        // Removing from the copy must not affect the manager
        copy1.clear();
        assertEquals(1, mgr.getCopyOfStatusListenerList().size());
    }
}
