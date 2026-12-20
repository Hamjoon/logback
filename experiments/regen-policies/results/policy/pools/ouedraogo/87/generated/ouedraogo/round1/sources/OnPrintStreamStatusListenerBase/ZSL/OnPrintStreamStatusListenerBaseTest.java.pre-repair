/**
 * JUnit 4 test suite for {@link OnPrintStreamStatusListenerBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Lifecycle handling (start/stop/isStarted)</li>
 *   <li>Prefix handling</li>
 *   <li>Retrospective threshold getters/setters</li>
 *   <li>Reset‑resistant flag</li>
 *   <li>addStatusEvent behaviour depending on the started flag</li>
 *   <li>Private elapsed‑time logic via reflection</li>
 * </ul>
 *
 * Only public APIs and the classes/interfaces listed in the task description are used.
 * No external mocking frameworks are employed for library classes – a tiny concrete
 * {@code SimpleStatus} implementation is provided for the purpose of the tests.
 */
package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBaseTest {

    /**
     * Minimal concrete {@link Status} implementation sufficient for the tests.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;

        SimpleStatus(int level, String message, long timestamp) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
        }

        // --------------------------------------------------------------------
        // Methods required by the {@link Status} interface – many are not used
        // by the code under test and therefore return sensible defaults.
        // --------------------------------------------------------------------
        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return null; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }

        // The constants defined in the interface are static, so we simply expose them.
        @Override public int INFO() { return 0; }

        @Override public int WARN() { return 1; }

        @Override public int ERROR() { return 2; }
    }

    /**
     * Concrete test subclass of the abstract base class.
     * It supplies a {@link PrintStream} backed by a {@link ByteArrayOutputStream}
     * so that the output can be inspected.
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

    /**
     * Helper that creates a fresh listener together with a fresh output buffer.
     */
    private static TestListener createListener(ByteArrayOutputStream out) {
        PrintStream ps = new PrintStream(out, true);
        return new TestListener(ps);
    }

    @Test
    public void testAddStatusEventWhenNotStartedDoesNotPrint() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TestListener listener = createListener(out);

        SimpleStatus status = new SimpleStatus(0, "test message", System.currentTimeMillis());

        // Listener has NOT been started
        listener.addStatusEvent(status);

        assertEquals("No output expected when listener is not started", 0, out.size());
    }

    @Test
    public void testAddStatusEventWhenStartedPrintsMessageAndPrefix() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TestListener listener = createListener(out);

        // set a prefix and start the listener
        listener.setPrefix("PREFIX-");
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        SimpleStatus status = new SimpleStatus(0, "hello world", System.currentTimeMillis());

        listener.addStatusEvent(status);

        String printed = out.toString();
        assertTrue("Output must contain the configured prefix", printed.startsWith("PREFIX-"));
        assertTrue("Output must contain the status message", printed.contains("hello world"));
    }

    @Test
    public void testIsElapsedTimeLongerThanThresholdLogic() throws Exception {
        // Use reflection to access the private method
        Method method = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        method.setAccessible(true);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TestListener listener = createListener(out);
        listener.setRetrospective(300L); // threshold = 300 ms

        // Case 1: elapsed time (now - timestamp) = 200 < 300  => should return true
        boolean result1 = (Boolean) method.invoke(listener, 1000L, 800L);
        assertTrue("Elapsed time 200 < threshold 300 should return true", result1);

        // Case 2: elapsed time = 400 > 300 => should return false
        boolean result2 = (Boolean) method.invoke(listener, 1000L, 600L);
        assertFalse("Elapsed time 400 > threshold 300 should return false", result2);
    }

    @Test
    public void testRetrospectiveThresholdGetterSetter() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TestListener listener = createListener(out);

        assertEquals("Default retrospective threshold must match constant",
                300L, listener.getRetrospective());

        listener.setRetrospective(1234L);
        assertEquals("Getter must return the value set by setter", 1234L, listener.getRetrospective());
    }

    @Test
    public void testStartStopAndIsStarted() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TestListener listener = createListener(out);

        assertFalse("Initially the listener must not be started", listener.isStarted());

        listener.start();
        assertTrue("After start() the listener must be started", listener.isStarted());

        listener.stop();
        assertFalse("After stop() the listener must not be started", listener.isStarted());
    }

    @Test
    public void testResetResistantFlag() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TestListener listener = createListener(out);

        // default is false
        assertFalse("resetResistant should be false by default", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("After setting to true, flag must be true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("After setting back to false, flag must be false", listener.isResetResistant());
    }

    @Test
    public void testStartDoesNotThrowWhenContextIsNull() {
        // The base class guards against a null context inside retrospectivePrint().
        // This test simply ensures that start() runs without throwing any exception
        // when no context is supplied.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TestListener listener = createListener(out);

        // No context is set – the default is null.
        listener.start(); // should not throw
        assertTrue("Listener must be marked as started", listener.isStarted());
    }
}
