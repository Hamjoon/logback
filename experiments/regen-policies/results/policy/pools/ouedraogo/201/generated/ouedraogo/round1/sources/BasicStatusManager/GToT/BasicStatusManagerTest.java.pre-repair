package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BasicStatusManager}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods and their normal use cases.</li>
 *   <li>Edge‑case behaviour such as tail‑buffer overflow, duplicate
 *       {@link OnConsoleStatusListener} handling, and copy‑on‑read semantics.</li>
 *   <li>Exception scenarios (e.g. adding a {@code null} status).</li>
 * </ul>
 *
 * The tests use simple concrete implementations of {@link Status} and
 * {@link StatusListener} defined as static inner classes – no mocking or
 * subclassing of library abstract classes is performed, complying with the
 * constraints of the task.
 */
public class BasicStatusManagerTest {

    /* --------------------------------------------------------------------- */
    /*  Helper concrete implementations                                       */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used by the tests. */
    private static class TestStatus implements Status {
        private final int level;
        private final String message;
        private final List<Status> children = new ArrayList<>();

        TestStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int INFO()  { return Status.INFO; }
        @Override public int WARN()  { return Status.WARN; }
        @Override public int ERROR() { return Status.ERROR; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return System.currentTimeMillis(); }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public void add(Status child) { children.add(child); }
        @Override public boolean remove(Status child) { return children.remove(child); }
        @Override public Iterator<Status> iterator() { return children.iterator(); }
    }

    /** Simple {@link StatusListener} that records every status it receives. */
    private static class RecordingStatusListener implements StatusListener {
        private final List<Status> received = new ArrayList<>();

        @Override public void addStatusEvent(Status status) {
            received.add(status);
        }

        List<Status> getReceived() {
            return Collections.unmodifiableList(received);
        }
    }

    /** Minimal concrete {@link OnConsoleStatusListener} – the real class
     *  extends {@code OnPrintStreamStatusListenerBase} which in turn requires a
     *  {@code PrintStream}.  For the purpose of the tests we just supply a
     *  dummy stream. */
    private static class DummyOnConsoleStatusListener extends OnConsoleStatusListener {
        private final PrintStream out = System.out; // any stream works

