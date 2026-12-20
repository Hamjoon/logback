package ch.qos.logback.core.recovery;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Test suite for {@link ResilientOutputStreamBase}.
 *
 * The tests use tiny concrete implementations of the Logback interfaces
 * (Context, StatusManager, RecoveryListener, etc.) that are defined as
 * inner classes of this test file. No external mocking frameworks are used.
 */
public class ResilientOutputStreamBaseTest {

    /* -------------------------------------------------------------
     * Helper concrete classes
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that records added {@link Status} objects. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusManager} that just stores the statuses in a list. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** RecoveryListener that records which callbacks were invoked. */
    static class RecordingRecoveryListener implements RecoveryListener {
        final List<String> events = new ArrayList<>();

        @Override public void newFailure(IOException e) { events.add("newFailure:" + e.getMessage()); }
        @Override public void recoveryOccured() { events.add("recoveryOccured"); }
    }

    /** An {@link OutputStream} that throws {@link IOException} on every write operation. */
    static class FailingOutputStream extends OutputStream {
        private final IOException exceptionToThrow;

        FailingOutputStream(IOException exception) {
            this.exceptionToThrow = exception;
        }

        @Override public void write(int b) throws IOException { throw exceptionToThrow; }
        @Override public void write(byte[] b, int off, int len) throws IOException { throw exceptionToThrow; }
        @Override public void flush() throws IOException { throw exceptionToThrow; }
        @Override public void close() throws IOException { /* no‑op */ }
    }

    /** Concrete subclass of {@link ResilientOutputStreamBase} used for testing. */
    static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final ByteArrayOutputStream underlying = new ByteArrayOutputStream();
        private final String description;
        private final boolean failOnOpen; // if true, openNewOutputStream will throw

        TestResilientOutputStream(String description, boolean failOnOpen) {
            this.description = description;
            this.failOnOpen = failOnOpen;
            // initial underlying stream
            this.os = underlying;
        }

        @Override String getDescription() { return description; }

        @Override OutputStream openNewOutputStream() throws IOException {
            if (failOnOpen) {
                throw new IOException("forced open failure");
            }
            // reset underlying stream for each recovery attempt
            ByteArrayOutputStream newOs = new ByteArrayOutputStream();
            this.os = newOs;
            return newOs;
        }

