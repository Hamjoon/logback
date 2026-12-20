package ch.qos.logback.core.status;

import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBaseTest {

    /**
     * Minimal {@link Status} implementation used only for the purpose of these tests.
     */
    private static class SimpleStatus implements Status {
        private final long timestamp;
        private final String message;

        SimpleStatus(String message) {
            this.timestamp = System.currentTimeMillis();
            this.message = message;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }
        @Override public int getLevel() { return INFO(); }
        @Override public int getEffectiveLevel() { return INFO(); }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /**
     * Concrete subclass of the abstract class under test.
     * It simply returns the {@link PrintStream} supplied at construction time.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Simple getter / setter / lifecycle tests                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testInitialState() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        assertFalse("listener must not be started initially", listener.isStarted());
        assertNull("prefix should be null initially", listener.getPrefix());
        assertEquals("default retrospective value must match constant",
                OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE,
                listener.getRetrospective());
        assertFalse("resetResistant defaults to false", listener.isResetResistant());
    }

    @Test
    public void testStartAndStopLifecycle() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        listener.start();
        assertTrue("listener must be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("listener must not be started after stop()", listener.isStarted());
    }

    @Test
    public void testPrefixGetterSetter() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        assertNull(listener.getPrefix());

        listener.setPrefix("[PREFIX] ");
        assertEquals("[PREFIX] ", listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetterSetter() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        listener.setRetrospective(1234L);
        assertEquals(1234L, listener.getRetrospective());

        // resetting to zero must be reflected
        listener.setRetrospective(0L);
        assertEquals(0L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantGetterSetter() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        assertFalse(listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Behaviour of addStatusEvent (started vs not started)               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddStatusEventWhenNotStartedProducesNoOutput() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        // listener is NOT started
        listener.addStatusEvent(new SimpleStatus("should not appear"));
        assertEquals("No output must be produced when listener is not started",
                0, baos.size());
    }

    @Test
    public void testAddStatusEventWhenStartedProducesOutput() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        listener.start(); // now started
        SimpleStatus status = new SimpleStatus("hello world");
        listener.addStatusEvent(status);

        String output = baos.toString();
        assertTrue("Output must contain the status message", output.contains("hello world"));
        // The output must be non‑empty
        assertFalse("Output must not be empty", output.isEmpty());
    }

    @Test
    public void testAddStatusEventWithPrefixIsPrinted() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        listener.setPrefix("[MY PREFIX] ");
        listener.start();

        SimpleStatus status = new SimpleStatus("msg-with-prefix");
        listener.addStatusEvent(status);

        String output = baos.toString();
        assertTrue("Output must contain the configured prefix", output.startsWith("[MY PREFIX] "));
        assertTrue("Output must contain the status message", output.contains("msg-with-prefix"));
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case: retrospective threshold of zero (no retrospective print) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartWithZeroRetrospectiveDoesNotThrowAndSetsStarted() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        listener.setRetrospective(0L); // disable retrospective printing
        listener.start(); // must not throw any NPE even though context is null
        assertTrue("Listener must be started even when retrospective is zero", listener.isStarted());
        // No output expected because retrospectivePrint is bypassed and we never added a status
        assertEquals(0, baos.size());
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Verify that isElapsedTimeLongerThanThreshold works as expected   */
    /*    (indirectly via reflection because the method is private).        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsElapsedTimeLongerThanThresholdLogic() throws Exception {
        // Use reflection to access the private method
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        // Default threshold = 300 ms
        long now = System.currentTimeMillis();

        // status timestamp only 100 ms ago → elapsed = 100 < 300 → should return true
        java.lang.reflect.Method m = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        m.setAccessible(true);
        boolean recent = (boolean) m.invoke(listener, now, now - 100);
        assertTrue("Recent status (100 ms ago) must be considered within threshold", recent);

        // status timestamp 500 ms ago → elapsed = 500 > 300 → should return false
        boolean old = (boolean) m.invoke(listener, now, now - 500);
        assertFalse("Older status (500 ms ago) must be considered beyond threshold", old);
    }
}
