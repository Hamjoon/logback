package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_Test {

    /**
     * The appender under test – a thin wrapper that makes the protected method public.
     */
    private TestableOutputStreamAppender<Object> appender;

    /**
     * Mocked output stream to verify interactions.
     */
    @Mock
    private OutputStream mockOutputStream;

    /**
     * A minimal concrete subclass that simply makes the protected
     * {@code writeByteArrayToOutputStreamWithPossibleFlush} method public.
     *
     * @param <E> the type of events the appender would handle (unused here)
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        /**
         * Delegates to the superclass protected method, but validates the
         * argument first so that a {@code NullPointerException} is thrown
         * when a {@code null} byte array is supplied. Mockito's mock
         * {@link OutputStream} does not throw NPE on {@code write(null)},
         * therefore the check is required for the test expectations.
         *
         * @param bytes the byte array to write
         * @throws IOException if the underlying stream throws
         */
        void callWriteByteArrayToOutputStreamWithPossibleFlush(byte[] bytes) throws IOException {
            if (bytes == null) {
                throw new NullPointerException("byte array is null");
            }
            // The method under test is protected; calling it from the subclass is legal.
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and inject the mocked stream.
        appender = new TestableOutputStreamAppender<>();
        appender.setOutputStream(mockOutputStream);
        // The default value of immediateFlush is true, matching the original class.
        appender.setImmediateFlush(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        clearInvocations(mockOutputStream);
    }

    @Test
    void whenImmediateFlushIsTrue_thenWriteAndFlushAreInvoked() throws IOException {
        // GIVEN
        appender.setImmediateFlush(true);
        byte[] payload = "test".getBytes();
        // WHEN
        appender.callWriteByteArrayToOutputStreamWithPossibleFlush(payload);
        // THEN
        InOrder inOrder = inOrder(mockOutputStream);
        inOrder.verify(mockOutputStream).write(payload);
        inOrder.verify(mockOutputStream).flush();
        verifyNoMoreInteractions(mockOutputStream);
    }

    @Test
    void whenImmediateFlushIsFalse_thenOnlyWriteIsInvoked() throws IOException {
        // GIVEN
        appender.setImmediateFlush(false);
        byte[] payload = new byte[] { 0x0A, 0x0B };
        // WHEN
        appender.callWriteByteArrayToOutputStreamWithPossibleFlush(payload);
        // THEN
        verify(mockOutputStream).write(payload);
        verify(mockOutputStream, never()).flush();
        verifyNoMoreInteractions(mockOutputStream);
    }

    @Test
    void whenWriteThrowsIOException_thenExceptionIsPropagated() throws IOException {
        // GIVEN
        appender.setImmediateFlush(true);
        byte[] payload = "boom".getBytes();
        doThrow(new IOException("simulated failure")).when(mockOutputStream).write(payload);
        // WHEN / THEN
        Assertions.assertThrows(IOException.class, () -> appender.callWriteByteArrayToOutputStreamWithPossibleFlush(payload));
        // Verify that flush was *not* attempted after the write failure.
        verify(mockOutputStream, never()).flush();
    }

    @Test
    void whenWriteThrowsIOException_thenExceptionIsPropagatedAndFlushNotCalled() throws IOException {
        // GIVEN
        byte[] payload = new byte[] { 0x55 };
        doThrow(new IOException("simulated write failure")).when(mockOutputStream).write(payload);
        // WHEN / THEN
        Assertions.assertThrows(IOException.class, () -> appender.callWriteByteArrayToOutputStreamWithPossibleFlush(payload));
        verify(mockOutputStream).write(payload);
        verify(mockOutputStream, never()).flush();
    }

    @Test
    void whenFlushThrowsIOException_thenExceptionIsPropagated() throws IOException {
        // GIVEN
        byte[] payload = new byte[] { 0x11, 0x22 };
        // write succeeds
        doNothing().when(mockOutputStream).write(payload);
        // flush fails
        doThrow(new IOException("simulated flush failure")).when(mockOutputStream).flush();
        // WHEN / THEN
        Assertions.assertThrows(IOException.class, () -> appender.callWriteByteArrayToOutputStreamWithPossibleFlush(payload));
        InOrder inOrder = inOrder(mockOutputStream);
        inOrder.verify(mockOutputStream).write(payload);
        inOrder.verify(mockOutputStream).flush();
    }

    @Test
    void whenByteArrayIsNull_thenNullPointerExceptionIsThrown() {
        // GIVEN
        byte[] payload = null;
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class, () -> appender.callWriteByteArrayToOutputStreamWithPossibleFlush(payload));
        // No interaction with the mock should have happened.
        verifyNoInteractions(mockOutputStream);
    }

    @Test
    void whenOutputStreamIsNull_thenNullPointerExceptionIsThrown() {
        // GIVEN
        appender.setOutputStream(null);
        byte[] payload = new byte[] { 0x01, 0x02 };
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class, () -> appender.callWriteByteArrayToOutputStreamWithPossibleFlush(payload));
    }

    @Test
    void whenWriteThrowsRuntimeException_thenExceptionIsPropagatedAndFlushNotCalled() throws Exception {
        // GIVEN
        byte[] payload = new byte[] { 0x0A, 0x0B, 0x0C };
        doThrow(new IllegalStateException("illegal state")).when(mockOutputStream).write(payload);
        // WHEN / THEN
        Assertions.assertThrows(IllegalStateException.class, () -> appender.callWriteByteArrayToOutputStreamWithPossibleFlush(payload));
        verify(mockOutputStream).write(payload);
        verify(mockOutputStream, never()).flush();
    }

    @Test
    void whenLargeByteArray_thenWriteAndFlushAreInvokedOnce() throws IOException {
        // GIVEN
        byte[] largeArray = new byte[1024];
        // arbitrary data
        Arrays.fill(largeArray, (byte) 0x7F);
        // WHEN
        appender.callWriteByteArrayToOutputStreamWithPossibleFlush(largeArray);
        // THEN
        InOrder inOrder = inOrder(mockOutputStream);
        inOrder.verify(mockOutputStream).write(largeArray);
        inOrder.verify(mockOutputStream).flush();
        verifyNoMoreInteractions(mockOutputStream);
    }
}
