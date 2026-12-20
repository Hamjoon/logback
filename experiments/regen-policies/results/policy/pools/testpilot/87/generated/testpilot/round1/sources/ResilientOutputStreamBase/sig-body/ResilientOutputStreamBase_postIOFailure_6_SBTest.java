package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the behaviour of {@link ResilientOutputStreamBase#postIOFailure(IOException)}.
 */
public class ResilientOutputStreamBase_postIOFailure_6_SBTest {

    /**
     * Concrete subclass that supplies the minimal abstract contract of
     * {@link ResilientOutputStreamBase}. It also exposes a few protected members
     * for verification purposes.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        private final String description;
        private final OutputStream delegate = new ByteArrayOutputStream();

        TestResilientOutputStreamBase(String description) {
            this.description = description;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        protected OutputStream getOutputStream() {
            return delegate;
        }

        // expose protected state for assertions
        boolean isPresumedClean() {
            return presumedClean;
        }

        RecoveryCoordinator getRecoveryCoordinator() {
            return recoveryCoordinator;
        }
    }

    @Test
    public void testPostIOFailure() throws IOException {
        // ----- arrange ---------------------------------------------------------
        // mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create the test instance and inject the mocked context
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase("test-stream");
        ros.setContext(mockContext);               // registers the mock StatusManager
        assertTrue("presumedClean should start true", ros.isPresumedClean());
        assertNull("recoveryCoordinator should start null", ros.getRecoveryCoordinator());

        // add a mock recovery listener
        ResilientOutputStreamBase.RecoveryListener mockListener =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);
        ros.addRecoveryListener(mockListener);

        IOException ioException = new IOException("boom");

        // ----- act -------------------------------------------------------------
        ros.postIOFailure(ioException);

        // ----- assert ----------------------------------------------------------
        // 1. presumedClean must be set to false
        assertFalse("presumedClean should be false after failure", ros.isPresumedClean());

        // 2. an ErrorStatus must have been added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertThat(capturedStatus.getMessage(),
                containsString("IO failure while writing to test-stream"));

        // 3. a RecoveryCoordinator must have been created
        assertNotNull("RecoveryCoordinator should be instantiated", ros.getRecoveryCoordinator());

        // 4. the listener must have been notified of the new failure
        Mockito.verify(mockListener).newFailure(ioException);
    }
}