        @Override protected PrintStream getPrintStream() {
            return out;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  1. add(Status) – basic functionality                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddStatusUpdatesCountAndLevel() {
        BasicStatusManager manager = new BasicStatusManager();

        // start level is INFO
        assertEquals(Status.INFO, manager.getLevel());
        assertEquals(0, manager.getCount());

        // INFO status – level stays INFO
        manager.add(new TestStatus(Status.INFO, "info"));
        assertEquals(1, manager.getCount());
        assertEquals(Status.INFO, manager.getLevel());

        // WARN status – level should rise to WARN
        manager.add(new TestStatus(Status.WARN, "warn"));
        assertEquals(2, manager.getCount());
        assertEquals(Status.WARN, manager.getLevel());

        // ERROR status – level should rise to ERROR
        manager.add(new TestStatus(Status.ERROR, "error"));
        assertEquals(3, manager.getCount());
        assertEquals(Status.ERROR, manager.getLevel());
    }

    /* --------------------------------------------------------------------- */
    /*  2. getCopyOfStatusList – copy‑on‑read semantics                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetCopyOfStatusListIsIndependent() {
        BasicStatusManager manager = new BasicStatusManager();
        TestStatus s1 = new TestStatus(Status.INFO, "one");
        TestStatus s2 = new TestStatus(Status.WARN, "two");

        manager.add(s1);
        manager.add(s2);

        List<Status> copy = manager.getCopyOfStatusList();
        assertEquals(2, copy.size());
        assertTrue(copy.contains(s1));
        assertTrue(copy.contains(s2));

        // modify the returned list – should NOT affect the manager's internal list
        copy.clear();
        assertEquals(2, manager.getCopyOfStatusList().size());
    }

    /* --------------------------------------------------------------------- */
    /*  3. Tail‑buffer overflow (MAX_HEADER_COUNT)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTailBufferIsUsedAfterHeaderLimit() {
        BasicStatusManager manager = new BasicStatusManager();

        // Add MAX_HEADER_COUNT + 10 statuses
        int total = BasicStatusManager.MAX_HEADER_COUNT + 10;
        for (int i = 0; i < total; i++) {
            manager.add(new TestStatus(Status.INFO, "msg-" + i));
        }

        assertEquals(total, manager.getCount());
        List<Status> all = manager.getCopyOfStatusList();
        assertEquals(total, all.size());

        // The first element should be the first added status
        assertEquals("msg-0", all.get(0).getMessage());

        // The element at index MAX_HEADER_COUNT should be the first one that went
        // into the tail buffer (i.e. the (MAX_HEADER_COUNT)th added status)
        assertEquals("msg-" + BasicStatusManager.MAX_HEADER_COUNT,
                     all.get(BasicStatusManager.MAX_HEADER_COUNT).getMessage());
    }

    /* --------------------------------------------------------------------- */
    /*  4. Listener handling – add, event firing, duplicate OnConsole       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddListenerAndEventFiring() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        assertTrue(manager.add(listener));
        TestStatus status = new TestStatus(Status.WARN, "listener test");
        manager.add(status);

        List<Status> received = listener.getReceived();
        assertEquals(1, received.size());
        assertSame(status, received.get(0));
    }

    @Test
    public void testOnConsoleStatusListenerDuplicatePrevention() {
        BasicStatusManager manager = new BasicStatusManager();
        DummyOnConsoleStatusListener console1 = new DummyOnConsoleStatusListener();
        DummyOnConsoleStatusListener console2 = new DummyOnConsoleStatusListener();

        // First installation succeeds
        assertTrue(manager.add(console1));
        // Second installation of the *same class* must be rejected
        assertFalse(manager.add(console2));

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
        assertTrue(listeners.get(0) instanceof DummyOnConsoleStatusListener);
    }

    @Test
    public void testRemoveListener() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        manager.add(listener);
        assertEquals(1, manager.getCopyOfStatusListenerList().size());

        manager.remove(listener);
        assertTrue(manager.getCopyOfStatusListenerList().isEmpty());

        // Removing a listener that is not present must be a no‑op (no exception)
        manager.remove(listener);
    }

    @Test
    public void testGetCopyOfStatusListenerListIsIndependent() {
        BasicStatusManager manager = new BasicStatusManager();
        RecordingStatusListener listener = new RecordingStatusListener();

        manager.add(listener);
        List<StatusListener> copy = manager.getCopyOfStatusListenerList();
        assertEquals(1, copy.size());

        // Mutating the copy must not affect the manager
        copy.clear();
        assertEquals(1, manager.getCopyOfStatusListenerList().size());
    }

    /* --------------------------------------------------------------------- */
    /*  5. clear() – state reset                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testClearResetsCountAndListsButNotLevel() {
        BasicStatusManager manager = new BasicStatusManager();

        // add a high‑level status so the manager's level becomes ERROR
        manager.add(new TestStatus(Status.ERROR, "error"));
        assertEquals(Status.ERROR, manager.getLevel());

        // add a few more statuses
        manager.add(new TestStatus(Status.INFO, "info1"));
        manager.add(new TestStatus(Status.WARN, "warn1"));
        assertEquals(3, manager.getCount());

        // clear
        manager.clear();

        assertEquals(0, manager.getCount());
        assertTrue(manager.getCopyOfStatusList().isEmpty());
        // level is *not* reset by clear() – it stays at the highest level seen
        assertEquals(Status.ERROR, manager.getLevel());
    }

    /* --------------------------------------------------------------------- */
    /*  6. Edge case – adding a null status (should throw NPE)               */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAddNullStatusThrowsNPE() {
        BasicStatusManager manager = new BasicStatusManager();
        manager.add(null); // triggers NPE when manager tries to call getLevel()
    }
}
