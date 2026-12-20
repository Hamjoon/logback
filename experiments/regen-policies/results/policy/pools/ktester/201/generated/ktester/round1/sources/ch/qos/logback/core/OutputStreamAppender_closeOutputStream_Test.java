package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.io.OutputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.encoder.Encoder;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_closeOutputStream_Test {

    @Mock
    Encoder<Object> // encoder dependency
    mockEncoder;

    @Mock
    OutputStream // the stream to be closed
    mockOutputStream;

    TestableOutputStreamAppender<Object> appender;

    // -------------------------------------------------------------------------
    private static abstract class Status {

        abstract String getMessage();
    }

    private static class ErrorStatus extends Status {

        private final String message;

        ErrorStatus(String message, Object origin, Throwable t) {
            this.message = message;
        }

        @Override
        String getMessage() {
            return message;
        }
    }

    /**
     * A concrete subclass that makes {@code closeOutputStream()} visible for testing.
     */
    static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        /**
         * Delegates to the protected method in the superclass.
         */
        void invokeCloseOutputStream() {
            super.closeOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy on it so we can verify protected calls.
        appender = spy(new TestableOutputStreamAppender<>());
        // Wire the mocked dependencies.
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOutputStream);
    }

    @Test
    void whenOutputStreamIsPresent_itIsClosed_andEncoderClosed_andReferenceCleared() throws Exception {
        // Act
        appender.invokeCloseOutputStream();
        // Assert: encoderClose() is called exactly once.
        verify(appender, times(1)).encoderClose();
        // Assert: the underlying OutputStream is closed.
        verify(mockOutputStream, times(1)).close();
        // The appender should have cleared its reference.
        assertNull(appender.getOutputStream(), "outputStream field should be cleared after successful close");
    }

    @Test
    void whenOutputStreamIsNull_itDoesNothing() {
        // Arrange
        appender.setOutputStream(null);
        // Act
        appender.invokeCloseOutputStream();
        // Assert – encoderClose must not be invoked because there is no stream.
        verify(appender, never()).encoderClose();
        // No interaction with the (now null) stream.
        verifyNoInteractions(mockOutputStream);
        // No status should be added.
        verify(appender, never()).addStatus(any());
    }

//     @Test
//     void whenCloseThrowsIOException_anErrorStatusIsAdded() throws Exception {
//         // Arrange: make close() throw an IOException.
//         doThrow(new IOException("boom")).when(mockOutputStream).close();
//         // Act
//         appender.invokeCloseOutputStream();
//         // Assert: encoderClose is still called before the exception is swallowed.
//         verify(appender, times(1)).encoderClose();
//         // Verify that addStatus was called with an ErrorStatus.
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(appender, times(1)).addStatus(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof ErrorStatus, "Expected an ErrorStatus to be added when IOException occurs");
//         assertEquals("Could not close output stream for OutputStreamAppender.", captured.getMessage(), "ErrorStatus message should match the one used in the implementation");
//     }

    /* --------------------------------------------------------------
     *  2. Normal close – encoder present
     * -------------------------------------------------------------- */
    @Test
    void whenOutputStreamIsPresent_itIsClosed_encoderClosed_andReferenceCleared() throws Exception {
        // Act
        appender.invokeCloseOutputStream();
        // encoderClose() is called exactly once.
        verify(appender, times(1)).encoderClose();
        // The underlying OutputStream is closed.
        verify(mockOutputStream, times(1)).close();
        // The appender should have cleared its reference.
        assertNull(appender.getOutputStream(), "outputStream field should be cleared after successful close");
        // No error status is added.
        verify(appender, never()).addStatus(any());
    }

    /* --------------------------------------------------------------
     *  3. Normal close – encoder == null
     * -------------------------------------------------------------- */
    @Test
    void whenEncoderIsNull_normalCloseStillClosesStream() throws Exception {
        // Arrange
        appender.setEncoder(null);
        // Act
        appender.invokeCloseOutputStream();
        // encoderClose() is still invoked (the implementation guards against null internally).
        verify(appender, times(1)).encoderClose();
        // Stream is closed and cleared.
        verify(mockOutputStream, times(1)).close();
        assertNull(appender.getOutputStream());
        // No error status.
        verify(appender, never()).addStatus(any());
    }

    /* --------------------------------------------------------------
     *  5. RuntimeException from outputStream.close()
     * -------------------------------------------------------------- */
    @Test
    void whenCloseThrowsRuntimeException_exceptionPropagates() throws Exception {
        // Arrange
        RuntimeException runtimeEx = new RuntimeException("runtime boom");
        doThrow(runtimeEx).when(mockOutputStream).close();
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.invokeCloseOutputStream(), "RuntimeException should propagate out of closeOutputStream");
        assertSame(runtimeEx, thrown, "The same RuntimeException instance should be thrown");
        // encoderClose should have been called before the exception.
        verify(appender, times(1)).encoderClose();
        // No status is added for unchecked exceptions.
        verify(appender, never()).addStatus(any());
        // outputStream reference must stay unchanged.
        assertNotNull(appender.getOutputStream(), "outputStream should remain set when a RuntimeException occurs");
    }

    /* --------------------------------------------------------------
     *  6. encoderClose throws RuntimeException
     * -------------------------------------------------------------- */
    @Test
    void whenEncoderCloseThrowsRuntimeException_exceptionPropagates() {
        // Arrange
        RuntimeException runtimeEx = new RuntimeException("encoder runtime");
        doThrow(runtimeEx).when(appender).encoderClose();
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.invokeCloseOutputStream(), "RuntimeException from encoderClose should propagate");
        assertSame(runtimeEx, thrown);
        // outputStream.close() must never be called.
        verify(mockOutputStream, never()).close();
        // No status added.
        verify(appender, never()).addStatus(any());
        // outputStream stays unchanged.
        assertNotNull(appender.getOutputStream());
    }

    /* --------------------------------------------------------------
     *  7. encoderClose throws AssertionError
     * -------------------------------------------------------------- */
    @Test
    void whenEncoderCloseThrowsAssertionError_errorPropagates() {
        // Arrange
        AssertionError error = new AssertionError("assertion failed");
        doThrow(error).when(appender).encoderClose();
        // Act & Assert
        AssertionError thrown = assertThrows(AssertionError.class, () -> appender.invokeCloseOutputStream(), "AssertionError should propagate");
        assertSame(error, thrown);
        // outputStream.close() must never be called.
        verify(mockOutputStream, never()).close();
        // No status added.
        verify(appender, never()).addStatus(any());
        // outputStream stays unchanged.
        assertNotNull(appender.getOutputStream());
    }

    /* --------------------------------------------------------------
     *  8. encoderClose throws IOException
     * -------------------------------------------------------------- */
