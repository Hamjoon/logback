package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_postIOFailure_6_STest {

    /**
     * Verify that {@link ResilientOutputStreamBase#postIOFailure(IOException)} creates an {@link ErrorStatus}
     * containing the supplied exception and forwards it to the {@link StatusManager} obtained from the
     * {@link Context}.
     */
    @Test
    public void testPostIOFailure() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // concrete subclass of the abstract base class
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public String getName() {
                return "test-output-stream";
            }

            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // Return a harmless in‑memory stream for the test
                return new ByteArrayOutputStream();
            }
        };
        ros.setContext(mockContext);

        IOException ioException = new IOException("simulated I/O failure");

        // ----- act -----------------------------------------------------------
        ros.postIOFailure(ioException);

        // ----- assert ---------------------------------------------------------
        // capture the status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);
        assertSame("The origin of the status should be the ResilientOutputStreamBase instance",
                ros, captured.getOrigin());
        assertSame("The throwable stored in the status must be the original exception",
                ioException, captured.getThrowable());

        // the message should contain the stream name (as per Logback's implementation)
        String msg = captured.getMessage();
        assertNotNull("Status message must not be null", msg);
        assertThat("Message should contain the stream name",
                msg, org.hamcrest.Matchers.containsString("test-output-stream"));
        assertThat("Message should indicate an I/O failure",
                msg, org.hamcrest.Matchers.containsString("IO failure"));
    }
}
