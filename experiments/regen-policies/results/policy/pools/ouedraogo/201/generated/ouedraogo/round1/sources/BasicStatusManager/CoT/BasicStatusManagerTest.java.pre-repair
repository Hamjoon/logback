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

    /*** Helper concrete implementation of {@link Status} ******************************************/
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int INFO() { return Status.INFO; }
        @Override public int WARN() { return Status.WARN; }
        @Override public int ERROR() { return Status.ERROR; }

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

    /*** Helper concrete implementation of {@link StatusListener} ******************************/
    private static class RecordingStatusListener implements StatusListener {
        private final List<Status> received = new ArrayList<>();

        @Override public void addStatusEvent(Status status) {
            received.add(status);
        }

        public List<Status> getReceived() {
            return received;
        }
    }

    /*** 1. Public method signatures extracted from BasicStatusManager ***********************/
    // public void add(Status newStatus)
    // public List<Status> getCopyOfStatusList()
    // public void clear()
    // public int getLevel()
    // public int getCount()
    // public boolean add(StatusListener listener)
    // public void remove(StatusListener listener)
    // public List<StatusListener> getCopyOfStatusListenerList()

    /*** 2. Basic functional tests ***************************************************************/

    @Test
    public void testAddStatusIncrementsCountAndUpdatesLevel() {
        BasicStatusManager manager = new BasicStatusManager();
        assertEquals(0, manager.getCount());
        assertEquals(Status.INFO, manager.getLevel());

        SimpleStatus infoStatus = new SimpleStatus(Status.INFO, "info");
        manager.add(infoStatus);
        assertEquals(1, manager.getCount());
        assertEquals(Status.INFO, manager.getLevel());

        SimpleStatus warnStatus = new SimpleStatus(Status.WARN, "warn");
        manager.add(warnStatus);
        assertEquals(2, manager.getCount());
        // level should be the highest added level
        assertEquals(Status.WARN, manager.getLevel());

        SimpleStatus errorStatus = new SimpleStatus(Status.ERROR, "error");
        manager.add(errorStatus);
        assertEquals(3, manager.getCount());
        assertEquals(Status.ERROR, manager.getLevel());
    }

    @Test
    public void testGetCopyOfStatusListReturnsAllAddedStatuses() {
        BasicStatusManager manager = new BasicStatusManager();
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "first");
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "second");
        manager.add(s1);
        manager.add(s2);

        List<Status> copy = manager.getCopyOfStatusList();
        assertEquals(2, copy.size());
        assertTrue(copy.contains(s1));
        assertTrue(copy.contains(s2));
    }

    @Test
    public void testClearResetsState() {
        BasicStatusManager manager = new BasicStatusManager();
        manager.add(new SimpleStatus(Status.INFO, "a"));
        manager.add(new SimpleStatus(Status.WARN, "b"));
        assertEquals(2, manager.getCount());

        manager.clear();
        assertEquals(0, manager.getCount());
        assertTrue(manager.getCopyOfStatusList().isEmpty());
        // level should stay at the last set value (no reset in clear)
        // According to implementation, level is not reset, so we just check it is unchanged
        assertEquals(Status.WARN, manager.getLevel());
    }

    @Test
    public void testAddAndRemoveStatusListener() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        // add listener
        assertTrue(manager.add(listener));
        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(listener, listeners.get(0));

        // remove listener
        manager.remove(listener);
        listeners = manager.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty());
    }

    @Test
    public void testAddOnConsoleStatusListenerPreventsDuplicates() {
        BasicStatusManager manager = new BasicStatusManager();
        OnConsoleStatusListener first = new OnConsoleStatusListener();
        OnConsoleStatusListener second = new OnConsoleStatusListener();

        // first addition should succeed
        assertTrue(manager.add(first));
        // second addition of the same concrete class should be rejected
        assertFalse(manager.add(second));

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(first, listeners.get(0));
    }

    @Test
    public void testFireStatusAddEventNotifiesListeners() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();
        manager.add(listener); // register

        SimpleStatus status = new SimpleStatus(Status.WARN, "notify me");
        manager.add(status);

        // listener should have received exactly one event
        assertEquals(1, listener.getReceived().size());
        assertSame(status, listener.getReceived().get(0));
    }

    /*** 3. Edge‑case and exception tests *******************************************************/

    @Test(expected = NullPointerException.class)
    public void testAddNullStatusThrowsNPE() {
        BasicStatusManager manager = new BasicStatusManager();
        manager.add(null); // should trigger NPE when getLevel() is called
    }

    @Test
    public void testTailBufferBehaviourWhenExceedingHeaderLimit() {
        BasicStatusManager manager = new BasicStatusManager();

        // Fill header part completely
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            manager.add(new SimpleStatus(Status.INFO, "header-" + i));
        }
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, manager.getCopyOfStatusList().size());

        // Add one more status – it should go to tail buffer
        SimpleStatus tailFirst = new SimpleStatus(Status.INFO, "tail-0");
        manager.add(tailFirst);
        List<Status> all = manager.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, all.size());
        assertTrue(all.contains(tailFirst));

        // Fill the tail buffer to its maximum size
        for (int i = 1; i < BasicStatusManager.TAIL_SIZE; i++) {
            manager.add(new SimpleStatus(Status.INFO, "tail-" + i));
        }
        all = manager.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + BasicStatusManager.TAIL_SIZE, all.size());

        // Add additional statuses to cause cyclic overwrite in the tail buffer
        SimpleStatus overflow = new SimpleStatus(Status.INFO, "overflow");
        manager.add(overflow); // this will replace the oldest tail entry (tail-0)

        all = manager.getCopyOfStatusList();
        // size must stay constant
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + BasicStatusManager.TAIL_SIZE, all.size());
        // tail-0 should no longer be present, overflow should be present
        assertFalse(all.stream().anyMatch(s -> "tail-0".equals(s.getMessage())));
        assertTrue(all.stream().anyMatch(s -> "overflow".equals(s.getMessage())));
    }

    @Test
    public void testAddStatusListenerNullIsAcceptedButWillThrowLater() {
        BasicStatusManager manager = new BasicStatusManager();
        // The implementation does not guard against null, so adding null should succeed
        assertTrue(manager.add((StatusListener) null));
        // The internal list now contains a null entry
        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertNull(listeners.get(0));

        // Adding a status afterwards should cause a NullPointerException when trying to notify the null listener
        try {
            manager.add(new SimpleStatus(Status.INFO, "test"));
            fail("Expected NullPointerException due to null listener");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /*** 4. Consolidated test file ***************************************************************/

}
