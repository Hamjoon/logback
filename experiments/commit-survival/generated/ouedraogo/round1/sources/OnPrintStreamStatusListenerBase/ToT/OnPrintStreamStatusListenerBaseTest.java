package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBaseTest {

    /** -----------------------------------------------------------------
     *  Helper concrete implementation of the abstract listener.
     * ----------------------------------------------------------------- */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream printStream;

        TestListener(PrintStream ps) {
            this.printStream = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    /** -----------------------------------------------------------------
     *  Very small concrete {@link Status} implementation – only the
     *  members used by the listener are provided.
     * ----------------------------------------------------------------- */
    private static class SimpleStatus implements Status {
        private final String message;
        private final long timestamp;

        SimpleStatus(String message, long timestamp) {
            this.message = message;
            this.timestamp = timestamp;
        }

        @Override public int getLevel() { return INFO; }
        @Override public int getEffectiveLevel() { return INFO; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        // the constants defined in the interface
        @Override public int INFO = 0;
        @Override public int WARN = 1;
        @Override public int ERROR = 2;
    }

    private ByteArrayOutputStream baos;
    private PrintStream ps;
    private TestListener listener;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        ps = new PrintStream(baos);
        listener = new TestListener(ps);
    }

    /** ---------------------------------------------------------------
     *  addStatusEvent – not started ⇒ nothing is printed.
     * --------------------------------------------------------------- */
    @Test
    public void addStatusEvent_notStarted_nothingPrinted() {
        SimpleStatus status = new SimpleStatus("msg", System.currentTimeMillis());
        listener.addStatusEvent(status);
        assertEquals("Listener must not print when not started", "", baos.toString());
    }

    /** ---------------------------------------------------------------
     *  addStatusEvent – started ⇒ message is printed.
     * --------------------------------------------------------------- */
    @Test
    public void addStatusEvent_started_messagePrinted() {
        listener.start(); // puts listener into started state
        SimpleStatus status = new SimpleStatus("hello world", System.currentTimeMillis());

        listener.addStatusEvent(status);

        // Build the expected string with the same utility used by the class
        StringBuilder expected = new StringBuilder();
        StatusPrinter.buildStr(expected, "", status);
        assertEquals(expected.toString(), baos.toString());
    }

    /** ---------------------------------------------------------------
     *  Prefix handling – the prefix must appear before the formatted status.
     * --------------------------------------------------------------- */
    @Test
    public void addStatusEvent_withPrefix_prefixAppearsInOutput() {
        listener.setPrefix("[TEST] ");
        listener.start();

        SimpleStatus status = new SimpleStatus("prefixed", System.currentTimeMillis());
        listener.addStatusEvent(status);

        StringBuilder expected = new StringBuilder();
        expected.append("[TEST] ");
        StatusPrinter.buildStr(expected, "", status);
        assertEquals(expected.toString(), baos.toString());
    }

    /** ---------------------------------------------------------------
     *  start() – sets the started flag.
     * --------------------------------------------------------------- */
    @Test
    public void start_setsStartedFlag() {
        assertFalse(listener.isStarted());
        listener.start();
        assertTrue("Listener must be started after start()", listener.isStarted());
    }

    /** ---------------------------------------------------------------
     *  start() – when retrospective threshold is zero, retrospectivePrint()
     *  is not invoked (no exception must be thrown even if context is null).
     * --------------------------------------------------------------- */
    @Test
    public void start_withZeroRetrospective_doesNotThrow() {
        listener.setRetrospective(0L);
        // No context is set – retrospectivePrint would NPE if it were called.
        listener.start();
        assertTrue(listener.isStarted());
    }

    /** ---------------------------------------------------------------
     *  stop() – clears the started flag.
     * --------------------------------------------------------------- */
    @Test
    public void stop_clearsStartedFlag() {
        listener.start();
        assertTrue(listener.isStarted());
        listener.stop();
        assertFalse("Listener must not be started after stop()", listener.isStarted());
    }

    /** ---------------------------------------------------------------
     *  get/setPrefix – simple getter / setter test.
     * --------------------------------------------------------------- */
    @Test
    public void prefixGetterSetter_workCorrectly() {
        assertNull(listener.getPrefix());
        listener.setPrefix("abc");
        assertEquals("abc", listener.getPrefix());
    }

    /** ---------------------------------------------------------------
     *  get/setRetrospective – simple getter / setter test.
     * --------------------------------------------------------------- */
    @Test
    public void retrospectiveGetterSetter_workCorrectly() {
        listener.setRetrospective(1234L);
        assertEquals(1234L, listener.getRetrospective());
    }

    /** ---------------------------------------------------------------
     *  get/setResetResistant – simple getter / setter test.
     * --------------------------------------------------------------- */
    @Test
    public void resetResistantGetterSetter_workCorrectly() {
        assertFalse(listener.isResetResistant());
        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());
    }

    /** ---------------------------------------------------------------
     *  Private method isElapsedTimeLongerThanThreshold – exercised via reflection.
     *  The method returns true when (now - timestamp) < retrospectiveThreshold.
     * --------------------------------------------------------------- */
    @Test
    public void isElapsedTimeLongerThanThreshold_logicIsCorrect() throws Exception {
        // set a known threshold
        listener.setRetrospective(500L); // 500 ms

        Method method = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        method.setAccessible(true);

        long now = 1000L;

        // case 1 : elapsed = 200 (< 500) → should return true
        long ts1 = 800L;
        boolean result1 = (boolean) method.invoke(listener, now, ts1);
        assertTrue("Elapsed time 200 < threshold 500 must return true", result1);

        // case 2 : elapsed = 600 (> 500) → should return false
        long ts2 = 400L;
        boolean result2 = (boolean) method.invoke(listener, now, ts2);
        assertFalse("Elapsed time 600 > threshold 500 must return false", result2);
    }
}
