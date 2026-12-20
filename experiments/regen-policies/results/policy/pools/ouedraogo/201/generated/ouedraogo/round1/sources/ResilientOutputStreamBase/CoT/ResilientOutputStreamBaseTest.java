/*
 * Public methods of ResilientOutputStreamBase:
 *
 *  void addRecoveryListener(RecoveryListener listener)
 *  void removeRecoveryListener(RecoveryListener listener)
 *  void write(byte[] b, int off, int len)
 *  void write(int b)
 *  void flush()
 *  void postIOFailure(IOException e)
 *  void close() throws IOException
 *  void addStatusIfCountNotOverLimit(Status s)            // package‑private
 *  void addStatus(Status status)
 *  Context getContext()
 *  void setContext(Context context)
 *
 * The test class below provides:
 *  - Basic functionality tests for each public method.
 *  - Edge‑case tests covering error handling, recovery attempts,
 *    status‑count limiting, and missing Context handling.
 *
 * Helper classes (TestContext, TestStatusManager, TestRecoveryListener,
 * TestResilientOutputStream, FailingOutputStream, TestRecoveryCoordinator)
 * are defined inside the test file to avoid using mocks or external library
 * implementations.
 */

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
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBaseTest {

    private TestResilientOutputStream resilientStream;
    private TestContext testContext;
    private TestStatusManager statusManager;
    private TestRecoveryListener listener;

    @Before
    public void setUp() {
        testContext = new TestContext();
        statusManager = new TestStatusManager();
        testContext.setStatusManager(statusManager);
        listener = new TestRecoveryListener();

        resilientStream = new TestResilientOutputStream();
        resilientStream.setContext(testContext);
        resilientStream.addRecoveryListener(listener);
    }

    @After
    public void tearDown() throws IOException {
        resilientStream.close();
    }

    // -----------------------------------------------------------------
    // Basic tests for public methods
    // -----------------------------------------------------------------

    @Test
    public void testAddAndRemoveRecoveryListener() {
        TestRecoveryListener another = new TestRecoveryListener();
        resilientStream.addRecoveryListener(another);
        assertTrue(resilientStream.getRecoveryListeners().contains(another));

        resilientStream.removeRecoveryListener(another);
        assertFalse(resilientStream.getRecoveryListeners().contains(another));
    }

    @Test
    public void testWriteByteArraySuccessful() throws IOException {
        byte[] data = "hello".getBytes();
        resilientStream.write(data, 0, data.length);
        assertArrayEquals(data, resilientStream.getUnderlyingByteArray());
        assertTrue(resilientStream.isPresumedClean());
        assertEquals(0, statusManager.getStatusCount()); // no error status added
    }

    @Test
    public void testWriteIntSuccessful() throws IOException {
        resilientStream.write('A');
        assertArrayEquals(new byte[]{'A'}, resilientStream.getUnderlyingByteArray());
    }

    @Test
    public void testFlushSuccessful() throws IOException {
        resilientStream.write('x');
        resilientStream.flush(); // should not throw
        // No extra verification needed – absence of exception means success
    }

    @Test
    public void testCloseClosesUnderlyingStream() throws IOException {
        resilientStream.write('z');
        resilientStream.close();
        // After close, writing should throw an IOException from the underlying stream
        try {
            resilientStream.write('a');
            fail("Expected IOException after close");
        } catch (IOException ignored) {
        }
    }

    @Test
    public void testGetAndSetContext() {
        Context newCtx = new TestContext();
        resilientStream.setContext(newCtx);
        assertSame(newCtx, resilientStream.getContext());
    }

    // -----------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -----------------------------------------------------------------

    @Test
    public void testPostIOFailureSetsErrorStateAndNotifiesListener() {
        IOException ex = new IOException("boom");
        resilientStream.postIOFailure(ex);

        assertFalse(resilientStream.isPresumedClean());
        assertNotNull(resilientStream.getRecoveryCoordinator());
        assertTrue(listener.newFailureCalled);
        assertEquals(1, statusManager.getStatusCount());

        Status recorded = statusManager.getLastStatus();
        assertTrue(recorded instanceof ErrorStatus);
        assertEquals("IO failure while writing to TestStream", recorded.getMessage());
        assertSame(ex, recorded.getThrowable());
    }

    @Test
    public void testWriteWhenInErrorStateDoesNotWriteAndAttemptsRecoveryIfTooSoonIsFalse() throws IOException {
        // Force error state
        resilientStream.postIOFailure(new IOException("first failure"));
        // Replace the default RecoveryCoordinator with a controllable one
        TestRecoveryCoordinator coord = new TestRecoveryCoordinator(false); // not too soon
        resilientStream.setRecoveryCoordinator(coord);

        // Underlying stream that would throw if written to
        FailingOutputStream failingOs = new FailingOutputStream();
        resilientStream.setOs(failingOs);

        // Attempt another write – should trigger recovery attempt, not write to failingOs
        resilientStream.write('X');

        // After recovery, the underlying stream should be a fresh ByteArrayOutputStream
        assertTrue(resilientStream.getOs() instanceof ByteArrayOutputStream);
        assertTrue(resilientStream.isPresumedClean());
        assertTrue(listener.recoveryOccurred);
    }

    @Test
    public void testWriteWhenInErrorStateAndTooSoonPreventsRecovery() throws IOException {
        // Force error state
        resilientStream.postIOFailure(new IOException("first failure"));
        TestRecoveryCoordinator coord = new TestRecoveryCoordinator(true); // too soon
        resilientStream.setRecoveryCoordinator(coord);

        // Use a failing stream to verify that write is ignored
        FailingOutputStream failingOs = new FailingOutputStream();
        resilientStream.setOs(failingOs);

        resilientStream.write('Y'); // should return without invoking recovery or write

        // No new underlying stream created, still the failing one
        assertSame(failingOs, resilientStream.getOs());
        assertFalse(resilientStream.isPresumedClean()); // still in error
        assertFalse(listener.recoveryOccurred);
    }

    @Test
    public void testStatusCountLimitSuppressesFurtherMessages() {
        // STATUS_COUNT_LIMIT = 8
        for (int i = 0; i < 10; i++) {
            resilientStream.postIOFailure(new IOException("failure " + i));
        }
        // Exactly 8 statuses should have been recorded (the 8th includes the suppress message)
        assertEquals(8, statusManager.getStatusCount());

        // The last recorded status must be the suppress‑future‑messages info status
        Status last = statusManager.getLastStatus();
        assertTrue(last instanceof InfoStatus);
        assertTrue(((InfoStatus) last).getMessage().contains("Will supress future messages"));
    }

    @Test
    public void testAddStatusWithNullContextPrintsWarningOnlyOnce() {
        // Create a fresh stream without a context
        TestResilientOutputStream noCtxStream = new TestResilientOutputStream();
        // Capture System.out
        java.io.ByteArrayOutputStream outCapture = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(outCapture));

        try {
            noCtxStream.addStatus(new InfoStatus("msg1", noCtxStream));
            noCtxStream.addStatus(new InfoStatus("msg2", noCtxStream));
        } finally {
            System.setOut(originalOut);
        }

        String console = outCapture.toString();
        assertTrue(console.contains("LOGBACK: No context given for"));
        // warning should appear only once
        assertEquals(1, console.split("LOGBACK: No context given for").length - 1);
    }

    // -----------------------------------------------------------------
    // Helper / stub implementations
    // -----------------------------------------------------------------

    // Minimal Context implementation that returns our TestStatusManager
    private static class TestContext implements Context {
        private StatusManager statusManager;

        void setStatusManager(StatusManager sm) {
            this.statusManager = sm;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    // Simple StatusManager that records added statuses for verification
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statuses.clear(); }
        @Override public java.util.List<StatusListener> getCopyOfStatusListenerList() { return null; }

        int getStatusCount() { return statuses.size(); }
        Status getLastStatus() { return statuses.isEmpty() ? null : statuses.get(statuses.size() - 1); }
    }

    // Simple RecoveryListener that records callbacks
    private static class TestRecoveryListener implements RecoveryListener {
        boolean newFailureCalled = false;
        boolean recoveryOccurred = false;

        @Override public void newFailure(IOException e) { newFailureCalled = true; }
        @Override public void recoveryOccured() { recoveryOccurred = true; }
    }

    // OutputStream that always throws IOException on any write/flush
    private static class FailingOutputStream extends OutputStream {
        @Override public void write(int b) throws IOException { throw new IOException("forced failure"); }
        @Override public void write(byte[] b, int off, int len) throws IOException { throw new IOException("forced failure"); }
        @Override public void flush() throws IOException { throw new IOException("forced failure"); }
    }

    // Subclass of ResilientOutputStreamBase exposing internal state for assertions
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final ByteArrayOutputStream initialOs = new ByteArrayOutputStream();

        TestResilientOutputStream() {
            this.os = initialOs;
        }

        @Override String getDescription() {
            return "TestStream";
        }

        @Override OutputStream openNewOutputStream() throws IOException {
            // For recovery we simply create a fresh ByteArrayOutputStream
            return new ByteArrayOutputStream();
        }

        // Helper accessors
        List<RecoveryListener> getRecoveryListeners() {
            return super.recoveryListeners;
        }

        RecoveryCoordinator getRecoveryCoordinator() {
            return super.recoveryCoordinator;
        }

        void setRecoveryCoordinator(RecoveryCoordinator rc) {
            super.recoveryCoordinator = rc;
        }

        boolean isPresumedClean() {
            return super.presumedClean;
        }

        OutputStream getOs() {
            return super.os;
        }

        void setOs(OutputStream newOs) {
            super.os = newOs;
        }

        byte[] getUnderlyingByteArray() {
            if (super.os instanceof ByteArrayOutputStream) {
                return ((ByteArrayOutputStream) super.os).toByteArray();
            }
            return new byte[0];
        }
    }

    // Subclass of RecoveryCoordinator allowing deterministic isTooSoon result
    private static class TestRecoveryCoordinator extends RecoveryCoordinator {
        private final boolean tooSoon;

        TestRecoveryCoordinator(boolean tooSoon) {
            this.tooSoon = tooSoon;
        }

        @Override public boolean isTooSoon() {
            return tooSoon;
        }
    }
}
