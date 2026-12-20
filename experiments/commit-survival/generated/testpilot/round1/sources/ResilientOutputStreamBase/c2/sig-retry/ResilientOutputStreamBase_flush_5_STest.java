package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link ResilientOutputStreamBase#flush()}.
 */
public class ResilientOutputStreamBase_flush_5_STest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * required for testing.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        /**
         * The {@link OutputStream} that will be used by the base class.
         * The test sets this directly via {@link #setOutputStream(OutputStream)}.
         */
        private OutputStream delegate;

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // This method is not exercised by the current test.
            // Returning the delegate (if any) keeps the implementation simple.
            return delegate;
        }

        /**
         * Allows the test to inject a mock {@link OutputStream}.
         *
         * @param os the mock stream
         */
        public void setOutputStream(OutputStream os) {
            this.delegate = os;
        }
    }

    @Test
    public void testFlush() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock Context and StatusManager so we can capture status events.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the ResilientOutputStreamBase instance and wire the mocks.
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ros.setContext(mockContext);               // makes getStatusManager() work
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        ros.setOutputStream(mockOut);               // the underlying stream to be flushed

        // ----- Act & Assert: successful flush --------------------------------
        ros.flush();                               // should delegate to mockOut.flush()
        Mockito.verify(mockOut, Mockito.times(1)).flush();
        Mockito.verifyNoInteractions(mockStatusManager);

        // Reset interactions to isolate the failure scenario.
        Mockito.reset(mockOut, mockStatusManager);

        // ----- Arrange: make the underlying stream throw IOException ---------
        IOException ioException = new IOException("boom");
        Mockito.doThrow(ioException).when(mockOut).flush();

        // ----- Act: flush that triggers an exception -------------------------
        ros.flush();                               // should catch and log an ErrorStatus

        // ----- Assert: verify delegation and error handling -------------------
        // The underlying stream's flush() is still invoked.
        Mockito.verify(mockOut, Mockito.times(1)).flush();

        // An ErrorStatus must be added to the StatusManager.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();

        assertTrue("Expected an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertThat(capturedStatus.getMessage(), containsString("Failed to flush"));
        assertEquals("The throwable attached to the status should be the original IOException",
                ioException, capturedStatus.getThrowable());
    }
}
