package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_postIOFailure_Test {

    private TestResilientOutputStreamBase resilient;

    @Mock
    private OutputStream mockOs;

    @Mock
    private RecoveryListener mockListener;

    /**
     * Concrete test implementation of the abstract class
     */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        // capture the status passed to addStatusIfCountNotOverLimit
        Status capturedStatus;

        TestResilientOutputStreamBase(OutputStream os) {
            this.os = os;
        }

        @Override
        String getDescription() {
            return "test stream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            return mock(OutputStream.class);
        }

        @Override
        void addStatusIfCountNotOverLimit(Status s) {
            // store the status for verification instead of delegating to the real implementation
            this.capturedStatus = s;
        }

        /**
         * expose the captured status for assertions
         */
        Status getCapturedStatus() {
            return capturedStatus;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh instance for each test
        resilient = new TestResilientOutputStreamBase(mockOs);
        // ensure the instance starts in a clean state
        assertTrue(resilient.presumedClean);
    }

    /**
     * Helper to read the private `recoveryCoordinator` field via reflection
     */
    private RecoveryCoordinator getRecoveryCoordinator() throws Exception {
        Field field = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        field.setAccessible(true);
        return (RecoveryCoordinator) field.get(resilient);
    }

    /**
     * Helper to set the private `recoveryCoordinator` field via reflection
     */
    private void setRecoveryCoordinator(RecoveryCoordinator rc) throws Exception {
        Field field = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        field.setAccessible(true);
        field.set(resilient, rc);
    }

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
        // pre‑populate a RecoveryCoordinator (real instance is fine)
        RecoveryCoordinator existingCoordinator = new RecoveryCoordinator();
        setRecoveryCoordinator(existingCoordinator);
        resilient.addRecoveryListener(mockListener);
        IOException ioException = new IOException("another failure");
        // WHEN
        resilient.postIOFailure(ioException);
        // THEN
        // 1. presumedClean must become false (same as first test)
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
        // No listeners are added – we want to verify that the method fails before any side‑effects.
        IOException nullException = null;
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> resilient.postIOFailure(nullException), "Calling postIOFailure with a null IOException should throw NullPointerException");
        // Verify that the exception is indeed the one thrown by the method (the message is not important here)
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
