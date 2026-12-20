package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OnPrintStreamStatusListenerBase}.
 *
 * <p>The tests use a concrete test implementation of the abstract class that
 * simply returns a {@link PrintStream} backed by a {@link ByteArrayOutputStream}
 * so that the printed output can be inspected.</p>
 *
 * <p>Simple stub implementations of {@link Context}, {@link StatusManager} and
 * {@link Status} are provided inside the test class – they are lightweight
 * and contain only the behaviour required by the class under test.</p>
 */
public class OnPrintStreamStatusListenerBaseTest {

    /* -------------------------------------------------------------
     *  Helper / stub classes
     * ------------------------------------------------------------- */

    /**
     * Minimal {@link Status} implementation used only for testing.
     */
    private static class TestStatus implements Status {
        private final long timestamp;
        private final String message;
        private final int level;

        TestStatus(long timestamp, String message, int level) {
            this.timestamp = timestamp;
            this.message = message;
            this.level = level;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return new ArrayList<Status>().iterator(); }

        // Constants defined by the interface (values are irrelevant for the tests)
        @Override public int INFO = 0;
        @Override public int WARN = 1;
        @Override public int ERROR = 2;
    }

    /**
     * Minimal {@link StatusManager} implementation that keeps a mutable list
     * of {@link Status} objects.
     */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        void add(Status s) {
            list.add(s);
        }

        @Override public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(list);
        }

        // The real StatusManager interface contains many other methods,
        // but they are not needed for the current tests.
    }

    /**
     * Minimal {@link Context} implementation that returns our stub
     * {@link StatusManager}.  The real {@code Context} class is part of
     * Logback; for the purpose of these tests we only need the ability to
     * supply a {@code StatusManager}.
     */
    private static class TestContext extends Context {
        private final TestStatusManager sm = new TestStatusManager();

        TestStatusManager getTestStatusManager() {
            return sm;
        }

        @Override public StatusManager getStatusManager() {
            return sm;
        }
    }

    /**
     * Concrete test listener that supplies a {@link PrintStream}
     * backed by a {@link ByteArrayOutputStream}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private final PrintStream ps = new PrintStream(baos, true);

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }

        /** Returns the data that has been printed so far as a String. */
        String getPrinted() {
            return baos.toString();
        }
    }

    /* -------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------- */

    @Test
    public void addStatusEvent_notStarted_nothingPrinted() {
        TestListener listener = new TestListener();
        // listener is NOT started
        listener.addStatusEvent(new TestStatus(System.currentTimeMillis(),
                "Should not appear", 0));
        assertEquals("No output expected when listener is not started",
                "", listener.getPrinted());
    }

    @Test
    public void addStatusEvent_started_messagePrinted() {
        TestListener listener = new TestListener();
        listener.start(); // sets isStarted = true
        String msg = "Hello world";
        listener.addStatusEvent(new TestStatus(System.currentTimeMillis(),
                msg, 0));
        String out = listener.getPrinted();
        assertTrue("Output should contain the status message",
                out.contains(msg));
    }

    @Test
    public void start_triggersRetrospectivePrintOnlyRecentStatuses() {
        TestListener listener = new TestListener();

        // create a context with two statuses: one recent, one old
        TestContext ctx = new TestContext();
        long now = System.currentTimeMillis();

        // recent status (age 100 ms, within default retrospective 300 ms)
        TestStatus recent = new TestStatus(now - 100, "recent", 0);
        // old status (age 500 ms, outside default retrospective)
        TestStatus old = new TestStatus(now - 500, "old", 0);

        ctx.getTestStatusManager().add(recent);
        ctx.getTestStatusManager().add(old);

        listener.setContext(ctx);
        listener.start(); // should invoke retrospectivePrint()

        String out = listener.getPrinted();
        assertTrue("Recent status must be printed", out.contains("recent"));
        assertFalse("Old status must NOT be printed", out.contains("old"));
    }

    @Test
    public void start_withZeroRetrospective_noRetrospectivePrint() {
        TestListener listener = new TestListener();

        TestContext ctx = new TestContext();
        long now = System.currentTimeMillis();
        TestStatus recent = new TestStatus(now - 50, "should not appear", 0);
        ctx.getTestStatusManager().add(recent);

        listener.setContext(ctx);
        listener.setRetrospective(0L); // disable retrospective printing
        listener.start();

        assertEquals("No output expected when retrospective threshold is zero",
                "", listener.getPrinted());
    }

    @Test
    public void prefix_isAppliedToPrintedMessage() {
        TestListener listener = new TestListener();
        String prefix = "PREFIX: ";
        listener.setPrefix(prefix);
        listener.start();

        String msg = "message with prefix";
        listener.addStatusEvent(new TestStatus(System.currentTimeMillis(),
                msg, 0));

        String out = listener.getPrinted();
        assertTrue("Output must start with the configured prefix",
                out.startsWith(prefix));
        assertTrue("Output must contain the original message",
                out.contains(msg));
    }

    @Test
    public void getterSetterRetrospective_workCorrectly() {
        TestListener listener = new TestListener();
        long newThreshold = 1234L;
        listener.setRetrospective(newThreshold);
        assertEquals("Getter should return the value set by setter",
                newThreshold, listener.getRetrospective());
    }

    @Test
    public void getterSetterPrefix_workCorrectly() {
        TestListener listener = new TestListener();
        String p = "myPrefix";
        listener.setPrefix(p);
        assertEquals("Getter should return the value set by setter",
                p, listener.getPrefix());
    }

    @Test
    public void resetResistantFlag_behaviour() {
        TestListener listener = new TestListener();
        assertFalse("Default resetResistant flag must be false",
                listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag should be true after being set", listener.isResetResistant());
    }

    @Test
    public void stop_resetsStartedFlag() {
        TestListener listener = new TestListener();
        listener.start();
        assertTrue("Listener must be started after start()", listener.isStarted());
        listener.stop();
        assertFalse("Listener must not be started after stop()", listener.isStarted());
    }

    /**
     * Helper that verifies the private {@code isElapsedTimeLongerThanThreshold}
     * logic indirectly via {@code retrospectivePrint}.  The method returns
     * {@code true} when {@code now - timestamp < retrospectiveThresold}.
     */
    @Test
    public void elapsedTimeLogic_isLessThanThreshold() throws Exception {
        TestListener listener = new TestListener();
        // set a very small threshold (e.g., 10 ms)
        listener.setRetrospective(10L);

        TestContext ctx = new TestContext();
        long now = System.currentTimeMillis();

        // status whose age is 5 ms -> should be printed
        TestStatus within = new TestStatus(now - 5, "within", 0);
        // status whose age is 20 ms -> should NOT be printed
        TestStatus outside = new TestStatus(now - 20, "outside", 0);

        ctx.getTestStatusManager().add(within);
        ctx.getTestStatusManager().add(outside);

        listener.setContext(ctx);
        listener.start();

        String out = listener.getPrinted();
        assertTrue("Status within threshold must be printed", out.contains("within"));
        assertFalse("Status outside threshold must NOT be printed", out.contains("outside"));
    }
}
