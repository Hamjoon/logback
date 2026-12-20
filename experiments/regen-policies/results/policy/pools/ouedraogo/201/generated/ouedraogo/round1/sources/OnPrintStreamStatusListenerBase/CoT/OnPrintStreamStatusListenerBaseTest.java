/**
 * JUnit 4 test cases for {@link OnPrintStreamStatusListenerBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public accessor / mutator methods (prefix, retrospective, resetResistant)</li>
 *   <li>Life‑cycle methods (start, stop, isStarted)</li>
 *   <li>addStatusEvent behaviour before and after start()</li>
 *   <li>Edge cases such as null prefix, zero retrospective threshold and
 *       multiple start/stop invocations.</li>
 * </ul>
 *
 * Only the public API of the class and the helper interfaces supplied in the
 * description are used.  No external mocking frameworks are employed – a
 * minimal concrete subclass and a tiny {@code SimpleStatus} implementation are
 * defined inside the test class.
 */
package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBaseTest {

    /**
     * Minimal concrete subclass that supplies a {@link PrintStream} for the
     * abstract {@code getPrintStream()} method.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream out;

        TestListener(PrintStream out) {
            this.out = out;
        }

        @Override
        protected PrintStream getPrintStream() {
            return out;
        }
    }

    /**
     * Very small {@link Status} implementation sufficient for the
     * {@link StatusPrinter#buildStr(java.lang.StringBuilder, java.lang.String, Status)}
     * call used inside {@code OnPrintStreamStatusListenerBase}.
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
        public long getTimestamp() {
            return timestamp;
        }

        @Override
        public boolean hasChildren() {
            return false;
        }

        @Override
        public void add(Status child) {
            // No‑op – this simple implementation never has children
        }

        @Override
        public boolean remove(Status child) {
            return false;
        }

        @Override
        public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }

        // The interface defines default methods for getDate() etc.; we rely on defaults.
    }

    private ByteArrayOutputStream baos;
    private PrintStream testPrintStream;
    private TestListener listener;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(baos, true);
        listener = new TestListener(testPrintStream);
    }

    @After
    public void tearDown() {
        testPrintStream.close();
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Simple accessor / mutator tests                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPrefixGetterSetter() {
        assertNull("Default prefix should be null", listener.getPrefix());

        String p = "[myPrefix] ";
        listener.setPrefix(p);
        assertEquals(p, listener.getPrefix());

        listener.setPrefix(null);
        assertNull(listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetterSetter() {
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE,
                listener.getRetrospective());

        long newVal = 1234L;
        listener.setRetrospective(newVal);
        assertEquals(newVal, listener.getRetrospective());

        // zero and negative values are accepted – they affect start() behaviour
        listener.setRetrospective(0L);
        assertEquals(0L, listener.getRetrospective());

        listener.setRetrospective(-10L);
        assertEquals(-10L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantGetterSetter() {
        // default is false
        assertFalse(listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Life‑cycle tests                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartSetsStartedFlag() {
        assertFalse(listener.isStarted());
        listener.start();
        assertTrue(listener.isStarted());

        // start again should keep the flag true and must not throw
        listener.start();
        assertTrue(listener.isStarted());
    }

    @Test
    public void testStopClearsStartedFlag() {
        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse(listener.isStarted());

        // calling stop again is harmless
        listener.stop();
        assertFalse(listener.isStarted());
    }

    @Test
    public void testStartWithZeroRetrospectiveDoesNotThrow() {
        listener.setRetrospective(0L);
        // No context is set – retrospectivePrint will simply return.
        // The purpose of the test is to ensure that start() handles the
        // zero‑threshold case without throwing an exception.
        listener.start();
        assertTrue(listener.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  addStatusEvent behaviour                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddStatusEventWhenNotStartedDoesNotPrint() {
        SimpleStatus status = new SimpleStatus("msg1", System.currentTimeMillis(),
                Status.INFO);
        listener.addStatusEvent(status);
        assertEquals("No output expected when listener is not started", 0, baos.size());
    }

    @Test
    public void testAddStatusEventWhenStartedPrintsMessage() {
        listener.start(); // enables printing
        SimpleStatus status = new SimpleStatus("hello world", System.currentTimeMillis(),
                Status.INFO);
        listener.addStatusEvent(status);

        String out = baos.toString();
        // The exact format is defined by StatusPrinter.buildStr().
        // We only assert that the original message appears in the output.
        assertTrue("Output should contain the status message",
                out.contains("hello world"));
    }

    @Test
    public void testAddStatusEventWithPrefix() {
        listener.setPrefix("[PREFIX] ");
        listener.start();

        SimpleStatus status = new SimpleStatus("prefixed message",
                System.currentTimeMillis(), Status.WARN);
        listener.addStatusEvent(status);

        String out = baos.toString();
        assertTrue("Output should start with the configured prefix",
                out.startsWith("[PREFIX] "));
        assertTrue("Output should contain the status message",
                out.contains("prefixed message"));
    }

    @Test
    public void testAddStatusEventMultipleCallsAccumulateOutput() {
        listener.start();
        SimpleStatus s1 = new SimpleStatus("first", System.currentTimeMillis(),
                Status.INFO);
        SimpleStatus s2 = new SimpleStatus("second", System.currentTimeMillis(),
                Status.ERROR);

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);

        String out = baos.toString();
        assertTrue(out.contains("first"));
        assertTrue(out.contains("second"));
        // Ensure that the two messages are printed sequentially (i.e. output length > single message)
        assertTrue("Both messages should be present", out.indexOf("first") < out.indexOf("second"));
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Edge‑case: retrospective threshold negative – start() must not
     *     fail and must not print (cannot observe directly without a Context,
     *     but the absence of an exception is verified).                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartWithNegativeRetrospectiveDoesNotThrow() {
        listener.setRetrospective(-100L);
        // No context – retrospectivePrint will return immediately.
        // The test ensures that the negative threshold does not cause
        // unexpected arithmetic issues.
        listener.start();
        assertTrue(listener.isStarted());
    }
}
