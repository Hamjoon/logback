package ch.qos.logback.core.status;
import ch.qos.logback.core.spi.ContextAware;


import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link OnPrintStreamStatusListenerBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behaviour for {@code prefix}, {@code retrospectiveThresold}
 *       and {@code resetResistant}.</li>
 *   <li>Lifecycle methods {@code start()}, {@code stop()}, {@code isStarted()}.</li>
 *   <li>Correct handling of {@code addStatusEvent(Status)} when the listener is
 *       started or not started.</li>
 *   <li>Internal elapsed‑time check used by the retrospective printing logic
 *       (accessed via reflection).</li>
 * </ul>
 *
 * A minimal concrete subclass {@code TestListener} is provided so that the
 * abstract {@code getPrintStream()} method can be exercised.  A tiny
 * implementation of {@link Status} – {@code SimpleStatus} – supplies the
 * information required by {@link StatusPrinter#buildStr(StringBuilder, String, Status)}.
 */
public class OnPrintStreamStatusListenerBaseTest {

    /**
     * Concrete listener used for the tests.  It writes to a {@link ByteArrayOutputStream}
     * that can be inspected after each operation.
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
     * Very small {@link Status} implementation – just enough for the printer.
     */
    private static class SimpleStatus implements Status {
        private final long timestamp;
        private final String message;
        private final int level;

        SimpleStatus(long timestamp, String message, int level) {
            this.timestamp = timestamp;
            this.message = message;
            this.level = level;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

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

    /* --------------------------------------------------------------- */
    /*  Basic getter / setter tests                                      */
    /* --------------------------------------------------------------- */

    @Test
    public void testPrefixGetterSetter() {
        TestListener listener = new TestListener(System.out);
        assertNull("Default prefix must be null", listener.getPrefix());

        String pref = "[TEST] ";
        listener.setPrefix(pref);
        assertEquals("Prefix getter should return the value set via setter", pref, listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetterSetter() {
        TestListener listener = new TestListener(System.out);
        assertEquals("Default retrospective threshold should be the constant defined in the class",
                OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE,
                listener.getRetrospective());

        long newThreshold = 1234L;
        listener.setRetrospective(newThreshold);
        assertEquals("Getter must reflect the value set by the setter", newThreshold, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        TestListener listener = new TestListener(System.out);
        assertFalse("Default reset‑resistant flag must be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag must be true after calling setResetResistant(true)", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Flag must be false after calling setResetResistant(false)", listener.isResetResistant());
    }

    /* --------------------------------------------------------------- */
    /*  Lifecycle tests                                                 */
    /* --------------------------------------------------------------- */

    @Test
    public void testStartSetsStartedFlagAndDoesNotThrowWhenContextIsNull() {
        // No context is ever set – start() must handle a null context gracefully.
        TestListener listener = new TestListener(System.out);
        listener.setRetrospective(200L); // any positive value triggers retrospectivePrint()
        listener.start();                // should not throw NPE
        assertTrue("Listener must report started after start()", listener.isStarted());
    }

    @Test
    public void testStopClearsStartedFlag() {
        TestListener listener = new TestListener(System.out);
        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse("Listener must report not started after stop()", listener.isStarted());
    }

    /* --------------------------------------------------------------- */
    /*  addStatusEvent tests                                            */
    /* --------------------------------------------------------------- */

    @Test
    public void testAddStatusEventWhenNotStartedProducesNoOutput() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        // listener is NOT started
        SimpleStatus status = new SimpleStatus(System.currentTimeMillis(), "msg", Status.INFO);
        listener.addStatusEvent(status);

        assertEquals("When the listener is not started, nothing should be printed",
                0, baos.size());
    }

    @Test
    public void testAddStatusEventWhenStartedPrintsMessageWithPrefix() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));

        listener.setPrefix("[PREFIX] ");
        listener.start(); // now isStarted == true

        SimpleStatus status = new SimpleStatus(System.currentTimeMillis(), "Hello world", Status.INFO);
        listener.addStatusEvent(status);

        String output = baos.toString();
        assertTrue("Output must contain the configured prefix", output.contains("[PREFIX] "));
        assertTrue("Output must contain the status message", output.contains("Hello world"));
    }

    /* --------------------------------------------------------------- */
    /*  Private method isElapsedTimeLongerThanThreshold test via reflection */
    /* --------------------------------------------------------------- */

    @Test
    public void testIsElapsedTimeLongerThanThresholdLogic() throws Exception {
        TestListener listener = new TestListener(System.out);
        // make the threshold easy to reason about
        listener.setRetrospective(500L);

        // Access the private method
        Method m = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        m.setAccessible(true);

        long now = System.currentTimeMillis();

        // Case 1: timestamp only 100 ms ago -> elapsed = 100 < 500 -> method returns true
        boolean result1 = (boolean) m.invoke(listener, now, now - 100);
        assertTrue("Elapsed time smaller than threshold should return true", result1);

        // Case 2: timestamp 600 ms ago -> elapsed = 600 > 500 -> method returns false
        boolean result2 = (boolean) m.invoke(listener, now, now - 600);
        assertFalse("Elapsed time larger than threshold should return false", result2);
    }

    /* --------------------------------------------------------------- */
    /*  Retrospective printing is exercised indirectly via start().       */
    /*  The test ensures that when a context is supplied, only statuses */
    /*  newer than the threshold are printed.                           */
    /* --------------------------------------------------------------- */

    @Test
    public void testStartRetrospectivePrintHonorsThreshold() {
        // ---- set‑up a fake context with a status manager that returns two statuses ----
        class FakeStatusManager implements StatusManager {
            private final List<Status> statuses;

            FakeStatusManager(List<Status> statuses) {
                this.statuses = statuses;
            }

            // The only method used by OnPrintStreamStatusListenerBase is getCopyOfStatusList()
            public List<Status> getCopyOfStatusList() {
                return statuses;
            }
        }

        class FakeContext implements Context {
            private final StatusManager sm = new FakeStatusManager(
                    List.of(
                            new SimpleStatus(System.currentTimeMillis() - 100, "new", Status.INFO),
                            new SimpleStatus(System.currentTimeMillis() - 1000, "old", Status.INFO)
                    )
            );

            @Override public StatusManager getStatusManager() { return sm; }

            // The remaining Context methods are not used by the code under test.
            @Override public void setName(String name) {}
            @Override public String getName() { return null; }
            @Override public void setObject(String key, Object value) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public Object getObject(String key, Object defaultValue) { return null; }
            @Override public void addListener(ContextAware listener) {}
            @Override public void removeListener(ContextAware listener) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg, Throwable ex, long timestamp) {}
            @Override public void addError(String msg, Throwable ex, long timestamp) {}
            @Override public void addWarn(String msg, Throwable ex, long timestamp) {}
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestListener listener = new TestListener(new PrintStream(baos));
        listener.setContext(new FakeContext());

        // Set a threshold that will include only the status that is 100 ms old
        listener.setRetrospective(300);
        listener.start(); // triggers retrospectivePrint()

        String output = baos.toString();
        assertTrue("Output must contain the recent status", output.contains("new"));
        assertFalse("Output must NOT contain the old status", output.contains("old"));
    }
}
