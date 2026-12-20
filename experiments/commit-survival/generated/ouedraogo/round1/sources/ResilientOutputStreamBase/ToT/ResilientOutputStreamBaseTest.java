package ch.qos.logback.core.recovery;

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
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBaseTest {

    /**
     * Simple concrete implementation of {@link ResilientOutputStreamBase} used for testing.
     * It records every {@link Status} that would be sent to the {@link StatusManager}
     * so that the tests can make assertions on the internal behaviour without needing a real
     * Logback {@link Context}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        private final List<Status> recordedStatuses = new ArrayList<>();
        private OutputStream delegate;

        TestResilientOutputStream(OutputStream initial) {
            this.delegate = initial;
            this.os = initial;
        }

        @Override
        String getDescription() {
            return "TestResilientOutputStream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // In normal recovery we create a fresh ByteArrayOutputStream
            this.delegate = new ByteArrayOutputStream();
            this.os = this.delegate;
            return this.delegate;
        }

        @Override
        public void addStatus(Status status) {
            // Instead of sending the status to a real Context we just keep it locally.
            recordedStatuses.add(status);
        }

        List<Status> getRecordedStatuses() {
            return recordedStatuses;
        }

        OutputStream getDelegate() {
            return delegate;
        }
    }

    /**
     * Simple {@link RecoveryListener} implementation that records the callbacks it receives.
     */
    private static class RecordingRecoveryListener implements RecoveryListener {
        int newFailureCount = 0;
        int recoveryOccurredCount = 0;
        IOException lastException = null;

        @Override
        public void newFailure(IOException e) {
            newFailureCount++;
            lastException = e;
        }

        @Override
        public void recoveryOccured() {
            recoveryOccurredCount++;
        }
    }

    /**
     * An {@link OutputStream} that always throws an {@link IOException} when a write is attempted.
     */
    private static class FailingOutputStream extends OutputStream {
        final IOException exception = new IOException("forced failure");

        @Override
        public void write(int b) throws IOException {
            throw exception;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            throw exception;
        }
    }

    @Test
    public void testWriteSuccessResetsErrorState() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestResilientOutputStream ros = new TestResilientOutputStream(baos);

        // no error state initially
        assertTrue(ros.presumedClean);
        assertNull(ros.recoveryCoordinator);

        // perform a successful write
        ros.write(new byte[]{'a', 'b', 'c'}, 0, 3);
        ros.flush();

        assertArrayEquals(new byte[]{'a', 'b', 'c'}, baos.toByteArray());

        // after a successful write the stream must be in a clean state
        assertTrue(ros.presumedClean);
        assertNull(ros.recoveryCoordinator);
    }

    @Test
    public void testWriteIOExceptionTriggersFailureAndNotifiesListener() throws IOException {
        FailingOutputStream failing = new FailingOutputStream();
        TestResilientOutputStream ros = new TestResilientOutputStream(failing);
        RecordingRecoveryListener listener = new RecordingRecoveryListener();

        ros.addRecoveryListener(listener);

        // cause an IO failure
        ros.write(0x42);

        // the stream should now be in error state
        assertFalse(ros.presumedClean);
        assertNotNull(ros.recoveryCoordinator);
        assertEquals(1, listener.newFailureCount);
        assertSame(failing.exception, listener.lastException);
    }

    @Test
    public void testRecoveryListenerIsNotifiedOnSuccessfulRecovery() throws IOException {
        // Step 1 – cause a failure
        FailingOutputStream failing = new FailingOutputStream();
        TestResilientOutputStream ros = new TestResilientOutputStream(failing);
        RecordingRecoveryListener listener = new RecordingRecoveryListener();
        ros.addRecoveryListener(listener);
        ros.write(0x55); // triggers failure

        assertEquals(1, listener.newFailureCount);
        assertEquals(0, listener.recoveryOccurredCount);

        // Step 2 – attempt recovery (the test class is in the same package, so we can call it)
        ros.attemptRecovery();

        // After a successful recovery the listener must be notified
        assertEquals(1, listener.recoveryOccurredCount);
        assertTrue(ros.presumedClean);
        assertNull(ros.recoveryCoordinator);
    }

    @Test
    public void testAttemptRecoveryWhenOpeningNewStreamFailsAddsErrorStatus() throws IOException {
        // Create a subclass that throws on openNewOutputStream()
        TestResilientOutputStream ros = new TestResilientOutputStream(new FailingOutputStream()) {
            @Override
            OutputStream openNewOutputStream() throws IOException {
                throw new IOException("cannot open new stream");
            }
        };
        RecordingRecoveryListener listener = new RecordingRecoveryListener();
        ros.addRecoveryListener(listener);

        // cause initial failure
        ros.write(0x01);
        assertEquals(1, listener.newFailureCount);
        assertNotNull(ros.recoveryCoordinator);

        // now attempt recovery – it will fail to open a new stream
        ros.attemptRecovery();

        // The failure should be recorded as an ErrorStatus
        List<Status> statuses = ros.getRecordedStatuses();
        boolean foundError = statuses.stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to open"));
        assertTrue("Expected an ErrorStatus about failing to open a new stream", foundError);
        // recoveryCoordinator should still be present because recovery did not succeed
        assertNotNull(ros.recoveryCoordinator);
    }

    @Test
    public void testAddAndRemoveRecoveryListener() {
        TestResilientOutputStream ros = new TestResilientOutputStream(new ByteArrayOutputStream());
        RecordingRecoveryListener listener = new RecordingRecoveryListener();

        ros.addRecoveryListener(listener);
        assertEquals(1, ros.recoveryListeners.size());

        ros.removeRecoveryListener(listener);
        assertEquals(0, ros.recoveryListeners.size());
    }

    @Test
    public void testAddStatusIfCountNotOverLimitSupressesAfterLimit() {
        TestResilientOutputStream ros = new TestResilientOutputStream(new ByteArrayOutputStream());

        // Feed STATUS_COUNT_LIMIT + 2 status objects
        int totalCalls = ResilientOutputStreamBase.STATUS_COUNT_LIMIT + 2;
        for (int i = 0; i < totalCalls; i++) {
            ros.addStatusIfCountNotOverLimit(new InfoStatus("msg-" + i, ros));
        }

        // According to the implementation:
        // - For counts 1 .. (limit-1) we get exactly one status per call.
        // - At count == limit we get the status + the suppression info status.
        // - After that no more statuses are added.
        // Therefore we expect limit + 1 statuses recorded.
        List<Status> recorded = ros.getRecordedStatuses();
        assertEquals(ResilientOutputStreamBase.STATUS_COUNT_LIMIT + 1, recorded.size());

        // The last recorded status must be the suppression message
        Status last = recorded.get(recorded.size() - 1);
        assertTrue(last instanceof InfoStatus);
        assertTrue(last.getMessage().contains("Will supress future messages"));
    }

    @Test
    public void testFlushBehavesLikeWrite() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestResilientOutputStream ros = new TestResilientOutputStream(baos);

        // Normal flush should succeed and keep the stream clean
        ros.flush();
        assertTrue(ros.presumedClean);
        assertNull(ros.recoveryCoordinator);

        // Replace the underlying stream with a failing one and call flush
        ros.os = new FailingOutputStream();
        ros.flush();

        // Flush should have recorded a failure
        assertFalse(ros.presumedClean);
        assertNotNull(ros.recoveryCoordinator);
    }
}
