package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_close_7_STest {

    /**
     * Tests the {@link ResilientOutputStreamBase#close()} method in two situations:
     * <ul>
     *   <li>When the underlying {@link OutputStream} closes without error – an {@link InfoStatus}
     *       should be recorded.</li>
     *   <li>When the underlying {@link OutputStream} throws an {@link IOException} on close – an
     *       {@link ErrorStatus} should be recorded.</li>
     * </ul>
     * In both cases the internal {@code isClosed} flag must become {@code true}.
     */
    @Test
    public void testClose() throws IOException {
        // --------------------------------------------------------------------
        // Common mocks
        // --------------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // Helper concrete subclass that allows us to inject a delegate stream
        // --------------------------------------------------------------------
        class TestResilientOutputStream extends ResilientOutputStreamBase {
            TestResilientOutputStream(OutputStream delegate) {
                this.outputStream = delegate; // protected field from the base class
            }
        }

        // --------------------------------------------------------------------
        // 1) Successful close – expect an InfoStatus
        // --------------------------------------------------------------------
        OutputStream successfulStream = mock(OutputStream.class);
        // close() on this mock does nothing (default behaviour)
        TestResilientOutputStream rosSuccess = new TestResilientOutputStream(successfulStream);
        rosSuccess.setContext(mockContext);

        rosSuccess.close(); // should not throw

        // capture the status that was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Expected an InfoStatus for successful close", capturedStatus instanceof InfoStatus);
        assertTrue("Message should contain 'Closed output stream'",
                capturedStatus.getMessage().contains("Closed output stream"));

        // verify the internal flag is set
        assertTrue("isClosed flag must be true after successful close",
                (Boolean) getFieldValue(rosSuccess, "isClosed"));

        // reset mock interactions for the next scenario
        reset(mockStatusManager);

        // --------------------------------------------------------------------
        // 2) IOException on close – expect an ErrorStatus
        // --------------------------------------------------------------------
        OutputStream failingStream = mock(OutputStream.class);
        doThrow(new IOException("boom")).when(failingStream).close();

        TestResilientOutputStream rosFailure = new TestResilientOutputStream(failingStream);
        rosFailure.setContext(mockContext);

        rosFailure.close(); // close() catches the IOException internally

        // capture the error status
        verify(mockStatusManager).add(statusCaptor.capture());
        capturedStatus = statusCaptor.getValue();
        assertTrue("Expected an ErrorStatus for failed close", capturedStatus instanceof ErrorStatus);
        assertTrue("Message should contain 'Failed to close output stream'",
                capturedStatus.getMessage().contains("Failed to close output stream"));
        assertEquals("The original exception should be attached",
                "boom", capturedStatus.getThrowableProxy().getMessage());

        // verify the internal flag is set even after failure
        assertTrue("isClosed flag must be true after failed close",
                (Boolean) getFieldValue(rosFailure, "isClosed"));
    }

    /**
     * Utility method to read a (possibly private) field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the field value
     */
    private static Object getFieldValue(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
