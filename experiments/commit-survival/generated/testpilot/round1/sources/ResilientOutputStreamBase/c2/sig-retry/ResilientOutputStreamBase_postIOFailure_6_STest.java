package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_postIOFailure_6_STest {

    // Minimal concrete subclass so we can instantiate the abstract base class
    private static class DummyResilientOutputStream extends ResilientOutputStreamBase {

        @Override
        public String getName() {
            return "dummy";
        }

        // The base class’s write(int) does not declare a checked exception,
        // so we must not add one here.
        @Override
        public void write(int b) {
            // no‑op for the purpose of the test
        }

        // Required abstract method – simply return a harmless in‑memory stream.
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testPostIOFailure() throws Exception {
        // Arrange – mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        DummyResilientOutputStream ros = new DummyResilientOutputStream();
        ros.setContext(mockContext);               // ContextAwareBase method
        IOException ioException = new IOException("boom");

        // Act – invoke the method under test
        ros.postIOFailure(ioException);

        // Assert – a single ErrorStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) captured;

        // Message should contain the failure description and the stream name
        String msg = errorStatus.getMessage();
        assertNotNull(msg);
        assertTrue("Message should mention IO failure", msg.contains("IO failure"));
        assertTrue("Message should contain the stream name", msg.contains("dummy"));

        // The throwable attached to the status must be the same exception we passed
        assertSame("Throwable of the status must be the original exception", ioException, errorStatus.getThrowable());

        // The internal ioFailure flag must be set to true after the call
        Field ioFailureField = ResilientOutputStreamBase.class.getDeclaredField("ioFailure");
        ioFailureField.setAccessible(true);
        boolean ioFailureFlag = (Boolean) ioFailureField.get(ros);
        assertTrue("ioFailure flag should be true after postIOFailure", ioFailureFlag);
    }
}
