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
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ResilientOutputStreamBase#postIOFailure(IOException)} method.
 */
public class ResilientOutputStreamBase_postIOFailure_6_STest {

    @Test
    public void testPostIOFailure() {
        // ------------------------------------------------------------
        // Arrange – create mocks for Context and StatusManager
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ------------------------------------------------------------
        // Arrange – concrete subclass of the abstract base class
        // ------------------------------------------------------------
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // a harmless in‑memory stream – we never actually write to it
                return new ByteArrayOutputStream();
            }

            @Override
            public String getName() {
                return "testStream";
            }
        };
        ros.setContext(mockContext);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        IOException ioException = new IOException("boom");
        ros.postIOFailure(ioException);

        // ------------------------------------------------------------
        // Assert – a single ErrorStatus was added to the StatusManager
        // ------------------------------------------------------------
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("The captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;

        // the origin (component name) must be the stream's name
        assertEquals("testStream", errorStatus.getOrigin());

        // the message should contain a hint that an I/O failure occurred
        assertThat(errorStatus.getMessage(), containsString("IO failure"));

        // the throwable attached to the status must be the same exception we passed
        assertSame(ioException, errorStatus.getThrowable());
    }
}
