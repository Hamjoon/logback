package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OnPrintStreamStatusListenerBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public API methods (signatures listed in the comment block).</li>
 *   <li>Typical usage scenarios (prefix handling, start/stop lifecycle).</li>
 *   <li>Edge‑case and error‑scenario verification (null prefix, zero/negative retrospective,
 *       invocation before start, internal time‑threshold logic).</li>
 * </ul>
 *
 * A minimal concrete subclass {@code TestListener} is provided so that the abstract
 * {@code getPrintStream()} method can be exercised without using any external library
 * classes.  A tiny {@code SimpleStatus} implementation of {@link Status} supplies the
 * data required by {@link StatusPrinter#buildStr(StringBuilder, String, Status)}.
 *
 * No mocking frameworks are used – all objects are created via real constructors.
 */
public class OnPrintStreamStatusListenerBaseTest {

    /* -------------------------------------------------------------
     *  Helper classes
     * ------------------------------------------------------------- */

    /**
     * Very small {@link Status} implementation sufficient for the tests.
     * Only the methods used by {@link StatusPrinter#buildStr} are given
     * meaningful values; the rest return default / dummy data.
     */
    private static class SimpleStatus implements Status {
        private final long timestamp;
        private final String message;

        SimpleStatus(long timestamp, String message) {
            this.timestamp = timestamp;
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
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /**
     * Concrete test implementation of the abstract class.
     * It writes to an in‑memory {@link ByteArrayOutputStream} so that
     * the printed output can be inspected.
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

    /* -------------------------------------------------------------
     *  1.  Public method signature list (for documentation)
     * ------------------------------------------------------------- */
    /*
        public void addStatusEvent(Status status)
        public void start()
        public String getPrefix()
        public void setPrefix(String prefix)
        public void setRetrospective(long retrospective)
        public long getRetrospective()
        public void stop()
        public boolean isStarted()
        public boolean isResetResistant()
        public void setResetResistant(boolean resetResistant)
    */

    /* -------------------------------------------------------------
     *  2.  Basic functional tests for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testPrefixGetterSetter() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        assertNull("Default prefix should be null", listener.getPrefix());

        listener.setPrefix("[TEST] ");
        assertEquals("[TEST] ", listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetterSetter() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE,
                listener.getRetrospective());

        listener.setRetrospective(500L);
        assertEquals(500L, listener.getRetrospective());

        listener.setRetrospective(0L);
        assertEquals(0L, listener.getRetrospective());

        listener.setRetrospective(-100L);
        assertEquals(-100L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        assertFalse(listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant());
    }

    @Test
    public void testLifecycleStartStop() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        assertFalse(listener.isStarted());

        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse(listener.isStarted());
    }

    @Test
    public void testAddStatusEventWhenNotStartedDoesNothing() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        // listener not started
        SimpleStatus status = new SimpleStatus(System.currentTimeMillis(), "msg");
        listener.addStatusEvent(status);

        assertEquals("No output expected when listener is not started", 0, baos.size());
    }

    @Test
    public void testAddStatusEventWhenStartedPrintsMessage() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        listener.start(); // now isStarted == true
        SimpleStatus status = new SimpleStatus(System.currentTimeMillis(), "hello world");
        listener.addStatusEvent(status);

        String output = baos.toString();
        assertTrue("Output should contain the original message", output.contains("hello world"));
    }

    @Test
    public void testAddStatusEventWithPrefix() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        listener.setPrefix("[PREFIX] ");
        listener.start();
        SimpleStatus status = new SimpleStatus(System.currentTimeMillis(), "payload");
        listener.addStatusEvent(status);

        String output = baos.toString();
        assertTrue("Output should start with the configured prefix", output.startsWith("[PREFIX] "));
        assertTrue("Output should contain the payload message", output.contains("payload"));
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case / exception scenario tests
     * ------------------------------------------------------------- */

    @Test
    public void testStartWithZeroRetrospectiveDoesNotThrow() {
        // Zero retrospective disables retrospectivePrint()
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        listener.setRetrospective(0L);
        // No context is set, retrospectivePrint() would early‑return anyway.
        // The test simply ensures no exception is thrown.
        listener.start();
        assertTrue(listener.isStarted());
    }

    @Test
    public void testStartWithNegativeRetrospectiveDoesNotThrow() {
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        listener.setRetrospective(-10L);
        listener.start();
        assertTrue(listener.isStarted());
    }

    @Test
    public void testIsElapsedTimeLongerThanThresholdLogic() throws Exception {
        // Use reflection to access the private method
        TestListener listener = new TestListener(new PrintStream(new ByteArrayOutputStream()));
        Method m = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        m.setAccessible(true);

        long now = System.currentTimeMillis();

        // Case 1: elapsed time smaller than threshold -> should return true
        listener.setRetrospective(500L);
        boolean result = (Boolean) m.invoke(listener, now, now - 200L);
        assertTrue("When elapsed < threshold, method should return true", result);

        // Case 2: elapsed time equal to threshold -> false (because < not <=)
        result = (Boolean) m.invoke(listener, now, now - 500L);
        assertFalse("When elapsed == threshold, method should return false", result);

        // Case 3: elapsed time greater than threshold -> false
        result = (Boolean) m.invoke(listener, now, now - 800L);
        assertFalse("When elapsed > threshold, method should return false", result);
    }

    @Test
    public void testAddStatusEventWithNullMessage() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));
        listener.start();

        SimpleStatus status = new SimpleStatus(System.currentTimeMillis(), null);
        listener.addStatusEvent(status);

        // StatusPrinter builds a string like "null" for a null message – we just
        // verify that no NullPointerException is thrown and something is printed.
        assertTrue("Output should contain at least the word 'null'", baos.toString().contains("null"));
    }

    /* -------------------------------------------------------------
     *  4.  Integration‑style test for retrospectivePrint via start()
     * ------------------------------------------------------------- */
    // Because the library's Context and StatusManager are interfaces without
    // concrete implementations provided in the exercise, a full end‑to‑end
    // retrospective test would require building those classes, which is
    // out of scope.  The above unit tests already validate the public contract
    // and the internal threshold logic.

}
