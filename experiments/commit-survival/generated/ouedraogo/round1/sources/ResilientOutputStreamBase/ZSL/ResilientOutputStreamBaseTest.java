package ch.qos.logback.core.recovery;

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
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.concurrent.*;

public class ResilientOutputStreamBaseTest {

    /* -------------------------------------------------------------
     * Minimal concrete implementations required for testing
     * ------------------------------------------------------------- */

    /** Simple {@link StatusManager} that records added statuses. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        @Override
        public boolean add(StatusListener listener) {
            return false;
        }

        @Override
        public void remove(StatusListener listener) {
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Simple {@link Context} that only provides a {@link StatusManager}. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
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

    /** Simple {@link RecoveryListener} that records invocations. */
    static class RecordingRecoveryListener implements RecoveryListener {
        private final List<String> events = new ArrayList<>();
        private IOException lastException;

        @Override
        public void newFailure(IOException e) {
            events.add("newFailure");
            lastException = e;
        }

        @Override
        public void recoveryOccured() {
            events.add("recoveryOccured");
        }

        public List<String> getEvents() {
            return events;
        }

        public IOException getLastException() {
            return lastException;
        }
    }

    /** OutputStream that can be instructed to fail on write/flush/close. */
    static class FlakyOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean failOnWrite = false;
        private boolean failOnFlush = false;
        private boolean failOnClose = false;

        public void setFailOnWrite(boolean fail) { this.failOnWrite = fail; }
        public void setFailOnFlush(boolean fail) { this.failOnFlush = fail; }
        public void setFailOnClose(boolean fail) { this.failOnClose = fail; }

        public byte[] toByteArray() { return delegate.toByteArray(); }

