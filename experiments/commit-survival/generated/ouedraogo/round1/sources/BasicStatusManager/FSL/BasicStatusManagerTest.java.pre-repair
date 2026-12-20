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

    /** Simple concrete implementation of {@link Status} for testing purposes. */
    private static class SimpleStatus implements Status {
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;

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
        public Long getDate() {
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
            // no‑op for simple status
        }

        @Override
        public boolean remove(Status child) {
            return false;
        }

        @Override
        public Iterator<Status> iterator() {
            return new ArrayList<Status>().iterator();
        }

        // expose the constants through the interface contract
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }
    }

    /** Simple concrete implementation of {@link StatusListener} that records received events. */
    private static class RecordingListener implements StatusListener {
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
        BasicStatusManager sm = new BasicStatusManager();

        RecordingListener listener = new RecordingListener();
        assertTrue(sm.add(listener)); // listener registration succeeds

        SimpleStatus status1 = new SimpleStatus(SimpleStatus.WARN, "first warning");
        sm.add(status1);

        // listener should have received the event before count/level are updated
        assertEquals(1, listener.getReceived().size());
        assertSame(status1, listener.getReceived().get(0));

        // count and level should reflect the added status
        assertEquals(1, sm.getCount());
        assertEquals(SimpleStatus.WARN, sm.getLevel());

        // add a lower‑level status and verify count increments but level stays the same
        SimpleStatus status2 = new SimpleStatus(SimpleStatus.INFO, "info message");
        sm.add(status2);
        assertEquals(2, sm.getCount());
        assertEquals(SimpleStatus.WARN, sm.getLevel()); // still WARN
    }

    @Test
    public void testHeaderAndTailBuffersBehaviour() {
        BasicStatusManager sm = new BasicStatusManager();

        int maxHeader = BasicStatusManager.MAX_HEADER_COUNT;
        // fill header completely
        for (int i = 0; i < maxHeader; i++) {
            sm.add(new SimpleStatus(SimpleStatus.INFO, "header-" + i));
        }
        List<Status> listAfterHeader = sm.getCopyOfStatusList();
        assertEquals(maxHeader, listAfterHeader.size());

        // add one more status – it should go to the tail buffer
        SimpleStatus tailStatus = new SimpleStatus(SimpleStatus.INFO, "tail-0");
        sm.add(tailStatus);
        List<Status> listAfterOneTail = sm.getCopyOfStatusList();
        assertEquals(maxHeader + 1, listAfterOneTail.size());
        assertSame(tailStatus, listAfterOneTail.get(listAfterOneTail.size() - 1));

        // now add enough statuses to overflow the tail buffer (TAIL_SIZE = 150)
        int totalToAdd = maxHeader + BasicStatusManager.TAIL_SIZE + 10; // 10 more than tail capacity
        for (int i = 0; i < BasicStatusManager.TAIL_SIZE + 10; i++) {
            sm.add(new SimpleStatus(SimpleStatus.INFO, "extra-" + i));
        }

        List<Status> finalList = sm.getCopyOfStatusList();
        assertEquals(maxHeader + BasicStatusManager.TAIL_SIZE, finalList.size());

        // verify that the first element is still the first header entry
        assertEquals("header-0", finalList.get(0).getMessage());

        // verify that the last element is the most recent status added
        assertEquals("extra-9", finalList.get(finalList.size() - 1).getMessage());
    }

    @Test
    public void testClearResetsCountAndCollectionsButKeepsLevel() {
        BasicStatusManager sm = new BasicStatusManager();

        sm.add(new SimpleStatus(SimpleStatus.ERROR, "error"));
        sm.add(new SimpleStatus(SimpleStatus.WARN, "warn"));
        assertEquals(2, sm.getCount());
        assertEquals(SimpleStatus.ERROR, sm.getLevel());

        sm.clear();

        assertEquals(0, sm.getCount());
        assertTrue(sm.getCopyOfStatusList().isEmpty());

        // level is *not* reset by clear()
        assertEquals(SimpleStatus.ERROR, sm.getLevel());
    }

    @Test
    public void testAddOnConsoleStatusListenerPreventsDuplicates() {
        BasicStatusManager sm = new BasicStatusManager();

        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();

        // first addition succeeds
        assertTrue(sm.add(consoleListener1));
        // second addition of the same class fails
        assertFalse(sm.add(consoleListener2));

        List<StatusListener> listeners = sm.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertSame(consoleListener1, listeners.get(0));
    }

    @Test
    public void testAddAndRemoveNonConsoleListener() {
        BasicStatusManager sm = new BasicStatusManager();

        RecordingListener listener = new RecordingListener();
        assertTrue(sm.add(listener));
        assertEquals(1, sm.getCopyOfStatusListenerList().size());

        sm.remove(listener);
        assertTrue(sm.getCopyOfStatusListenerList().isEmpty());
    }

    @Test
    public void testGetCopyOfStatusListenerListIsIndependent() {
        BasicStatusManager sm = new BasicStatusManager();

        RecordingListener l1 = new RecordingListener();
        RecordingListener l2 = new RecordingListener();

        sm.add(l1);
        sm.add(l2);

        List<StatusListener> copy = sm.getCopyOfStatusListenerList();
        assertEquals(2, copy.size());

        // modify the returned list
        copy.clear();

        // original list inside manager must stay unchanged
        assertEquals(2, sm.getCopyOfStatusListenerList().size());
    }

    @Test
    public void testMultipleListenersReceiveEventsInOrder() {
        BasicStatusManager sm = new BasicStatusManager();

        RecordingListener first = new RecordingListener();
        RecordingListener second = new RecordingListener();

        sm.add(first);
        sm.add(second);

        SimpleStatus s = new SimpleStatus(SimpleStatus.INFO, "ordered");
        sm.add(s);

        List<Status> firstReceived = first.getReceived();
        List<Status> secondReceived = second.getReceived();

        assertEquals(1, firstReceived.size());
        assertEquals(1, secondReceived.size());
        assertSame(s, firstReceived.get(0));
        assertSame(s, secondReceived.get(0));
    }

    @Test
    public void testLevelUpdatesOnlyWhenHigher() {
        BasicStatusManager sm = new BasicStatusManager();

        sm.add(new SimpleStatus(SimpleStatus.INFO, "info"));
        assertEquals(SimpleStatus.INFO, sm.getLevel());

        sm.add(new SimpleStatus(SimpleStatus.WARN, "warn"));
        assertEquals(SimpleStatus.WARN, sm.getLevel());

        // adding a lower level must not downgrade the manager's level
        sm.add(new SimpleStatus(SimpleStatus.INFO, "another info"));
        assertEquals(SimpleStatus.WARN, sm.getLevel());

        // adding the highest level
        sm.add(new SimpleStatus(SimpleStatus.ERROR, "error"));
        assertEquals(SimpleStatus.ERROR, sm.getLevel());
    }
}
