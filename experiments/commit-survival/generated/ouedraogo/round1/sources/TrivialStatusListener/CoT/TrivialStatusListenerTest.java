package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Unit tests for {@link TrivialStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal behaviour of start/stop/isStarted</li>
 *   <li>Behaviour of {@code addStatusEvent} when the listener is started or stopped</li>
 *   <li>Edge‑cases such as adding {@code null} and repeated start/stop calls</li>
 * </ul>
 */
public class TrivialStatusListenerTest {

    /**
     * Simple concrete implementation of {@link Status} used only for testing.
     * It provides the minimal contract required by {@code TrivialStatusListener}.
     */
    private static class SimpleStatus implements Status {
        private final String message;
        private final int level;

        SimpleStatus(String message, int level) {
            this.message = message;
            this.level = level;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return null; }
    }

    /*** 1. Verify public method signatures ***/
    @Test
    public void testPublicMethodSignatures() throws NoSuchMethodException {
        Class<?> clazz = TrivialStatusListener.class;

        // void addStatusEvent(Status)
        assertNotNull(clazz.getMethod("addStatusEvent", Status.class));

        // void start()
        assertNotNull(clazz.getMethod("start"));

        // void stop()
        assertNotNull(clazz.getMethod("stop"));

        // boolean isStarted()
        assertNotNull(clazz.getMethod("isStarted"));
    }

    /*** 2. Basic lifecycle tests ***/
    @Test
    public void testStartSetsStartedFlag() {
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Initially not started", listener.isStarted());

        listener.start();
        assertTrue("After start() should be started", listener.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse("After stop() should not be started", listener.isStarted());
    }

    @Test
    public void testRepeatedStartAndStopCalls() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // start twice – flag stays true
        listener.start();
        listener.start();
        assertTrue(listener.isStarted());

        // stop twice – flag stays false
        listener.stop();
        listener.stop();
        assertFalse(listener.isStarted());
    }

    /*** 3. addStatusEvent normal behaviour ***/
    @Test
    public void testAddStatusEventWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        Status s1 = new SimpleStatus("msg1", 0);
        Status s2 = new SimpleStatus("msg2", 1);

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);

        assertEquals("Two events should be recorded", 2, listener.list.size());
        assertSame("First event should be s1", s1, listener.list.get(0));
        assertSame("Second event should be s2", s2, listener.list.get(1));
    }

    @Test
    public void testAddStatusEventWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        // listener is NOT started

        Status s = new SimpleStatus("ignored", 0);
        listener.addStatusEvent(s);

        assertTrue("List must stay empty when listener is not started", listener.list.isEmpty());
    }

    /*** 4. Edge‑case tests ***/
    @Test
    public void testAddNullStatusWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        listener.addStatusEvent(null);

        assertEquals("List should contain one element (null)", 1, listener.list.size());
        assertNull("The stored element must be null", listener.list.get(0));
    }

    @Test
    public void testAddNullStatusWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        // not started
        listener.addStatusEvent(null);
        assertTrue("List must stay empty when not started even with null", listener.list.isEmpty());
    }

    @Test
    public void testAddStatusAfterStopIsIgnored() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        Status before = new SimpleStatus("before stop", 0);
        listener.addStatusEvent(before);
        assertEquals(1, listener.list.size());

        listener.stop();

        Status after = new SimpleStatus("after stop", 1);
        listener.addStatusEvent(after);
        assertEquals("No new events should be recorded after stop()", 1, listener.list.size());
        assertSame("Existing element should still be the first one", before, listener.list.get(0));
    }

    /*** 5. Verify that the internal list is mutable as expected ***/
    @Test
    public void testListIsModifiableExternally() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        Status s = new SimpleStatus("external modify", 0);
        listener.addStatusEvent(s);
        assertEquals(1, listener.list.size());

        // Directly remove the element via the public field
        listener.list.clear();
        assertTrue("External clear should empty the list", listener.list.isEmpty());
    }
}
