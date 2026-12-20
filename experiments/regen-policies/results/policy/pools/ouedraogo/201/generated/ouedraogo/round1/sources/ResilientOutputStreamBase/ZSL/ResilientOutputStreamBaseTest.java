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
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class ResilientOutputStreamBaseTest {

    /** Simple in‑memory StatusManager used for assertions. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override
        public void add(Status status) {
            list.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(list);
        }

        @Override
        public int getCount() {
            return list.size();
        }

        // The remaining methods are not needed for the tests.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal Context implementation – only the StatusManager part is required. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // The remaining methods are unused in the test suite – provide trivial implementations.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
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

    /** Simple RecoveryListener that records callback invocations. */
    static class RecordingRecoveryListener implements RecoveryListener {
        boolean newFailureCalled = false;
        IOException failureException = null;
        boolean recoveryOccurred = false;

        @Override public void newFailure(IOException e) {
            newFailureCalled = true;
            failureException = e;
        }

        @Override public void recoveryOccured() {
            recoveryOccurred = true;
        }

        void reset() {
            newFailureCalled = false;
            failureException = null;
            recoveryOccurred = false;
        }
    }

    /** OutputStream that always throws IOException on any write/flush. */
    static class FailingOutputStream extends OutputStream {
        private final IOException ex = new IOException("forced failure");

        @Override public void write(int b) throws IOException { throw ex; }
        @Override public void write(byte[] b, int off, int len) throws IOException { throw ex; }
        @Override public void flush() throws IOException { throw ex; }
        @Override public void close() throws IOException {}
    }

    /** Concrete subclass of ResilientOutputStreamBase used for testing. */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        private final ByteArrayOutputStream currentStream = new ByteArrayOutputStream();
        private final boolean forceOpenFailure;
        TestResilientOutputStreamBase(boolean forceOpenFailure) {
            this.forceOpenFailure = forceOpenFailure;
            // initialise the protected os field
            this.os = currentStream;
        }

        @Override
        String getDescription() {
            return "TestResilientOutputStream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            if (forceOpenFailure) {
                throw new IOException("openNewOutputStream forced failure");
            }
            // replace the internal stream with a fresh one
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            this.os = baos;
            return baos;
        }

        /** Helper to retrieve the data currently stored in the underlying stream. */
        byte[] getWrittenBytes() {
            if (os instanceof ByteArrayOutputStream) {
                return ((ByteArrayOutputStream) os).toByteArray();
            }
            return new byte[0];
        }
    }

    private SimpleContext context;
    private RecordingRecoveryListener listener;
    private TestResilientOutputStreamBase resilient;

    @Before
    public void setUp() {
        context = new SimpleContext();
        listener = new RecordingRecoveryListener();
        resilient = new TestResilientOutputStreamBase(false);
        resilient.setContext(context);
        resilient.addRecoveryListener(listener);
    }

    @After
    public void tearDown() throws IOException {
        resilient.close();
    }

    @Test
    public void testAddAndRemoveRecoveryListener() {
        RecordingRecoveryListener extra = new RecordingRecoveryListener();
        resilient.addRecoveryListener(extra);
        assertThat(resilient.recoveryListeners, hasSize(2));
        resilient.removeRecoveryListener(extra);
        assertThat(resilient.recoveryListeners, hasSize(1));
        assertSame(listener, resilient.recoveryListeners.get(0));
    }

    @Test
    public void testSuccessfulWriteByteArray() throws IOException {
        byte[] data = "hello".getBytes("UTF-8");
        resilient.write(data, 0, data.length);
        assertArrayEquals(data, resilient.getWrittenBytes());

        // No error status must have been recorded.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.isEmpty());
        // recoveryCoordinator should still be null.
        assertNull(getPrivateField(resilient, "recoveryCoordinator"));
    }

    @Test
    public void testSuccessfulWriteInt() throws IOException {
        resilient.write('A');
        assertArrayEquals(new byte[]{'A'}, resilient.getWrittenBytes());
    }

    @Test
    public void testWriteFailureTriggersPostIOFailureAndListener() throws IOException {
        // replace the internal stream with a failing one
        resilient.os = new FailingOutputStream();

        byte[] data = "boom".getBytes("UTF-8");
        resilient.write(data, 0, data.length); // exception is swallowed inside

        // Verify that listener was notified of the failure
        assertTrue(listener.newFailureCalled);
        assertNotNull(listener.failureException);
        assertEquals("forced failure", listener.failureException.getMessage());

        // Verify that an ErrorStatus was added
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasSize(1));
        assertThat(statuses.get(0), instanceOf(ErrorStatus.class));
        assertThat(statuses.get(0).getMessage(), containsString("IO failure while writing to"));
    }

    @Test
    public void testRecoveryAfterFailure() throws IOException {
        // 1) cause a failure first
        resilient.os = new FailingOutputStream();
        resilient.write(new byte[]{1,2,3}, 0, 3);
        assertTrue(listener.newFailureCalled);
        listener.reset();

        // 2) now write again – this should trigger attemptRecovery (isTooSoon is expected false)
        resilient.write(new byte[]{9,8,7}, 0, 3);

        // Verify that recoveryOccurred was called
        assertTrue(listener.recoveryOccurred);

        // Verify that a new stream received the data
        assertArrayEquals(new byte[]{9,8,7}, resilient.getWrittenBytes());

        // Verify that an InfoStatus about recovery was added
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        // we expect: 1) error from first failure, 2) info about attempting recovery,
        // 3) info about successful recovery
        assertThat(statuses, hasSize(greaterThanOrEqualTo(3)));
        boolean foundRecoveryInfo = false;
        for (Status s : statuses) {
            if (s instanceof InfoStatus && s.getMessage().contains("Recovered from IO failure")) {
                foundRecoveryInfo = true;
                break;
            }
        }
        assertTrue("Recovered info status should be present", foundRecoveryInfo);
    }

    @Test
    public void testAttemptRecoveryFailureWhenOpenFails() throws IOException {
        // Use a variant that forces openNewOutputStream to throw
        resilient = new TestResilientOutputStreamBase(true);
        resilient.setContext(context);
        resilient.addRecoveryListener(listener);

        // Cause initial failure
        resilient.os = new FailingOutputStream();
        resilient.write(new byte[]{0}, 0, 1);
        listener.reset();

        // Trigger recovery – openNewOutputStream will fail
        resilient.write(new byte[]{1}, 0, 1);

        // Listener should have been notified of the new failure, but not of recovery
        assertTrue(listener.newFailureCalled);
        assertFalse(listener.recoveryOccurred);

        // Verify that an ErrorStatus about failing to open was added
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean foundOpenError = false;
        for (Status s : statuses) {
            if (s instanceof ErrorStatus && s.getMessage().contains("Failed to open")) {
                foundOpenError = true;
                break;
            }
        }
        assertTrue("Error status for failed open should be present", foundOpenError);
    }

    @Test
    public void testAddStatusIfCountNotOverLimit() {
        // STATUS_COUNT_LIMIT = 8
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        for (int i = 0; i < limit; i++) {
            resilient.addStatusIfCountNotOverLimit(new InfoStatus("msg-" + i, resilient));
        }

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        // The limit status itself and the suppression message should be present
        assertEquals(limit + 1, statuses.size()); // last iteration adds the suppression info

        Status last = statuses.get(statuses.size() - 1);
        assertThat(last, instanceOf(InfoStatus.class));
        assertThat(last.getMessage(), containsString("Will supress future messages"));
    }

    @Test
    public void testAddStatusWithoutContextPrintsWarningOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ResilientOutputStreamBase noContextInstance = new TestResilientOutputStreamBase(false);
            // First call – should print warning
            noContextInstance.addStatus(new InfoStatus("first", noContextInstance));
            // Second call – should NOT print another warning
            noContextInstance.addStatus(new InfoStatus("second", noContextInstance));

            String out = baos.toString();
            // The warning message should appear exactly once
            int occurrences = out.split("LOGBACK: No context given").length - 1;
            assertEquals(1, occurrences);
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testFlushSuccessAndFailure() throws IOException {
        // Successful flush
        resilient.flush(); // no exception expected

        // Failure flush
        resilient.os = new FailingOutputStream();
        resilient.flush(); // exception is swallowed internally

        // After failure, an ErrorStatus must have been recorded
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasSize(1));
        assertThat(statuses.get(0), instanceOf(ErrorStatus.class));
        assertThat(statuses.get(0).getMessage(), containsString("IO failure while writing to"));
    }

    // -------------------------------------------------------------------------
    // Helper utilities
    // -------------------------------------------------------------------------

    /**
     * Reflectively obtain a private field value. Used only for test assertions.
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
