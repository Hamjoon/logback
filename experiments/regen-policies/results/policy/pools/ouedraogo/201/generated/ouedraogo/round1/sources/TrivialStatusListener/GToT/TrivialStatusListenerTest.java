package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;

/**
 * Comprehensive JUnit 4 tests for {@link TrivialStatusListener}.
 *
 * The tests cover:
 *   – basic lifecycle methods (start/stop/isStarted)
 *   – normal usage of addStatusEvent
 *   – edge cases such as adding null or invoking lifecycle methods repeatedly
 *
 * No external mocking frameworks are used; a tiny concrete {@link Status}
 * implementation (SimpleStatus) is provided inside the test class.
 */
public class TrivialStatusListenerTest {

    /** Minimal concrete {@link Status} implementation used only for testing. */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) { this.message = message; }

        @Override public int INFO = 0;
        @Override public int WARN = 1;
        @Override public int ERROR = 2;
        @Override public int getLevel() { return INFO; }
        @Override public int getEffectiveLevel() { return INFO; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }
    }

    /** Helper to create a fresh listener for each test. */
    private TrivialStatusListener newListener() {
        return new TrivialStatusListener();
    }

    /* --------------------------------------------------------------
     * 1. Lifecycle basic tests
     * -------------------------------------------------------------- */

    @Test
    public void start_ShouldSetStartedTrue() {
        TrivialStatusListener l = newListener();
        assertFalse(l.isStarted());
        l.start();
        assertTrue(l.isStarted());
    }

    @Test
    public void stop_ShouldSetStartedFalse() {
        TrivialStatusListener l = newListener();
        l.start();               // first start
        assertTrue(l.isStarted());
        l.stop();
        assertFalse(l.isStarted());
    }

    @Test
    public void startCalledMultipleTimes_ShouldRemainStarted() {
        TrivialStatusListener l = newListener();
        l.start();
        l.start();   // second call – should be idempotent
        assertTrue(l.isStarted());
    }

    @Test
    public void stopCalledWithoutStart_ShouldRemainStopped() {
        TrivialStatusListener l = newListener();
        assertFalse(l.isStarted());
        l.stop();    // should not throw and stay false
        assertFalse(l.isStarted());
    }

    /* --------------------------------------------------------------
     * 2. addStatusEvent normal usage
     * -------------------------------------------------------------- */

    @Test
    public void addStatusEvent_WhenStarted_ShouldAddToList() {
        TrivialStatusListener l = newListener();
        l.start();
        Status s = new SimpleStatus("test message");
        l.addStatusEvent(s);
        assertEquals(1, l.list.size());
        assertSame(s, l.list.get(0));
    }

    @Test
    public void addStatusEvent_WhenNotStarted_ShouldIgnore() {
        TrivialStatusListener l = newListener();
        // listener is NOT started
        Status s = new SimpleStatus("ignored");
        l.addStatusEvent(s);
        assertTrue(l.list.isEmpty());
    }

    /* --------------------------------------------------------------
     * 3. Edge cases for addStatusEvent
     * -------------------------------------------------------------- */

    @Test
    public void addStatusEvent_NullWhenStarted_ShouldStoreNull() {
        TrivialStatusListener l = newListener();
        l.start();
        l.addStatusEvent(null);
        assertEquals(1, l.list.size());
        assertNull(l.list.get(0));
    }

    @Test
    public void addStatusEvent_NullWhenNotStarted_ShouldNotStore() {
        TrivialStatusListener l = newListener();
        // not started
        l.addStatusEvent(null);
        assertTrue(l.list.isEmpty());
    }

    /* --------------------------------------------------------------
     * 4. Initial state sanity check
     * -------------------------------------------------------------- */

    @Test
    public void newlyCreatedListener_ShouldBeNotStartedAndEmptyList() {
        TrivialStatusListener l = newListener();
        assertFalse(l.isStarted());
        assertTrue(l.list.isEmpty());
    }
}
