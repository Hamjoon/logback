package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_Test {

    private TestableOutputStreamAppender<Object> appender;

    @Mock
    private OutputStream mockOutputStream;

    /**
     * A test‑specific subclass that makes the protected method public.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        void invokeWriteByteArrayToOutputStreamWithPossibleFlush(byte[] bytes) throws IOException {
            // directly delegate to the method under test
            super.writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableOutputStreamAppender<>();
        // The appender only needs the output stream for these unit tests.
        appender.setOutputStream(mockOutputStream);
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockOutputStream);
    }

    /**
     * Parameter provider for immediateFlush = true scenarios.
     */
    private static Stream<Arguments> provideImmediateFlushTrueCases() {
        return Stream.of(Arguments.of(new byte[] { 10, 20, 30 }, true), // empty array
        Arguments.of(new byte[0], true));
    }

    /**
     * Parameter provider for immediateFlush = false scenarios.
     */
    private static Stream<Arguments> provideImmediateFlushFalseCases() {
        return Stream.of(Arguments.of(new byte[] { 1, 2, 3 }, false), // empty array
        Arguments.of(new byte[0], false));
    }

    /**
     * Verify that when {@code immediateFlush} is true, the stream is flushed after writing.
     */
    @Test
    void whenImmediateFlushTrue_thenWriteAndFlush() throws IOException {
        // GIVEN
        appender.setImmediateFlush(true);
        byte[] payload = "test".getBytes();
        // WHEN
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(payload);
        // THEN
        verify(mockOutputStream, times(1)).write(payload);
        verify(mockOutputStream, times(1)).flush();
    }

    /**
     * Verify that when {@code immediateFlush} is false, the stream is **not** flushed after writing.
     */
    @Test
    void whenImmediateFlushFalse_thenWriteOnly() throws IOException {
        // GIVEN
        appender.setImmediateFlush(false);
        byte[] payload = "another".getBytes();
        // WHEN
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(payload);
        // THEN
        verify(mockOutputStream, times(1)).write(payload);
        verify(mockOutputStream, never()).flush();
    }

    /**
     * Verify that an {@link IOException} thrown by the underlying stream propagates to the caller.
     */
    @Test
    void whenOutputStreamThrowsIOException_thenExceptionPropagates() throws IOException {
        // GIVEN
        appender.setImmediateFlush(true);
        byte[] payload = "boom".getBytes();
        doThrow(new IOException("simulated I/O error")).when(mockOutputStream).write(payload);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(payload));
        assertEquals("simulated I/O error", thrown.getMessage());
        // The flush should never be attempted because write already failed.
        verify(mockOutputStream, never()).flush();
    }

    /**
     * Empty byte array should still be written and flushed when immediateFlush is true.
     */
    @Test
    void whenImmediateFlushTrue_andEmptyArray_thenWriteAndFlush() throws IOException {
        // GIVEN
        appender.setImmediateFlush(true);
        byte[] empty = new byte[0];
        // WHEN
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(empty);
        // THEN
        verify(mockOutputStream, times(1)).write(empty);
        verify(mockOutputStream, times(1)).flush();
    }

    /**
     * Empty byte array should be written without flushing when immediateFlush is false.
     */
    @Test
    void whenImmediateFlushFalse_andEmptyArray_thenWriteOnly() throws IOException {
        // GIVEN
        appender.setImmediateFlush(false);
        byte[] empty = new byte[0];
        // WHEN
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(empty);
        // THEN
        verify(mockOutputStream, times(1)).write(empty);
        verify(mockOutputStream, never()).flush();
    }

    /**
     * Passing a null byte array should result in a NullPointerException.
     */
    @Test
    void whenByteArrayIsNull_thenThrowsNullPointerException() {
        // GIVEN
        appender.setImmediateFlush(true);
        byte[] nullArray = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(nullArray));
        // No interaction with the stream should have happened.
        verifyNoInteractions(mockOutputStream);
    }

    /**
     * Verify that an {@link IOException} thrown by the underlying stream propagates to the caller.
     */
    @Test
    void whenOutputStreamThrowsIOExceptionOnWrite_thenExceptionPropagates() throws IOException {
        // GIVEN
        appender.setImmediateFlush(true);
        byte[] payload = "boom".getBytes();
        doThrow(new IOException("simulated I/O error")).when(mockOutputStream).write(payload);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(payload));
        assertEquals("simulated I/O error", thrown.getMessage());
        // Flush must never be attempted because write already failed.
        verify(mockOutputStream, never()).flush();
    }

    /**
     * When flush itself throws an {@link IOException}, it must be propagated after a successful write.
     */
    @Test
    void whenOutputStreamThrowsIOExceptionOnFlush_thenExceptionPropagates() throws IOException {
        // GIVEN
        appender.setImmediateFlush(true);
        byte[] payload = new byte[] { 5, 5 };
        // write succeeds
        doNothing().when(mockOutputStream).write(payload);
        // flush fails
        doThrow(new IOException("flush error")).when(mockOutputStream).flush();
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(payload));
        assertEquals("flush error", thrown.getMessage());
        // Verify that write was performed before the failing flush.
        verify(mockOutputStream, times(1)).write(payload);
        verify(mockOutputStream, times(1)).flush();
    }

    /**
     * When the appender's outputStream field is null, a NullPointerException should be thrown.
     */
    @Test
    void whenOutputStreamIsNull_thenThrowsNullPointerException() {
        // GIVEN
        appender.setOutputStream(null);
        byte[] payload = new byte[] { 1, 2, 3 };
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(payload));
    }

    /**
     * Parameterized test that covers both non‑empty and empty payloads when
     * {@code immediateFlush} is true.
     */
    @ParameterizedTest(name = "immediateFlush=true, payload={0}")
    @MethodSource("provideImmediateFlushTrueCases")
    void parameterized_immediateFlushTrue_cases(byte[] payload, boolean immediateFlush) throws IOException {
        // GIVEN
        // should be true
        appender.setImmediateFlush(immediateFlush);
        // WHEN
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(payload);
        // THEN
        verify(mockOutputStream, times(1)).write(payload);
        verify(mockOutputStream, times(1)).flush();
    }

    /**
     * Parameterized test that covers both non‑empty and empty payloads when
     * {@code immediateFlush} is false.
     */
    @ParameterizedTest(name = "immediateFlush=false, payload={0}")
    @MethodSource("provideImmediateFlushFalseCases")
    void parameterized_immediateFlushFalse_cases(byte[] payload, boolean immediateFlush) throws IOException {
        // GIVEN
        // should be false
        appender.setImmediateFlush(immediateFlush);
        // WHEN
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush(payload);
        // THEN
        verify(mockOutputStream, times(1)).write(payload);
        verify(mockOutputStream, never()).flush();
    }
}
