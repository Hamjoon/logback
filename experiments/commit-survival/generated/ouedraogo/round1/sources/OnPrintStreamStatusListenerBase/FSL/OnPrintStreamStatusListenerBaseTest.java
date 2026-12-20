package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBaseTest {

    /**
     * Minimal concrete {@link Status} implementation used only for the
     * assertions in this test suite.  It supplies the data required by
     * {@link StatusPrinter#buildStr(java.lang.StringBuilder, String, Status)}.
     */
    private static class SimpleStatus implements Status {
        private final String message;
        private final long timestamp;
        private final int level;

        SimpleStatus(String message, long timestamp, int level) {
            this.message = message;
            this.timestamp = timestamp;
            this.level = level;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return timestamp; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /**
     * Concrete subclass of the abstract class under test.  The only abstract
     * method – {@code getPrintStream()} – returns a {@link PrintStream} that
     * writes into a {@link ByteArrayOutputStream} supplied by the test.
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

    @Test
    public void testPrefixGetterSetter() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        assertNull(listener.getPrefix());

        listener.setPrefix(">>> ");
        assertEquals(">>> ", listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetterSetter() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        // default value
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE,
                listener.getRetrospective());

        listener.setRetrospective(500L);
        assertEquals(500L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        assertFalse(listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant());
    }

    @Test
    public void testStartSetsStartedAndHandlesNullContext() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        // No context is set – retrospectivePrint should simply return.
        listener.setRetrospective(100L);
        listener.start();

        assertTrue(listener.isStarted());
        // No output expected because retrospectivePrint returned early.
        assertEquals(0, baos.size());
    }

    @Test
    public void testStopClearsStartedFlag() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse(listener.isStarted());
    }

    @Test
    public void testAddStatusEventWhenNotStartedDoesNotPrint() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        SimpleStatus status = new SimpleStatus("test message", System.currentTimeMillis(), Status.INFO);
        listener.addStatusEvent(status);

        // Listener has never been started – nothing should be printed.
        assertEquals(0, baos.size());
    }

    @Test
    public void testAddStatusEventWhenStartedPrintsMessage() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        listener.start(); // now isStarted == true
        SimpleStatus status = new SimpleStatus("hello world", System.currentTimeMillis(), Status.INFO);
        listener.addStatusEvent(status);

        String output = baos.toString();
        assertTrue("Output should contain the original message",
                output.contains("hello world"));
    }

    @Test
    public void testAddStatusEventRespectsPrefix() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));
        listener.setPrefix("[PREFIX] ");

        listener.start();
        SimpleStatus status = new SimpleStatus("msg", System.currentTimeMillis(), Status.INFO);
        listener.addStatusEvent(status);

        String output = baos.toString();
        assertTrue("Output should start with the configured prefix",
                output.startsWith("[PREFIX]"));
    }

    @Test
    public void testIsElapsedTimeLongerThanThresholdLogic() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        // Use reflection to access the private method.
        Method method = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        method.setAccessible(true);

        long now = 1_000L;
        long timestamp = 800L; // elapsed = 200

        // Set a threshold larger than elapsed – method should return true (elapsed < threshold)
        listener.setRetrospective(300L);
        boolean result = (boolean) method.invoke(listener, now, timestamp);
        assertTrue(result);

        // Set a threshold smaller than elapsed – method should return false
        listener.setRetrospective(100L);
        result = (boolean) method.invoke(listener, now, timestamp);
        assertFalse(result);
    }

    @Test
    public void testRetrospectivePrintDoesNothingWhenContextIsNull() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        // Ensure context is null (default) and retrospective threshold is positive
        listener.setRetrospective(10L);

        // Invoke the private retrospectivePrint method via reflection.
        Method retrospectivePrint = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("retrospectivePrint");
        retrospectivePrint.setAccessible(true);
        retrospectivePrint.invoke(listener);

        // No exception and no output expected.
        assertEquals(0, baos.size());
    }
}
