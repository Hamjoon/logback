package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_closeOutputStream_Test {

    private TestableOutputStreamAppender<Object> appender;

    /**
     * Normal testable appender – records whether {@code encoderClose()}
     * was invoked and captures the last {@link Status} added.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        boolean encoderClosed = false;

        Status lastStatus = null;

        /**
         * expose the protected method for testing
         */
        void callCloseOutputStream() {
            super.closeOutputStream();
        }

        @Override
        void encoderClose() {
            encoderClosed = true;
        }

        @Override
        public void addStatus(Status status) {
            this.lastStatus = status;
            super.addStatus(status);
        }
    }

    /**
     * Variant where {@code encoderClose()} deliberately throws a runtime
     * exception.  Used to verify that such an exception propagates out of
     * {@code closeOutputStream()}.
     */
    private static class ThrowingEncoderCloseAppender<E> extends OutputStreamAppender<E> {

        RuntimeException thrown = new RuntimeException("encoderClose failed");

        Status lastStatus = null;

        @Override
        void encoderClose() {
            throw thrown;
        }

        @Override
        public void addStatus(Status status) {
            this.lastStatus = status;
            super.addStatus(status);
        }

        void callCloseOutputStream() {
            super.closeOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableOutputStreamAppender<>();
        // The encoder is required for start/stop but not for the close logic itself.
        // We can use a dummy encoder (null is acceptable because encoderClose() is overridden).
        appender.setEncoder(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    @Test
    void whenOutputStreamIsNull_nothingHappens() {
        // GIVEN: outputStream is null (default state)
        assertNull(appender.getOutputStream());
        // WHEN
        appender.callCloseOutputStream();
        // THEN
        assertNull(appender.getOutputStream(), "outputStream should remain null");
        assertFalse(appender.encoderClosed, "encoderClose must not be invoked");
        assertNull(appender.lastStatus, "no status should be added");
    }

    @Test
    void whenOutputStreamClosesSuccessfully_encoderClosedAndReferenceCleared() throws IOException {
        // GIVEN
        OutputStream mockStream = mock(OutputStream.class);
        appender.setOutputStream(mockStream);
        assertNotNull(appender.getOutputStream());
        // WHEN
        appender.callCloseOutputStream();
        // THEN
        // encoderClose() must have been called
        assertTrue(appender.encoderClosed, "encoderClose should be invoked");
        // the underlying stream must have been closed exactly once
        verify(mockStream, times(1)).close();
        // the internal reference must be cleared
        assertNull(appender.getOutputStream(), "outputStream reference should be cleared");
        // no error status should be recorded
        assertNull(appender.lastStatus, "no error status should be added on successful close");
    }

    @Test
    void whenOutputStreamCloseThrowsIOException_errorStatusAdded_andReferenceUnchanged() throws IOException {
        // GIVEN
        OutputStream mockStream = mock(OutputStream.class);
        doThrow(new IOException("boom")).when(mockStream).close();
        appender.setOutputStream(mockStream);
        assertNotNull(appender.getOutputStream());
        // WHEN
        appender.callCloseOutputStream();
        // THEN
        // encoderClose() is still invoked before the exception
        assertTrue(appender.encoderClosed, "encoderClose should be invoked even if close() fails");
        // the stream's close method was attempted
        verify(mockStream, times(1)).close();
        // the appender must have recorded an ErrorStatus
        assertNotNull(appender.lastStatus, "an error status must be added");
        assertTrue(appender.lastStatus instanceof ErrorStatus, "the added status should be an ErrorStatus");
        assertEquals(appender, appender.lastStatus.getOrigin(), "the status origin should be the appender instance");
        // the internal reference must stay unchanged because the close failed
        assertSame(mockStream, appender.getOutputStream(), "outputStream reference must remain when close throws");
    }

    @Test
    void whenEncoderIsNull_closeIsSafe()throws Exception {
        // GIVEN: encoder already set to null in @BeforeEach
        OutputStream mockStream = mock(OutputStream.class);
        appender.setOutputStream(mockStream);
        // WHEN
        appender.callCloseOutputStream();
        // THEN – no exception, encoderClose (our overridden version) still runs
        assertTrue(appender.encoderClosed, "encoderClose should still be called even if encoder is null");
        verify(mockStream, times(1)).close();
        assertNull(appender.getOutputStream(), "outputStream should be cleared");
        assertNull(appender.lastStatus, "no error status should be added");
    }

    @Test
    void whenEncoderCloseThrowsRuntimeException_exceptionPropagates_andStreamUntouched()throws Exception {
        // GIVEN
        ThrowingEncoderCloseAppender<Object> throwingAppender = new ThrowingEncoderCloseAppender<>();
        OutputStream mockStream = mock(OutputStream.class);
        throwingAppender.setOutputStream(mockStream);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, throwingAppender::callCloseOutputStream, "RuntimeException from encoderClose should propagate");
        assertSame(throwingAppender.thrown, thrown, "propagated exception must be the one thrown by encoderClose");
        // The stream must not have been closed because the method exited before reaching it.
        verify(mockStream, never()).close();
        // No status should have been added (the method never reached the catch block).
        assertNull(throwingAppender.lastStatus, "no status should be added when encoderClose throws");
    }

    @Test
    void whenOutputStreamCloseThrowsRuntimeException_exceptionPropagates_andEncoderCloseInvoked() throws IOException {
        // GIVEN
        OutputStream mockStream = mock(OutputStream.class);
        doThrow(new RuntimeException("boom")).when(mockStream).close();
        appender.setOutputStream(mockStream);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, appender::callCloseOutputStream, "RuntimeException from outputStream.close() should propagate");
        assertEquals("boom", thrown.getMessage());
        // encoderClose must have been called before the exception bubbled up
        assertTrue(appender.encoderClosed, "encoderClose should be invoked even if close() throws");
        // The stream's close method was attempted once
        verify(mockStream, times(1)).close();
        // No status is added because the exception is not caught as IOException
        assertNull(appender.lastStatus, "no status should be added for runtime exceptions");
    }

    @Test
    void whenCloseOutputStreamCalledTwice_secondCallIsNoOp() throws IOException {
        // GIVEN
        OutputStream mockStream = mock(OutputStream.class);
        appender.setOutputStream(mockStream);
        // FIRST CALL – normal close
        appender.callCloseOutputStream();
        // Verify first call behaved correctly
        assertTrue(appender.encoderClosed, "encoderClose should be invoked on first call");
        verify(mockStream, times(1)).close();
        assertNull(appender.getOutputStream(), "outputStream should be cleared after first close");
        assertNull(appender.lastStatus, "no error status on first successful close");
        // Reset flags to observe second call behaviour
        appender.encoderClosed = false;
        appender.lastStatus = null;
        // SECOND CALL – should be a no‑op
        appender.callCloseOutputStream();
        // THEN – nothing should happen
        assertFalse(appender.encoderClosed, "encoderClose must not be invoked on second call");
        // No additional close() invocations
        verify(mockStream, times(1)).close();
        assertNull(appender.getOutputStream(), "outputStream should remain null");
        assertNull(appender.lastStatus, "no status should be added on second no‑op call");
    }
}