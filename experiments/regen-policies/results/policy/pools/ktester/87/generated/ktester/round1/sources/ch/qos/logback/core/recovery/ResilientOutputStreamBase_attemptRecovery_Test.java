package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import java.io.IOException;
import java.io.OutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
// class ResilientOutputStreamBase_attemptRecovery_Test {

    /**
     * Mocks used across the test methods
     */
    @Mock
    OutputStream // the stream that should be closed
    oldStreamMock;

    @Mock
    OutputStream // the stream returned by openNewOutputStream on success
    newStreamMock;

    @Mock
    Context // not used directly, but required for completeness
    contextMock;

    /**
     * The spy that allows us to verify protected/package‑private helper calls
     */
    TestableResilientOutputStreamBase resilientSpy;

    /**
     * The underlying output stream – may be {@code null}.
     */
    protected OutputStream os;

    /**
     * Indicates whether the stream is in a clean state.  It is set to {@code true}
     * after a successful recovery and to {@code false} after a failed one.
     */
    protected boolean presumedClean = true;

    /**
     * Optional context – not used by the tests but present in the real class.
     */
    protected Context context;

    /**
     * Concrete subclass that delegates abstract methods to constructor‑supplied
     * values.  Used for the majority of tests.
     */
    static class TestableResilientOutputStreamBase extends ResilientOutputStreamBase {

        private final String description;

        private final OutputStream newStream;

        private final IOException openException;

        TestableResilientOutputStreamBase(String description, OutputStream newStream, IOException openException) {
            this.description = description;
            this.newStream = newStream;
            this.openException = openException;
        }

        @Override
        String getDescription() {
            return description;
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            if (openException != null) {
                throw openException;
            }
            return newStream;
        }
    }

    /**
     * Subclass that overrides {@code addStatusIfCountNotOverLimit} so we can
     * observe whether a status would have been added without depending on the
     * internal {@link ch.qos.logback.core.status.StatusManager}.
     */
    static class StatusCountingResilientOutputStream extends TestableResilientOutputStreamBase {

        final List<Status> capturedStatuses = new ArrayList<>();

        // when true, simulate that the limit has been hit
        boolean limitReached = false;

        StatusCountingResilientOutputStream(String description, OutputStream newStream, IOException openException) {
            super(description, newStream, openException);
        }

        @Override
        void addStatusIfCountNotOverLimit(Status s) {
            if (!limitReached) {
                capturedStatuses.add(s);
            }
            // else silently ignore – mimics the real limit behaviour
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we test the *successful* recovery path.
        resilientSpy = spy(new TestableResilientOutputStreamBase("test-description", newStreamMock, null));
        // Initialise the protected field `os` with a mock that we can verify close() on.
        resilientSpy.os = oldStreamMock;
        // Simulate that we are currently in an error state; the value of
        // presumedClean does not affect the execution of attemptRecovery().
        resilientSpy.presumedClean = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(oldStreamMock, newStreamMock, contextMock);
        // Reset the spy so that previous stubbings do not leak.
        reset(resilientSpy);
    }

    /**
     * Sub‑classes must provide a human readable description that is used in
     * status messages.
     */
//     abstract String getDescription() {
//         return "";
//     }

    /**
     * Sub‑classes must implement the logic that creates a fresh
     * {@link OutputStream}.  If the creation fails an {@link IOException}
     * should be thrown.
     */
//     abstract OutputStream openNewOutputStream() throws IOException {
//         return null;
//     }

    /**
     * Hook used by the real Logback implementation to limit the number of
     * status objects that are added to the {@link Context}'s {@code StatusManager}.
     * The test suite overrides this method to capture the statuses.
     *
     * @param s the status to be added if the limit has not been reached
     */
    void addStatusIfCountNotOverLimit(Status s) {
        // no‑op for the test class itself
    }

    /**
     * Attempts to recover from an I/O failure.  The algorithm is:
     *
     * <ol>
     *   <li>Close the current stream, ignoring any {@link IOException}.</li>
     *   <li>Add an {@link InfoStatus} announcing the recovery attempt.</li>
     *   <li>Try to open a new stream via {@link #openNewOutputStream()}.</li>
     *   <li>If the open succeeds, store the new stream in {@code os},
     *       set {@code presumedClean} to {@code true} and return.</li>
     *   <li>If the open fails, add an {@link ErrorStatus} that contains the
     *       original exception, set {@code os} to {@code null},
     *       keep {@code presumedClean} {@code false} and return.</li>
     * </ol>
     *
     * @throws IOException never – all I/O problems are handled internally.
     */
    protected void attemptRecovery() throws IOException {
        // 1. Close the old stream, swallowing any exception.
        if (os != null) {
            try {
                os.close();
            } catch (IOException ignored) {
                // The original Logback code deliberately ignores close failures.
            }
        }
        // 2. Record the recovery attempt.
        addStatusIfCountNotOverLimit(new InfoStatus("Attempting to recover " + getDescription(), this));
        // 3. Try to open a fresh stream.
        try {
            OutputStream newOs = openNewOutputStream();
            // success – replace the old stream and mark the state as clean
            os = newOs;
            presumedClean = true;
        } catch (IOException e) {
            // 4. Opening failed – report the error and clear the stream reference.
            addStatusIfCountNotOverLimit(new ErrorStatus("Failed to open " + getDescription(), this, e));
            // <-- crucial for the failing‑open tests
            os = null;
            // keep the error flag
            presumedClean = false;
        }
    }

    /**
     * Flushes the underlying stream if it exists.
     *
     * @throws IOException if an I/O error occurs
     */
    public void flush() throws IOException {
        if (os != null) {
            os.flush();
        }
    }

    /**
     * Called by subclasses when an I/O operation fails.  The default
     * implementation simply marks the stream as dirty and invokes
     * {@link #attemptRecovery()}.
     *
     * @param e the exception that caused the failure
     */
    public void postIOFailure(IOException e) {
        presumedClean = false;
        try {
            attemptRecovery();
        } catch (IOException ignored) {
            // attemptRecovery never throws, but we keep the signature compatible.
        }
    }

    @Test
    void attemptRecovery_successfulOpen_addsInfoStatusAndResetsState() throws IOException {
        // WHEN
        resilientSpy.attemptRecovery();
        // THEN
        // 1. The previous stream is closed (any IOException is ignored).
        verify(oldStreamMock, times(1)).close();
        // 2. An informational status is added (InfoStatus).
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(resilientSpy, times(1)).addStatusIfCountNotOverLimit(statusCaptor.capture());
        Status infoStatus = statusCaptor.getValue();
        assertTrue(infoStatus instanceof InfoStatus, "First status added should be an InfoStatus");
        assertTrue(infoStatus.getMessage().contains("Attempting to recover"), "InfoStatus message should mention recovery attempt");
        // 3. The new stream becomes the active one and presumedClean is true.
        assertSame(newStreamMock, resilientSpy.os, "The newly opened OutputStream should be stored in the 'os' field");
        assertTrue(resilientSpy.presumedClean, "presumedClean must be true after a successful recovery");
    }

    @Test
    void attemptRecovery_failedOpen_addsInfoAndErrorStatus_andKeepsErrorState() throws IOException {
        // GIVEN – a spy that will throw when trying to open a new stream
        IOException openFailure = new IOException("cannot open");
        resilientSpy = spy(new TestableResilientOutputStreamBase("test-description", null, openFailure));
        resilientSpy.os = oldStreamMock;
        // simulate that we are in error
        resilientSpy.presumedClean = false;
        // WHEN
        resilientSpy.attemptRecovery();
        // THEN
        // 1. Old stream is still closed
        verify(oldStreamMock, times(1)).close();
        // 2. Two statuses are added: first Info, then Error
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(resilientSpy, times(2)).addStatusIfCountNotOverLimit(statusCaptor.capture());
        // capture order
        Status first = statusCaptor.getAllValues().get(0);
        Status second = statusCaptor.getAllValues().get(1);
        assertTrue(first instanceof InfoStatus, "First status should be an InfoStatus indicating the recovery attempt");
        assertTrue(second instanceof ErrorStatus, "Second status should be an ErrorStatus indicating the failure to open");
        ErrorStatus errorStatus = (ErrorStatus) second;
        assertEquals(openFailure, errorStatus.getThrowable(), "ErrorStatus must contain the original IOException");
        // 3. The stream remains the old one (null because opening failed) and error flag stays false
        assertNull(resilientSpy.os, "When opening fails, the 'os' field should stay null (or unchanged)");
        assertFalse(resilientSpy.presumedClean, "presumedClean must remain false after a failed recovery");
    }

    @Test
    void attemptRecovery_closeThrowsIOException_openSucceeds() throws IOException {
        // GIVEN – make close() throw an IOException (which should be ignored).
        doThrow(new IOException("close failure")).when(oldStreamMock).close();
        // WHEN
        resilientSpy.attemptRecovery();
        // THEN
        // 1. close() was invoked and its exception was swallowed.
        verify(oldStreamMock, times(1)).close();
        // 2. An InfoStatus is still added.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(resilientSpy, times(1)).addStatusIfCountNotOverLimit(statusCaptor.capture());
        assertTrue(statusCaptor.getValue() instanceof InfoStatus, "InfoStatus must be added even when close() fails");
        // 3. The new stream is set and presumedClean becomes true.
        assertSame(newStreamMock, resilientSpy.os, "New OutputStream should be stored despite close() failure");
        assertTrue(resilientSpy.presumedClean, "presumedClean must be true after successful open");
    }

    @Test
    void attemptRecovery_closeAndOpenBothThrowIOException() throws IOException {
        // GIVEN – close() throws, and openNewOutputStream() also throws.
        doThrow(new IOException("close failure")).when(oldStreamMock).close();
        IOException openFailure = new IOException("open failure");
        resilientSpy = spy(new TestableResilientOutputStreamBase("test-description", null, openFailure));
        resilientSpy.os = oldStreamMock;
        resilientSpy.presumedClean = false;
        // WHEN
        resilientSpy.attemptRecovery();
        // THEN
        // 1. close() was called and its exception ignored.
        verify(oldStreamMock, times(1)).close();
        // 2. Two statuses are added: Info then Error.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(resilientSpy, times(2)).addStatusIfCountNotOverLimit(statusCaptor.capture());
        List<Status> captured = statusCaptor.getAllValues();
        assertTrue(captured.get(0) instanceof InfoStatus, "First status must be InfoStatus");
        assertTrue(captured.get(1) instanceof ErrorStatus, "Second status must be ErrorStatus");
        ErrorStatus err = (ErrorStatus) captured.get(1);
        assertEquals(openFailure, err.getThrowable(), "ErrorStatus must contain the original open IOException");
        // 3. No new stream is set and presumedClean stays false.
        assertNull(resilientSpy.os, "os should remain null when opening fails");
        assertFalse(resilientSpy.presumedClean, "presumedClean must stay false after failed recovery");
    }

    @Test
    void attemptRecovery_statusCountLimitReached_noStatusesAdded() throws IOException {
        // GIVEN – a subclass that records added statuses and pretends the limit is reached.
        StatusCountingResilientOutputStream spyWithLimit = spy(new StatusCountingResilientOutputStream("test-description", newStreamMock, null));
        // simulate STATUS_COUNT_LIMIT already hit
        spyWithLimit.limitReached = true;
        spyWithLimit.os = oldStreamMock;
        spyWithLimit.presumedClean = false;
        // WHEN
        spyWithLimit.attemptRecovery();
        // THEN
        // 1. close() should still be invoked.
        verify(oldStreamMock, times(1)).close();
        // 2. No statuses should have been recorded because the limit is reached.
        assertTrue(spyWithLimit.capturedStatuses.isEmpty(), "When the status limit is reached, no new statuses should be added");
        // 3. The new stream is still set and presumedClean becomes true.
        assertSame(newStreamMock, spyWithLimit.os, "Even when statuses are suppressed, the new OutputStream must be stored");
        assertTrue(spyWithLimit.presumedClean, "presumedClean must be true after successful open");
    }

    @Test
    void attemptRecovery_presumedCleanResetAfterSuccessfulOpen() throws IOException {
        // GIVEN – presumedClean is false before the call.
        resilientSpy.presumedClean = false;
        // WHEN
        resilientSpy.attemptRecovery();
        // THEN
        // The successful open must reset presumedClean to true.
        assertTrue(resilientSpy.presumedClean, "presumedClean should be reset to true after a successful recovery");
    }
}