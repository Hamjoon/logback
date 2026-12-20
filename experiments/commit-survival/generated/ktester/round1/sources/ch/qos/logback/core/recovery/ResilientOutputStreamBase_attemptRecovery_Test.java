package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_attemptRecovery_Test {

    @Mock
    OutputStream // the stream that will be closed during recovery
    oldOs;

    @Mock
    OutputStream // the stream that will be opened on successful recovery
    newOs;

//     TestResilientOutputStreamBase subject;

    /**
     * Functional interface that mirrors {@link Supplier} but allows the
     * {@code get()} method to throw {@link IOException}. This enables the
     * test code to simulate failures when opening a new stream.
     */
    @FunctionalInterface
    private interface IOSupplier {

        OutputStream get() throws IOException;
    }

    /**
     * Functional interface that mirrors {@link Supplier} but allows the
     * {@code get()} method to throw {@link IOException}. This enables the
     * test code to simulate failures when opening a new stream.
     */
    @FunctionalInterface
//     private interface IOSupplier {

        OutputStream get() throws IOException;
    }

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * used only for testing {@code attemptRecovery()}.
     *
     * It captures added {@link Status} objects in a list and respects the
     * {@link ResilientOutputStreamBase#STATUS_COUNT_LIMIT} when adding them.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        /**
         * Functional interface that mirrors {@link Supplier} but allows the
         * {@code get()} method to throw {@link IOException}. This enables the
         * test code to simulate failures when opening a new stream.
         */
        @FunctionalInterface
        private interface IOSupplier {

            OutputStream get() throws IOException;
        }

        // Supplier that decides what {@code openNewOutputStream()} returns.
        private IOSupplier openSupplier = () -> null;

        // Captured statuses – mimics a simple StatusManager.
        private final List<Status> captured = new ArrayList<>();

        void setOpenSupplier(IOSupplier supplier) {
            this.openSupplier = supplier;
        }

        List<Status> getCapturedStatuses() {
            return captured;
        }

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            return openSupplier.get();
        }

        @Override
        void addStatusIfCountNotOverLimit(Status s) {
            // Respect the static limit defined in the base class.
            if (captured.size() < ResilientOutputStreamBase.STATUS_COUNT_LIMIT) {
                captured.add(s);
            }
        }

        // -----------------------------------------------------------------
        // Stub implementations of the remaining abstract / concrete methods.
        // -----------------------------------------------------------------
        @Override
        public void addRecoveryListener(RecoveryListener listener) {
        }

        @Override
        public void addStatus(Status status) {
        }

        @Override
        public void close() throws IOException {
            if (os != null) {
                // delegated to the mock (or real) stream
                os.close();
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void postIOFailure(IOException e) {
        }

        @Override
        public void removeRecoveryListener(RecoveryListener listener) {
        }

        @Override
        public void setContext(Context context) {
        }

        @Override
        public void write(byte[] b, int off, int len) {
        }

        @Override
        public void write(int b) {
        }
    }

    /**
     * Functional interface that mirrors {@link Supplier} but allows the
     * {@code get()} method to throw {@link IOException}. This enables the
     * test code to simulate failures when opening a new stream.
     */
    @FunctionalInterface
//     private interface IOSupplier {

        OutputStream get() throws IOException;
    }

    /**
     * Functional interface that mirrors {@link Supplier} but allows the
     * {@code get()} method to throw {@link IOException}. This enables the
     * test code to simulate failures when opening a new stream.
     */
    @FunctionalInterface
//     private interface IOSupplier {

        OutputStream get() throws IOException;
    }

    /**
     * Functional interface that mirrors {@link Supplier} but allows the
     * {@code get()} method to throw {@link IOException}. This enables the
     * test code to simulate failures when opening a new stream.
     */
    @FunctionalInterface