//     @Test
//     void whenEncoderCloseThrowsIOException_errorStatusAdded_andStreamUntouched() throws Exception {
//         // Arrange
//         IOException ioEx = new IOException("encoder close failed");
//         doThrow(ioEx).when(appender).encoderClose();
//         // Act
//         appender.invokeCloseOutputStream();
//         // Verify that encoderClose was attempted.
//         verify(appender, times(1)).encoderClose();
//         // outputStream.close() must NOT be called because the exception aborts the try block.
//         verify(mockOutputStream, never()).close();
//         // An ErrorStatus should be recorded.
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(appender, times(1)).addStatus(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof ErrorStatus);
//         assertEquals("Could not close output stream for OutputStreamAppender.", captured.getMessage());
//         // outputStream reference remains non‑null.
//         assertNotNull(appender.getOutputStream());
//     }

    /* --------------------------------------------------------------
     *  9. encoderClose throws generic Error (e.g., OutOfMemoryError)
     * -------------------------------------------------------------- */
    @Test
    void whenEncoderCloseThrowsError_errorPropagates() {
        // Arrange
        OutOfMemoryError oom = new OutOfMemoryError("OOM");
        doThrow(oom).when(appender).encoderClose();
        // Act & Assert
        OutOfMemoryError thrown = assertThrows(OutOfMemoryError.class, () -> appender.invokeCloseOutputStream(), "Error should propagate out of closeOutputStream");
        assertSame(oom, thrown);
        // outputStream.close() must never be called.
        verify(mockOutputStream, never()).close();
        // No status added.
        verify(appender, never()).addStatus(any());
        // outputStream stays unchanged.
        assertNotNull(appender.getOutputStream());
    }

    /* --------------------------------------------------------------
     * 10. Idempotent call after successful close
     * -------------------------------------------------------------- */
    @Test
    void whenCalledTwice_secondInvocationIsNoOp() throws Exception {
        // First call – normal successful close.
        appender.invokeCloseOutputStream();
        // Verify first‑call interactions.
        verify(appender, times(1)).encoderClose();
        verify(mockOutputStream, times(1)).close();
        assertNull(appender.getOutputStream());
        // Reset interactions to focus on the second call.
        clearInvocations(appender, mockOutputStream);
        // Second call – should be a no‑op.
        appender.invokeCloseOutputStream();
        // No further interactions.
        verify(appender, never()).encoderClose();
        verify(mockOutputStream, never()).close();
        verify(appender, never()).addStatus(any());
    }

    /* --------------------------------------------------------------
     *  2. Normal close – encoder present
     * -------------------------------------------------------------- */
    @Test
    void whenOutputStreamIsPresent_itIsClosed_encoderClosed_andReferenceCleared_2() throws Exception {
        // Act
        appender.invokeCloseOutputStream();
        // encoderClose() is called exactly once.
        verify(appender, times(1)).encoderClose();
        // The underlying OutputStream is closed.
        verify(mockOutputStream, times(1)).close();
        // The appender should have cleared its reference.
        assertNull(appender.getOutputStream(), "outputStream field should be cleared after successful close");
        // No error status is added.
        verify(appender, never()).addStatus(any());
    }
}