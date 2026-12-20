package ch.qos.logback.core.recovery;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ResilientOutputStreamBase}.
 *
 * The tests use only the public API that appears in the source code
 * (or in the signatures supplied in the prompt).  No external mocking
 * frameworks are used – concrete test doubles are implemented inside
 * the test class.
 */
public class ResilientOutputStreamBaseTest {

    /* -------------------------------------------------------------
     *  Helper test doubles
     * ------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added statuses. */
    static class TestStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statuses.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(); }
    }

    /** Minimal {@link Context} that only supplies a {@link StatusManager}. */
    static class TestContext implements Context {
        private final TestStatusManager sm = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // --- the remaining methods are not needed for the tests and are
        //     implemented as no‑ops or simple stubs -------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link RecoveryListener} that records callback invocations. */
    static class RecordingRecoveryListener implements RecoveryListener {
        int newFailureCalls = 0;
        int recoveryOccurredCalls = 0;
        IOException lastException = null;

        @Override public void newFailure(IOException e) {
            newFailureCalls++;
            lastException = e;
        }

        @Override public void recoveryOccured() {
            recoveryOccurredCalls++;
        }
    }

    /** OutputStream that always throws an {@link IOException}. */
    static class FailingOutputStream extends OutputStream {
        private final IOException failure = new IOException("forced failure");

        @Override public void write(int b) throws IOException { throw failure; }
        @Override public void write(byte[] b, int off, int len) throws IOException { throw failure; }
        @Override public void flush() throws IOException { throw failure; }
        @Override public void close() throws IOException {}
    }

    /** Concrete subclass of {@link ResilientOutputStreamBase} used for testing. */
    static class TestResilientOS extends ResilientOutputStreamBase {
        private final OutputStream initial;
        private final OutputStream recovery;
        private final String description;

        TestResilientOS(OutputStream initial, OutputStream recovery, String description) {
            this.initial = initial;
            this.recovery = recovery;
            this.description = description;
            this.os = initial;
        }

        @Override String getDescription() {
            return description;
        }

        @Override OutputStream openNewOutputStream() throws IOException {
            // Simulate opening a fresh stream after a failure.
            if (recovery == null) {
                throw new IOException("recovery stream unavailable");
            }
            this.os = recovery;
            return recovery;
        }
    }

    /* -------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------- */

    @Test
    public void testSuccessfulWriteAndFlush() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestResilientOS ros = new TestResilientOS(baos, null, "test-success");
        ros.setContext(new TestContext());

        // write a single byte and a byte array
        ros.write('A');
        ros.write(new byte[] { 'B', 'C', 'D' }, 0, 3);
        ros.flush();

        assertArrayEquals(new byte[] { 'A', 'B', 'C', 'D' }, baos.toByteArray());

        // no error statuses should have been recorded
        TestStatusManager sm = (TestStatusManager) ros.getContext().getStatusManager();
        assertTrue(sm.statuses.isEmpty());
    }

    @Test
    public void testWriteFailureTriggersIOFailureAndListenerNotification() throws Exception {
        FailingOutputStream failing = new FailingOutputStream();
        RecordingRecoveryListener listener = new RecordingRecoveryListener();

        TestResilientOS ros = new TestResilientOS(failing, null, "test-failure");
        ros.addRecoveryListener(listener);
        ros.setContext(new TestContext());

        // first write should fail and invoke postIOFailure
        ros.write('X');

        // verify that the listener received a failure callback
        assertEquals(1, listener.newFailureCalls);
        assertNotNull(listener.lastException);
        assertEquals("forced failure", listener.lastException.getMessage());

        // verify that an ErrorStatus has been added
        TestStatusManager sm = (TestStatusManager) ros.getContext().getStatusManager();
        assertEquals(1, sm.statuses.size());
        assertTrue(sm.statuses.get(0) instanceof ErrorStatus);
        assertEquals("IO failure while writing to test-failure", sm.statuses.get(0).getMessage());
    }

    @Test
    public void testRecoveryAfterFailure() throws Exception {
        // First stream fails, second stream succeeds
        FailingOutputStream failing = new FailingOutputStream();
        ByteArrayOutputStream recovery = new ByteArrayOutputStream();

        RecordingRecoveryListener listener = new RecordingRecoveryListener();
        TestResilientOS ros = new TestResilientOS(failing, recovery, "test-recover");
        ros.addRecoveryListener(listener);
        ros.setContext(new TestContext());

        // induce failure
        ros.write('Z');

        // At this point recoveryCoordinator is not null and presumedClean == false
        // Second write should trigger recovery (isTooSoon() is false for a freshly constructed coordinator)
        ros.write('Y');

        // Verify that recovery occurred
        assertEquals(1, listener.recoveryOccurredCalls);
        // The recovery stream should now contain the second byte only (first write failed)
        assertArrayEquals(new byte[] { 'Y' }, recovery.toByteArray());

        // Verify that an InfoStatus about recovery was added
        TestStatusManager sm = (TestStatusManager) ros.getContext().getStatusManager();
        boolean foundInfo = sm.statuses.stream()
                .anyMatch(s -> s instanceof InfoStatus &&
                        s.getMessage().contains("Recovered from IO failure"));
        assertTrue("InfoStatus about recovery should be present", foundInfo);
    }

    @Test
    public void testAddStatusWhenContextIsMissing() {
        // Capture System.out
        java.io.ByteArrayOutputStream outCapture = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(outCapture));

        try {
            TestResilientOS ros = new TestResilientOS(new ByteArrayOutputStream(), null, "no-context");
            // No context is set; first call should emit a warning.
            ros.addStatus(new InfoStatus("msg", ros));
            String console = outCapture.toString().trim();
            assertTrue(console.contains("LOGBACK: No context given for"));
            // Second call must NOT emit another warning.
            outCapture.reset();
            ros.addStatus(new InfoStatus("msg2", ros));
            assertEquals("", outCapture.toString().trim());
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testStatusCountLimitSuppression() {
        TestResilientOS ros = new TestResilientOS(new ByteArrayOutputStream(), null, "limit-test");
        TestContext ctx = new TestContext();
        ros.setContext(ctx);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();

        // STATUS_COUNT_LIMIT = 2 * 4 = 8
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;

        // Add exactly limit statuses via the protected helper (via reflection)
        for (int i = 0; i < limit; i++) {
            ros.addStatusIfCountNotOverLimit(new InfoStatus("msg-" + i, ros));
        }

        // The limit status (the 8th) should have triggered the suppression message.
        assertEquals(limit + 1, sm.getCount()); // 8 original + 1 suppression notice

        // The last added status must be the suppression notice.
        Status last = sm.getCopyOfStatusList().get(sm.getCount() - 1);
        assertTrue(last instanceof InfoStatus);
        assertTrue(last.getMessage().contains("Will supress future messages regarding limit-test"));

        // Adding further statuses must not increase the count.
        ros.addStatusIfCountNotOverLimit(new InfoStatus("extra", ros));
        assertEquals(limit + 1, sm.getCount());
    }

    @Test
    public void testGetSetContext() {
        TestResilientOS ros = new TestResilientOS(new ByteArrayOutputStream(), null, "context-test");
        assertNull(ros.getContext());

        TestContext ctx = new TestContext();
        ros.setContext(ctx);
        assertSame(ctx, ros.getContext());
    }
}