        @Override
        public void write(int b) throws IOException {
            if (failOnWrite) throw new IOException("forced write failure");
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (failOnWrite) throw new IOException("forced write failure");
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            if (failOnFlush) throw new IOException("forced flush failure");
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            if (failOnClose) throw new IOException("forced close failure");
            delegate.close();
        }
    }

    /** Concrete subclass of {@link ResilientOutputStreamBase} used for testing. */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        private final String description;
        /** The stream that will be used initially (may be flaky). */
        private OutputStream initialStream;
        /** The stream that will be returned by openNewOutputStream after a recovery attempt. */
        private OutputStream recoveryStream;

        public TestResilientOutputStreamBase(String description,
                                             OutputStream initialStream,
                                             OutputStream recoveryStream) {
            this.description = description;
            this.initialStream = initialStream;
            this.recoveryStream = recoveryStream;
            this.os = initialStream;
        }

        /** Allows tests to replace the stream that openNewOutputStream will return. */
        public void setRecoveryStream(OutputStream recoveryStream) {
            this.recoveryStream = recoveryStream;
        }

        @Override
        String getDescription() {
            return description;
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            if (recoveryStream == null) {
                throw new IOException("No recovery stream configured");
            }
            // simulate opening a new stream – we also replace the field 'os' here
            this.os = recoveryStream;
            return recoveryStream;
        }
    }

    /* -------------------------------------------------------------
     * Helper methods for assertions
     * ------------------------------------------------------------- */

    private SimpleContext createContext() {
        return new SimpleContext();
    }

    private SimpleStatusManager getStatusManager(ResilientOutputStreamBase ros) {
        Context ctx = ros.getContext();
        assertNotNull("Context must be set before accessing StatusManager", ctx);
        return (SimpleStatusManager) ctx.getStatusManager();
    }

    /* -------------------------------------------------------------
     * Test cases
     * ------------------------------------------------------------- */

    @Test
    public void testSuccessfulWriteByteArray() throws Exception {
        FlakyOutputStream goodStream = new FlakyOutputStream();
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase(
                "good-output", goodStream, null);
        ros.setContext(createContext());

        byte[] data = "hello".getBytes();
        ros.write(data, 0, data.length);

        assertArrayEquals(data, goodStream.toByteArray());

        // No recovery has happened, therefore no status should be recorded
        SimpleStatusManager sm = getStatusManager(ros);
        assertEquals(0, sm.getCount());
    }

    @Test
    public void testWriteFailureTriggersPostIOFailureAndListenerNotification() throws Exception {
        FlakyOutputStream flaky = new FlakyOutputStream();
        flaky.setFailOnWrite(true);

        RecordingRecoveryListener listener = new RecordingRecoveryListener();

        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase(
                "flaky-output", flaky, null);
        ros.setContext(createContext());
        ros.addRecoveryListener(listener);

        // This write will fail and cause postIOFailure to be invoked
        ros.write(0x42);

        // Verify listener was notified
        assertThat(listener.getEvents(), Matchers.contains("newFailure"));

        // Verify an ErrorStatus was added
        SimpleStatusManager sm = getStatusManager(ros);
        List<Status> statuses = sm.getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("IO failure"));
    }

    @Test
    public void testRecoveryAttemptAfterFailure_andSubsequentSuccessfulWrite() throws Exception {
        // Step 1 – create a flaky stream that fails on write
        FlakyOutputStream flaky = new FlakyOutputStream();
        flaky.setFailOnWrite(true);

        // Step 2 – create a good stream that will be returned after recovery
        FlakyOutputStream good = new FlakyOutputStream();

        RecordingRecoveryListener listener = new RecordingRecoveryListener();

        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase(
                "recoverable-output", flaky, good);
        ros.setContext(createContext());
        ros.addRecoveryListener(listener);

        // First write -> failure, postIOFailure
        ros.write(0x55);
        assertThat(listener.getEvents(), Matchers.contains("newFailure"));
        SimpleStatusManager sm = getStatusManager(ros);
        assertEquals(1, sm.getCount()); // the error status

        // At this point the object is in error state (presumedClean = false)

        // Second write -> should trigger recovery attempt (because isTooSoon() is false)
        ros.write(0x66);

        // After recovery attempt, the internal stream should be the good one
        assertSame(good, ros.os);

        // The recovery attempt adds an INFO status about attempting recovery
        List<Status> afterRecovery = sm.getCopyOfStatusList();
        assertTrue(afterRecovery.stream()
                .anyMatch(s -> s instanceof InfoStatus &&
                        s.getMessage().contains("Attempting to recover")));

        // No recoveryOccured event yet because we haven't performed a successful write
        assertFalse(listener.getEvents().contains("recoveryOccured"));

        // Third write -> now writes to the good stream and should clear error state
        byte[] payload = "ok".getBytes();
        ros.write(payload, 0, payload.length);
        assertArrayEquals(payload, good.toByteArray());

        // After successful write, a recoveryInfo status should be emitted and listener notified
        List<Status> finalStatuses = sm.getCopyOfStatusList();
        assertTrue(finalStatuses.stream()
                .anyMatch(s -> s instanceof InfoStatus &&
                        s.getMessage().contains("Recovered from IO failure")));

        assertTrue(listener.getEvents().contains("recoveryOccured"));
    }

    @Test
    public void testAddAndRemoveRecoveryListener() throws Exception {
        FlakyOutputStream flaky = new FlakyOutputStream();
        flaky.setFailOnWrite(true);
        RecordingRecoveryListener listener1 = new RecordingRecoveryListener();
        RecordingRecoveryListener listener2 = new RecordingRecoveryListener();

        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase(
                "listener-test", flaky, null);
        ros.setContext(createContext());

        ros.addRecoveryListener(listener1);
        ros.addRecoveryListener(listener2);
        ros.removeRecoveryListener(listener1); // remove first listener

        ros.write(0x01); // cause failure

        // Only listener2 should have been notified
        assertTrue(listener1.getEvents().isEmpty());
        assertThat(listener2.getEvents(), Matchers.contains("newFailure"));
    }

    @Test
    public void testAddStatusWhenNoContextPrintsWarningOnlyOnce() {
        // Capture System.out
        java.io.ByteArrayOutputStream outCapture = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(outCapture));

        try {
            FlakyOutputStream good = new FlakyOutputStream();
            TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase(
                    "no-context", good, null);
            // No context is set deliberately
            ros.addStatus(new InfoStatus("test message", ros));
            ros.addStatus(new InfoStatus("second message", ros));

            String output = outCapture.toString();
            // The warning should appear only once
            int occurrences = output.split("LOGBACK: No context given").length - 1;
            assertEquals(1, occurrences);
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testStatusCountLimitSuppression() throws Exception {
        // Use a stream that always fails to generate many error statuses
        FlakyOutputStream flaky = new FlakyOutputStream();
        flaky.setFailOnWrite(true);
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase(
                "limit-test", flaky, null);
        ros.setContext(createContext());

        // Generate STATUS_COUNT_LIMIT + 2 failures
        int totalAttempts = ResilientOutputStreamBase.STATUS_COUNT_LIMIT + 2;
        for (int i = 0; i < totalAttempts; i++) {
            ros.write(0x00);
        }

        SimpleStatusManager sm = getStatusManager(ros);
        List<Status> statuses = sm.getCopyOfStatusList();

        // The number of recorded statuses should be STATUS_COUNT_LIMIT + 1
        // (the extra one is the suppression info message)
        assertEquals(ResilientOutputStreamBase.STATUS_COUNT_LIMIT + 1, statuses.size());

        // The last status must be the suppression notice
        Status last = statuses.get(statuses.size() - 1);
        assertTrue(last instanceof InfoStatus);
        assertTrue(last.getMessage().contains("Will supress future messages"));
    }

    @Test
    public void testFlushSuccessAndFailure() throws Exception {
        // Successful flush
        FlakyOutputStream good = new FlakyOutputStream();
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase(
                "flush-success", good, null);
        ros.setContext(createContext());

        ros.flush(); // should succeed silently
        SimpleStatusManager sm = getStatusManager(ros);
        assertEquals(0, sm.getCount());

        // Failure on flush
        FlakyOutputStream bad = new FlakyOutputStream();
        bad.setFailOnFlush(true);
        ros = new TestResilientOutputStreamBase(
                "flush-fail", bad, null);
        ros.setContext(createContext());

        ros.flush(); // should trigger postIOFailure
        sm = getStatusManager(ros);
        assertEquals(1, sm.getCount());
        assertTrue(sm.getCopyOfStatusList().get(0) instanceof ErrorStatus);
        assertTrue(sm.getCopyOfStatusList().get(0).getMessage().contains("IO failure"));
    }
}
