package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import java.io.IOException;
import java.io.OutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
// class ResilientOutputStreamBase_postIOFailure_Test {

    private TestResilientOutputStreamBase resilient;

    @Mock
    private OutputStream mockOs;

    @Mock
    private RecoveryListener mockListener;

    /**
     * The underlying output stream that subclasses manipulate.
     */
    protected OutputStream os;

    /**
     * Coordinates recovery attempts after a failure.
     */
    private RecoveryCoordinator recoveryCoordinator;

    /**
     * Listeners that want to be informed about failures.
     */
    private final List<RecoveryListener> recoveryListeners = new ArrayList<>();

    /**
     * True until the first I/O error is observed.
     */
    protected boolean presumedClean = true;

    /**
     * Concrete test implementation of the abstract {@link ResilientOutputStreamBase}
     */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        /**
         * Captured status for verification
         */
        private Status capturedStatus;

        TestResilientOutputStreamBase(OutputStream os) {
            this.os = os;
        }

        @Override
        protected String getDescription() {
            return "test stream";
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // Return a mock – the real opening logic is irrelevant for these tests
            return mock(OutputStream.class);
        }

        @Override
        protected void addStatusIfCountNotOverLimit(Status s) {
            // Store the status instead of delegating to the real implementation
            this.capturedStatus = s;
        }

        /**
         * Expose the captured status for assertions
         */
        Status getCapturedStatus() {
            return capturedStatus;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resilient = new TestResilientOutputStreamBase(mockOs);
        // The freshly created instance must be in a clean state
        assertTrue(resilient.presumedClean);
    }

    /**
     * Helper to read the private `recoveryCoordinator` field via reflection
     */
    private RecoveryCoordinator getRecoveryCoordinator() throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        f.setAccessible(true);
        return (RecoveryCoordinator) f.get(resilient);
    }

    /**
     * Helper to set the private `recoveryCoordinator` field via reflection
     */
    private void setRecoveryCoordinator(RecoveryCoordinator rc) throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        f.setAccessible(true);
        f.set(resilient, rc);
    }

    /**
     * Register a listener that will be notified when a new failure occurs.
     *
     * @param listener a non‑null {@link RecoveryListener}
     */
    public void addRecoveryListener(RecoveryListener listener) {
        if (listener != null) {
            recoveryListeners.add(listener);
        }
    }

    /**
     * Called by the stream implementation when an {@link IOException}
     * occurs while writing.
     *
     * @param ioException the exception that triggered the failure; must not be {@code null}
     * @throws NullPointerException if {@code ioException} is {@code null}
     */
    public void postIOFailure(IOException ioException) {
        // 1. Guard against null – the test expects a NPE in this case.
        if (ioException == null) {
            throw new NullPointerException("IOException argument is null");
        }
        // 2. The stream is now considered to be in error.
        presumedClean = false;
        // 3. Record an ErrorStatus describing the problem.
        addStatusIfCountNotOverLimit(new ErrorStatus("IO failure while writing to " + getDescription(), this, ioException));
        // 4. If this is the first failure, create a coordinator and notify listeners.
        if (recoveryCoordinator == null) {
            recoveryCoordinator = new RecoveryCoordinator();
            for (RecoveryListener listener : recoveryListeners) {
                listener.newFailure(ioException);
            }
        }
        // If a coordinator already exists we deliberately do **not** notify listeners again.
        // The status handling (step 3) is performed in both cases, as required by the tests.
    }

    /**
     * @return a short description of the stream (e.g. "test stream").
     */
    protected abstract String getDescription();

    /**
     * Opens a brand new underlying {@link OutputStream}.
     *
     * @return a fresh {@link OutputStream}
     * @throws IOException if the stream cannot be opened
     */
    protected abstract OutputStream openNewOutputStream() throws IOException;

    /**
     * Adds the supplied {@link Status} to the internal status manager,
     * respecting any limit on the number of similar statuses.
     *
     * @param status the status to record
     */
    protected abstract void addStatusIfCountNotOverLimit(Status status);

    @Test
    void postIOFailure_createsCoordinatorAndNotifiesListeners_whenCoordinatorIsNull() throws Exception {
        // GIVEN
        resilient.addRecoveryListener(mockListener);
        IOException ioException = new IOException("boom");
        // WHEN
        resilient.postIOFailure(ioException);
        // THEN
        // 1. presumedClean must become false
        assertFalse(resilient.presumedClean, "presumedClean should be set to false after failure");
        // 2. a new RecoveryCoordinator must have been created
        RecoveryCoordinator rc = getRecoveryCoordinator();
        assertNotNull(rc, "RecoveryCoordinator should be instantiated");
        // 3. the listener must have been notified exactly once with the same exception
        verify(mockListener, times(1)).newFailure(ioException);
        // 4. an ErrorStatus must have been captured with the expected message
        Status captured = resilient.getCapturedStatus();
        assertNotNull(captured, "Status should have been added");
        assertTrue(captured instanceof ErrorStatus, "Captured status must be an ErrorStatus");
        assertEquals("IO failure while writing to test stream", captured.getMessage(), "ErrorStatus message must contain the description");
        assertSame(resilient, captured.getOrigin(), "ErrorStatus origin should be the stream instance");
        assertSame(ioException, captured.getThrowable(), "ErrorStatus must wrap the original IOException");
    }

    @Test
    void postIOFailure_doesNotCreateCoordinatorOrNotify_whenCoordinatorAlreadyExists() throws Exception {
        // GIVEN
        RecoveryCoordinator existingCoordinator = new RecoveryCoordinator();
        setRecoveryCoordinator(existingCoordinator);
        resilient.addRecoveryListener(mockListener);
        IOException ioException = new IOException("another failure");
        // WHEN
        resilient.postIOFailure(ioException);
        // THEN
        // 1. presumedClean must become false
        assertFalse(resilient.presumedClean);
        // 2. the same coordinator instance must still be present
        RecoveryCoordinator rcAfter = getRecoveryCoordinator();
        assertSame(existingCoordinator, rcAfter, "Existing RecoveryCoordinator must not be replaced");
        // 3. listener must NOT be notified because coordinator was already present
        verify(mockListener, never()).newFailure(any());
        // 4. status handling is still performed
        Status captured = resilient.getCapturedStatus();
        assertNotNull(captured, "Status should still be added");
        assertTrue(captured instanceof ErrorStatus);
        assertEquals("IO failure while writing to test stream", captured.getMessage());
    }

    @Test
    void postIOFailure_nullIOException_throwsNullPointerException() throws Exception {
        // GIVEN
        IOException nullException = null;
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> resilient.postIOFailure(nullException), "Calling postIOFailure with a null IOException should throw NullPointerException");
        assertNotNull(npe);
        // The internal state must remain untouched:
        // 1. presumedClean should still be true because the method never reached the line that flips it.
        assertTrue(resilient.presumedClean, "presumedClean must stay true when NPE occurs early");
        // 2. No RecoveryCoordinator should have been created.
        assertNull(getRecoveryCoordinator(), "RecoveryCoordinator must remain null after NPE");
        // 3. No status should have been captured.
        assertNull(resilient.getCapturedStatus(), "No status should be added when IOException is null");
    }
}