//     private interface IOSupplier {

        OutputStream get() throws IOException;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        subject = new TestResilientOutputStreamBase();
        // inject the mocked “old” stream that the base class will try to close
        subject.os = oldOs;
        // start in an error state to make attemptRecovery() reachable
        subject.presumedClean = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep tests independent
        reset(oldOs, newOs);
    }

    @Test
    void attemptRecovery_successfulOpen_addsInfoStatus_andResetsState() throws IOException {
        // GIVEN – openNewOutputStream() will succeed and return newOs
        subject.setOpenSupplier(() -> newOs);
        // WHEN
        subject.attemptRecovery();
        // THEN – the old stream is closed
        verify(oldOs, times(1)).close();
        // AND – an InfoStatus is added (first status)
        List<Status> statuses = subject.getCapturedStatuses();
        assertEquals(1, statuses.size(), "Exactly one status should have been added");
        assertTrue(statuses.get(0) instanceof InfoStatus, "The added status should be an InfoStatus");
        // AND – the new stream is stored and the object is marked clean
        assertSame(newOs, subject.os, "The newly opened stream should be stored in 'os'");
        assertTrue(subject.presumedClean, "presumedClean must be true after successful recovery");
    }

    @Test
    void attemptRecovery_failingOpen_addsInfoAndErrorStatus_andKeepsPresumedDirty() throws Exception {
        // GIVEN – openNewOutputStream() will throw an IOException
        subject.setOpenSupplier(() -> {
            throw new IOException("simulated failure");
        });
        // WHEN
        subject.attemptRecovery();
        // THEN – the old stream is still closed
        verify(oldOs, times(1)).close();
        // AND – two statuses are added: InfoStatus followed by ErrorStatus
        List<Status> statuses = subject.getCapturedStatuses();
        assertEquals(2, statuses.size(), "Two statuses should have been added (info + error)");
        assertTrue(statuses.get(0) instanceof InfoStatus, "First status should be an InfoStatus");
        assertTrue(statuses.get(1) instanceof ErrorStatus, "Second status should be an ErrorStatus");
        // AND – the output stream is not replaced (remains null) and the object stays dirty
        assertNull(subject.os, "When opening fails, 'os' should remain null");
        assertFalse(subject.presumedClean, "presumedClean must stay false after a failed recovery");
    }

    @Test
    void attemptRecovery_closeThrowsIOException_openSucceeds() throws IOException {
        // GIVEN – close() throws IOException (which should be ignored)
        doThrow(new IOException("close failure")).when(oldOs).close();
        subject.setOpenSupplier(() -> newOs);
        // WHEN
        subject.attemptRecovery();
        // THEN – close() was invoked and the exception was swallowed
        verify(oldOs, times(1)).close();
        // AND – only an InfoStatus is recorded
        List<Status> statuses = subject.getCapturedStatuses();
        assertEquals(1, statuses.size(), "Only the InfoStatus should be added");
        assertTrue(statuses.get(0) instanceof InfoStatus, "InfoStatus expected");
        // AND – the new stream is stored and presumedClean becomes true
        assertSame(newOs, subject.os, "New stream should be stored after successful reopen");
        assertTrue(subject.presumedClean, "presumedClean must be true after successful recovery");
    }

    @Test
    void attemptRecovery_closeSucceeds_openThrowsIOException() throws Exception {
        // GIVEN – close() succeeds, but opening fails
        subject.setOpenSupplier(() -> {
            throw new IOException("open failure");
        });
        // WHEN
        subject.attemptRecovery();
        // THEN – close() was called once
        verify(oldOs, times(1)).close();
        // AND – both InfoStatus and ErrorStatus are added
        List<Status> statuses = subject.getCapturedStatuses();
        assertEquals(2, statuses.size(), "Info + Error statuses expected");
        assertTrue(statuses.get(0) instanceof InfoStatus, "First status should be InfoStatus");
        assertTrue(statuses.get(1) instanceof ErrorStatus, "Second status should be ErrorStatus");
        // AND – os remains null and presumedClean stays false
        assertNull(subject.os, "os should stay null when open fails");
        assertFalse(subject.presumedClean, "presumedClean must remain false after failed recovery");
    }

    @Test
    void attemptRecovery_bothCloseAndOpenThrowIOException() throws Exception {
        // GIVEN – close() throws IOException and open also throws IOException
        doThrow(new IOException("close failure")).when(oldOs).close();
        subject.setOpenSupplier(() -> {
            throw new IOException("open failure");
        });
        // WHEN
        subject.attemptRecovery();
        // THEN – close() was attempted
        verify(oldOs, times(1)).close();
        // AND – InfoStatus and ErrorStatus are recorded (error reflects the open failure)
        List<Status> statuses = subject.getCapturedStatuses();
        assertEquals(2, statuses.size(), "Two statuses should be added despite both failures");
        assertTrue(statuses.get(0) instanceof InfoStatus, "First status must be InfoStatus");
        assertTrue(statuses.get(1) instanceof ErrorStatus, "Second status must be ErrorStatus");
        // AND – os stays null and presumedClean remains false
        assertNull(subject.os, "os should remain null after both operations fail");
        assertFalse(subject.presumedClean, "presumedClean must stay false");
    }

    @Test
    void attemptRecovery_statusCountLimitReached_noNewStatusAdded() throws IOException {
        // GIVEN – pre‑populate the captured list up to the limit
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        for (int i = 0; i < limit; i++) {
            subject.addStatusIfCountNotOverLimit(new InfoStatus("pre‑filled " + i, subject));
        }
        assertEquals(limit, subject.getCapturedStatuses().size(), "Pre‑condition: captured status list should be at the limit");
        // WHEN – recovery succeeds
        subject.setOpenSupplier(() -> newOs);
        subject.attemptRecovery();
        // THEN – no additional status is added
        assertEquals(limit, subject.getCapturedStatuses().size(), "No extra status should be added when limit is reached");
        // AND – the stream is still opened and presumedClean becomes true
        assertSame(newOs, subject.os, "New stream should still be stored");
        assertTrue(subject.presumedClean, "presumedClean must be true after successful recovery");
    }

    @Test
    void attemptRecovery_presumedCleanFalse_beforeRecovery_openSucceeds() throws IOException {
        // GIVEN – presumedClean is false (set in @BeforeEach) and open succeeds
        subject.setOpenSupplier(() -> newOs);
        // WHEN
        subject.attemptRecovery();
        // THEN – presumedClean becomes true
        assertTrue(subject.presumedClean, "presumedClean should be true after successful reopen");
        assertSame(newOs, subject.os, "os should be the newly opened stream");
        List<Status> statuses = subject.getCapturedStatuses();
        assertEquals(1, statuses.size(), "Only an InfoStatus should be added");
        assertTrue(statuses.get(0) instanceof InfoStatus);
    }

    @Test
    void attemptRecovery_presumedCleanFalse_beforeRecovery_openFails() throws Exception {
        // GIVEN – open fails
        subject.setOpenSupplier(() -> {
            throw new IOException("open failure");
        });
        // WHEN
        subject.attemptRecovery();
        // THEN – presumedClean stays false
        assertFalse(subject.presumedClean, "presumedClean must stay false after failed recovery");
        assertNull(subject.os, "os should remain null");
        List<Status> statuses = subject.getCapturedStatuses();
        assertEquals(2, statuses.size(), "Info and Error statuses should be recorded");
        assertTrue(statuses.get(0) instanceof InfoStatus);
        assertTrue(statuses.get(1) instanceof ErrorStatus);
    }

    @Test
    void attemptRecovery_closeThrowsUncheckedRuntimeException_propagates() throws Exception {
        // GIVEN – close() throws a RuntimeException (e.g., NullPointerException)
        doThrow(new RuntimeException("runtime failure")).when(oldOs).close();
        // WHEN / THEN – the unchecked exception propagates out of attemptRecovery()
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> subject.attemptRecovery(), "RuntimeException from close() should not be caught");
        assertEquals("runtime failure", thrown.getMessage());
        // AND – no status should have been added because the method exited early
        assertTrue(subject.getCapturedStatuses().isEmpty(), "No statuses should be recorded when a RuntimeException aborts recovery");
        // AND – the internal state must be unchanged
        assertSame(oldOs, subject.os, "os field should remain unchanged");
        assertFalse(subject.presumedClean, "presumedClean should stay false");
    }
}