        /** Helper to retrieve data written to the current underlying stream. */
        byte[] getCurrentBytes() {
            return ((ByteArrayOutputStream) this.os).toByteArray();
        }
    }

    /** Subclass of {@link RecoveryCoordinator} that lets us control the result of {@link #isTooSoon()}. */
    static class TestRecoveryCoordinator extends RecoveryCoordinator {
        private final boolean tooSoon;

        TestRecoveryCoordinator(boolean tooSoon) {
            this.tooSoon = tooSoon;
        }

        @Override public boolean isTooSoon() { return tooSoon; }
    }

    /* -------------------------------------------------------------
     * Test cases
     * ------------------------------------------------------------- */

    @Test
    public void testNormalWriteSucceeds() throws Exception {
        TestResilientOutputStream ros = new TestResilientOutputStream("normalWrite", false);
        SimpleContext ctx = new SimpleContext();
        ros.setContext(ctx);

        // write some data
        ros.write('A');
        ros.write(new byte[] { 'B', 'C', 'D' }, 0, 3);
        ros.flush();

        // verify underlying data
        assertArrayEquals(new byte[] { 'A', 'B', 'C', 'D' }, ros.getCurrentBytes());

        // no failure => no status should have been recorded
        assertEquals(0, ctx.getStatusManager().getCount());
        // recoveryCoordinator must still be null
        assertNull(getPrivateField(ros, "recoveryCoordinator"));
        // presumedClean stays true
        assertTrue((Boolean) getPrivateField(ros, "presumedClean"));
    }

    @Test
    public void testWriteFailureTriggersPostIOFailure() throws Exception {
        IOException failure = new IOException("simulated write failure");
        FailingOutputStream failingOs = new FailingOutputStream(failure);
        TestResilientOutputStream ros = new TestResilientOutputStream("writeFailure", false);
        // replace the good underlying stream with the failing one
        setPrivateField(ros, "os", failingOs);

        SimpleContext ctx = new SimpleContext();
        ros.setContext(ctx);
        RecordingRecoveryListener listener = new RecordingRecoveryListener();
        ros.addRecoveryListener(listener);

        // invoke a write that will fail
        ros.write('X');

        // Verify that postIOFailure was executed:
        //  - an ErrorStatus should have been added
        //  - presumedClean set to false
        //  - a RecoveryCoordinator should have been created
        //  - listener should have received newFailure
        assertFalse((Boolean) getPrivateField(ros, "presumedClean"));
        assertNotNull(getPrivateField(ros, "recoveryCoordinator"));
        assertEquals(1, listener.events.size());
        assertTrue(listener.events.get(0).startsWith("newFailure:simulated write failure"));

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("IO failure while writing to normalWrite", s.getMessage());
        assertSame(failure, s.getThrowable());
    }

    @Test
    public void testRecoveryIsAttemptedWhenNotTooSoon() throws Exception {
        // Step 1 – cause a failure to create the RecoveryCoordinator
        IOException failure = new IOException("first failure");
        FailingOutputStream failingOs = new FailingOutputStream(failure);
        TestResilientOutputStream ros = new TestResilientOutputStream("recoverable", false);
        setPrivateField(ros, "os", failingOs);

        SimpleContext ctx = new SimpleContext();
        ros.setContext(ctx);
        RecordingRecoveryListener listener = new RecordingRecoveryListener();
        ros.addRecoveryListener(listener);
        ros.write('Z'); // triggers postIOFailure

        // replace the internal RecoveryCoordinator with a deterministic one (isTooSoon == false)
        setPrivateField(ros, "recoveryCoordinator", new TestRecoveryCoordinator(false));

        // Step 2 – invoke another write while in error state; it should attempt recovery
        ros.write('Y');

        // After recovery attempt, the underlying stream should be a fresh ByteArrayOutputStream
        // and presumedClean must be true again.
        assertTrue((Boolean) getPrivateField(ros, "presumedClean"));
        assertNull(getPrivateField(ros, "recoveryCoordinator")); // cleared by postSuccessfulWrite()
        assertEquals(0, ros.getCurrentBytes().length); // no data written by the second write (it was ignored)

        // listener should have received a recoveryOccured event after successful recovery
        assertEquals(2, listener.events.size());
        assertTrue(listener.events.get(1).equals("recoveryOccured"));

        // Statuses: first an ErrorStatus, then an InfoStatus for the recovery attempt,
        // then an InfoStatus for "Recovered from IO failure ..."
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(3, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(1) instanceof InfoStatus);
        assertTrue(statuses.get(2) instanceof InfoStatus);
        assertEquals("Recovered from IO failure on recoverable", statuses.get(2).getMessage());
    }

    @Test
    public void testStatusCountLimitSuppressesFurtherMessages() throws Exception {
        TestResilientOutputStream ros = new TestResilientOutputStream("limitTest", false);
        SimpleContext ctx = new SimpleContext();
        ros.setContext(ctx);
        // use a failing OutputStream to force postIOFailure each time
        IOException failure = new IOException("forced");
        ros.os = new FailingOutputStream(failure);

        // invoke postIOFailure enough times to exceed the limit
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT; // 8
        for (int i = 0; i < limit + 2; i++) {
            ros.postIOFailure(new IOException("failure " + i));
        }

        // The status manager should contain exactly limit + 1 entries:
        // limit error statuses + one suppress‑info status.
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(limit + 1, statuses.size());

        // The last status must be the suppress‑info message.
        Status last = statuses.get(statuses.size() - 1);
        assertTrue(last instanceof InfoStatus);
        assertEquals("Will supress future messages regarding limitTest", last.getMessage());

        // Ensure that no status beyond the limit was added.
        // The 9th (index 8) call should have produced the suppress‑info; the 10th call adds nothing.
        // Verify that the 9th call still added its own ErrorStatus (the one at index 7).
        Status penultimate = statuses.get(limit - 1);
        assertTrue(penultimate instanceof ErrorStatus);
        assertEquals("IO failure while writing to limitTest", penultimate.getMessage());
    }

    @Test
    public void testAddStatusWhenContextIsNullPrintsWarningOnlyOnce() throws Exception {
        TestResilientOutputStream ros = new TestResilientOutputStream("noContext", false);
        // capture System.out
        ByteArrayOutputStream sysOut = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(sysOut));

        try {
            // call addStatus directly several times without setting a context
            ros.addStatus(new InfoStatus("msg1", ros));
            ros.addStatus(new InfoStatus("msg2", ros));
            ros.addStatus(new InfoStatus("msg3", ros));
        } finally {
            System.setOut(originalOut);
        }

        String output = sysOut.toString();
        // The warning should appear only once.
        String expected = "LOGBACK: No context given for " + ros;
        int occurrences = output.split(expected, -1).length - 1;
        assertEquals(1, occurrences);
    }

    /* -------------------------------------------------------------
     * Reflection helpers (used to access private fields)
     * ------------------------------------------------------------- */

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
