package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Before;
import org.junit.Test;

import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListenerTest {

    private TrivialStatusListener listener;
    private SimpleStatus status1;
    private SimpleStatus status2;

    /** Minimal concrete implementation of the Status interface for testing purposes. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        // constants required by the interface
        @Override public int INFO  = 0;
        @Override public int WARN  = 1;
        @Override public int ERROR = 2;

        @Override public int getLevel()               { return level; }
        @Override public int getEffectiveLevel()      { return level; }
        @Override public Object getOrigin()           { return null; }
        @Override public String getMessage()          { return message; }
        @Override public Throwable getThrowable()    { return null; }
        @Override public Long getDate()               { return null; }
        @Override public long getTimestamp()          { return System.currentTimeMillis(); }
        @Override public boolean hasChildren()        { return false; }
        @Override public void add(Status child)       { /* no‑op */ }
        @Override public boolean remove(Status child){ return false; }
        @Override public Iterator<Status> iterator()  { return java.util.Collections.emptyIterator(); }
    }

    @Before
    public void setUp() {
        listener = new TrivialStatusListener();
        status1 = new SimpleStatus(Status.INFO, "first");
        status2 = new SimpleStatus(Status.WARN, "second");
    }

    /* ---------- basic life‑cycle tests ---------- */

    @Test
    public void startShouldMarkListenerAsStarted() {
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());
    }

    @Test
    public void stopShouldMarkListenerAsStopped() {
        listener.start();               // ensure we are in started state first
        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    @Test
    public void isStartedReflectsSequentialStateChanges() {
        assertFalse("Initially listener is not started", listener.isStarted());

        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse(listener.isStarted());

        listener.start();
        assertTrue(listener.isStarted());
    }

    @Test
    public void startIsIdempotent() {
        listener.start();
        listener.start();               // second call should keep it started
        assertTrue(listener.isStarted());
    }

    @Test
    public void stopIsIdempotent() {
        listener.stop();                // stop when already stopped
        assertFalse(listener.isStarted());
    }

    /* ---------- addStatusEvent basic functionality ---------- */

    @Test
    public void addStatusEventWhenStartedAddsToList() {
        listener.start();
        listener.addStatusEvent(status1);
        List<Status> list = listener.list;
        assertEquals(1, list.size());
        assertSame(status1, list.get(0));
    }

    @Test
    public void addStatusEventWhenNotStartedIsIgnored() {
        // listener is not started by default
        listener.addStatusEvent(status1);
        assertTrue("List must stay empty when listener is not started", listener.list.isEmpty());
    }

    /* ---------- edge‑case tests ---------- */

    @Test
    public void addNullStatusWhenStartedIsRecorded() {
        listener.start();
        listener.addStatusEvent(null);
        assertEquals(1, listener.list.size());
        assertNull(listener.list.get(0));
    }

    @Test
    public void multipleAdditionsPreserveOrder() {
        listener.start();
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);
        listener.addStatusEvent(status1); // duplicate on purpose

        List<Status> list = listener.list;
        assertEquals(3, list.size());
        assertSame(status1, list.get(0));
        assertSame(status2, list.get(1));
        assertSame(status1, list.get(2));
    }

    @Test
    public void addStatusEventAfterStopIsIgnored() {
        listener.start();
        listener.addStatusEvent(status1); // first addition should succeed
        listener.stop();
        listener.addStatusEvent(status2); // this one must be ignored

        List<Status> list = listener.list;
        assertEquals(1, list.size());
        assertSame(status1, list.get(0));
    }

    @Test
    public void startThenStopThenAddShouldNotAdd() {
        listener.start();
        listener.stop();
        listener.addStatusEvent(status1);
        assertTrue("List must remain empty after stop()", listener.list.isEmpty());
    }
}
