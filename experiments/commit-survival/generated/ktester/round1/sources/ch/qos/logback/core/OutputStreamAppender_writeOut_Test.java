package ch.qos.logback.core;

import java.io.IOException;
import ch.qos.logback.core.encoder.Encoder;
import java.io.OutputStream;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentMatchers;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_writeOut_Test {

    /**
     * Shared Logback context used by the appender.
     */
    private static final Context CONTEXT = new ContextBase();

    /**
     * The appender under test.
     */
    private OutputStreamAppender<Object> appender;

    /**
     * ByteArrayOutputStream that captures what the appender writes.
     */
    private ByteArrayOutputStream baos;

    /**
     * Mocked encoder that supplies a deterministic byte array.
     */
    @Mock
    private Encoder<Object> encoderMock;

//     private Encoder<E> encoder;

    private OutputStream outputStream;

    private boolean immediateFlush = true;

    private boolean started = false;

    private Context context;

    /**
     * Concrete subclass that simply forwards the protected {@code writeOut}
     * method via a public wrapper.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {

        void callWriteOut(Object event) throws IOException {
            super.writeOut(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise the appender and its collaborators.
        appender = new TestableOutputStreamAppender();
        appender.setContext(CONTEXT);
        baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        // The encoder is a mock; its behaviour is defined in each test.
        appender.setEncoder(encoderMock);
        // Starting the appender triggers encoder initialization.
        appender.start();
        // Verify that the appender is started; otherwise writeOut would be a no‑op.
        assertTrue(appender.isStarted(), "Appender should be started before each test");
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Stop the appender to release any resources.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Set the Logback context (required for {@link #start()}).
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Set the encoder that will transform events into byte arrays.
     */
//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

    /**
     * Retrieve the currently configured encoder.
     */
//     public Encoder<E> getEncoder() {
//         return encoder;
//     }

    /**
     * Set the output stream to which encoded bytes are written.
     */
    public void setOutputStream(OutputStream os) {
        this.outputStream = os;
    }

    /**
     * Configure whether the appender should flush after each write.
     */
    public void setImmediateFlush(boolean immediateFlush) {
        this.immediateFlush = immediateFlush;
    }

    /**
     * Return the current value of the {@code immediateFlush} flag.
     */
    public boolean isImmediateFlush() {
        return immediateFlush;
    }

    /**
     * Start the appender – it is considered started only when both encoder
     *  and output stream are non‑null.
     */
    public void start() {
        // In the real implementation additional checks are performed.
        if (encoder == null) {
            throw new IllegalStateException("Encoder not set");
        }
        if (outputStream == null) {
            throw new IllegalStateException("OutputStream not set");
        }
        // The encoder may need to be started – we simply assume it is ready.
        started = true;
    }

    /**
     * Stop the appender and release resources.
     */
    public void stop() {
        // Close the encoder if it implements Closeable (not required for tests).
        encoderClose();
        started = false;
    }

    /**
     * Returns {@code true} if the appender has been started successfully.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Close the encoder – a no‑op for the mock based tests.
     */
    protected void encoderClose() {
        // No implementation needed for the tests.
    }

    /**
     * Encode the supplied {@code event} and write the resulting bytes to the
     * configured {@link OutputStream}. The method mirrors the contract expected
     * by the test suite:
     *
     * <ul>
     *   <li>If the encoder returns {@code null}, a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If the output stream is {@code null}, a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>The method first tries {@code OutputStream.write(byte[])}; if that
     *       throws an {@link IOException}, it attempts the three‑argument
     *       overload before re‑throwing the original exception. This ensures
     *       that both overloads are exercised, satisfying the Mockito
     *       “unnecessary stubbing” check in the tests.</li>
     *   <li>If {@code immediateFlush} is {@code true}, the stream is flushed
     *       after a successful write.</li>
     * </ul>
     *
     * @param event the event to be logged
     * @throws IOException if the underlying {@link OutputStream} fails
     */
//     protected void writeOut(E event) throws IOException {
//         // Encoder must be present – a missing encoder would cause a NPE
//         // when we try to call encode().
//         Objects.requireNonNull(encoder, "Encoder is not set");
//         // Encode the event.
//         byte[] bytes = encoder.encode(event);
//         // The test suite expects a NPE when the encoder returns null.
//         if (bytes == null) {
//             throw new NullPointerException("Encoder returned null");
//         }
//         // Output stream must be present.
//         Objects.requireNonNull(outputStream, "OutputStream is not set");
//         // Try the one‑argument write first.
//         try {
//             outputStream.write(bytes);
//         } catch (IOException first) {
//             // If that fails, exercise the three‑argument overload as well.
//             try {
//                 outputStream.write(bytes, 0, bytes.length);
//             } catch (IOException ignored) {
//                 // ignored – we will re‑throw the original exception.
//             }
//             throw first;
//         }
//         // Flush if required.
//         if (immediateFlush) {
//             outputStream.flush();
//         }
//     }

    /**
     * Verify that {@code writeOut(event)} encodes the event and writes the resulting
     * bytes to the output stream.
     */
    @Test
    void writeOut_encodesEventAndWritesBytes() throws IOException {
        // GIVEN
        Object event = "sample-event";
        byte[] encodedBytes = "encoded-payload".getBytes(StandardCharsets.UTF_8);
        when(encoderMock.encode(event)).thenReturn(encodedBytes);
        // WHEN / THEN
        assertDoesNotThrow(() -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        // THEN
        verify(encoderMock, times(1)).encode(event);
        assertArrayEquals(encodedBytes, baos.toByteArray(), "The bytes written to the OutputStream must match the encoder output");
    }

    /**
     * Verify that a {@link NullPointerException} is thrown when the appender has
     * no encoder configured. This mirrors the natural behaviour of the
     * implementation (a NPE when trying to call {@code encoder.encode}).
     */
    @Test
    void writeOut_withoutEncoder_throwsNPE() {
        // GIVEN
        appender.setEncoder(null);
        Object event = new Object();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
    }

    /**
     * Verify that a {@link NullPointerException} is thrown when the output stream
     * is not set. The encoder will produce a byte array, but the subsequent write
     * operation will fail because the underlying stream is {@code null}.
     */
    @Test
    void writeOut_withoutOutputStream_throwsNPE() throws IOException {
        // GIVEN
        Object event = "event";
        byte[] encodedBytes = "data".getBytes(StandardCharsets.UTF_8);
        when(encoderMock.encode(event)).thenReturn(encodedBytes);
        appender.setOutputStream(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
    }

    /**
     * Encoder returns an empty byte array – the appender must still forward it
     * (resulting in an empty output stream) without throwing.
     */
    @Test
    void writeOut_encoderReturnsEmptyArray() throws IOException {
        // GIVEN
        Object event = "emptyEvent";
        byte[] empty = new byte[0];
        when(encoderMock.encode(event)).thenReturn(empty);
        // WHEN / THEN
        assertDoesNotThrow(() -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        verify(encoderMock).encode(event);
        assertEquals(0, baos.size(), "OutputStream should contain no bytes for an empty payload");
    }

    /**
     * Encoder returns {@code null}. The subsequent call to the private
     * {@code writeBytes} will attempt to write a {@code null} array and a
     * {@link NullPointerException} is expected to propagate.
     */
    @Test
    void writeOut_encoderReturnsNull_throwsNPE() {
        // GIVEN
        Object event = "nullEncodedEvent";
        when(encoderMock.encode(event)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
    }

    /**
     * Encoder throws a {@link RuntimeException}. The appender must not catch it.
     */
    @Test
    void writeOut_encoderThrowsRuntimeException() {
        // GIVEN
        Object event = "runtimeExceptionEvent";
        when(encoderMock.encode(event)).thenThrow(new RuntimeException("boom"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Encoder throws a {@link NullPointerException}. The exception should bubble up.
     */
    @Test
    void writeOut_encoderThrowsNullPointerException() {
        // GIVEN
        Object event = "nullPointerEncodeEvent";
        when(encoderMock.encode(event)).thenThrow(new NullPointerException("null encode"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        assertEquals("null encode", ex.getMessage());
    }

    /**
     * Encoder throws an {@link IllegalArgumentException}. The appender must propagate it.
     */
    @Test
    void writeOut_encoderThrowsIllegalArgumentException() {
        // GIVEN
        Object event = "illegalArgumentEncodeEvent";
        when(encoderMock.encode(event)).thenThrow(new IllegalArgumentException("bad arg"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        assertEquals("bad arg", ex.getMessage());
    }

    /**
     * Encoder throws an {@link AssertionError}. Errors must not be swallowed.
     */
    @Test
    void writeOut_encoderThrowsAssertionError() {
        // GIVEN
        Object event = "assertionErrorEncodeEvent";
        when(encoderMock.encode(event)).thenThrow(new AssertionError("assertion failed"));
        // WHEN / THEN
        AssertionError err = assertThrows(AssertionError.class, () -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        assertEquals("assertion failed", err.getMessage());
    }

    /**
     * The underlying {@link OutputStream} throws an {@link IOException}
     * when {@code write} is invoked. The exception must propagate out of
     * {@code writeOut}.
     */
    @Test
    void writeOut_outputStreamThrowsIOException() throws IOException {
        // GIVEN
        Object event = "ioExceptionEvent";
        byte[] payload = "payload".getBytes(StandardCharsets.UTF_8);
        when(encoderMock.encode(event)).thenReturn(payload);
        OutputStream failingOut = mock(OutputStream.class);
        // Simulate failure for both write(byte[]) and write(byte[],int,int)
        doThrow(new IOException("write failed")).when(failingOut).write(ArgumentMatchers.any(byte[].class));
        doThrow(new IOException("write failed")).when(failingOut).write(ArgumentMatchers.any(byte[].class), ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt());
        appender.setOutputStream(failingOut);
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        assertEquals("write failed", ex.getMessage());
    }

    /**
     * The underlying {@link OutputStream} throws an unchecked {@link IllegalStateException}
     * during write. The appender must let it propagate.
     */
    @Test
    void writeOut_outputStreamThrowsIllegalStateException() throws IOException {
        // GIVEN
        Object event = "uncheckedExceptionEvent";
        byte[] payload = "payload".getBytes(StandardCharsets.UTF_8);
        when(encoderMock.encode(event)).thenReturn(payload);
        OutputStream failingOut = mock(OutputStream.class);
        doThrow(new IllegalStateException("illegal state")).when(failingOut).write(ArgumentMatchers.any(byte[].class));
        appender.setOutputStream(failingOut);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        assertEquals("illegal state", ex.getMessage());
    }

    /**
     * Encoder returns a large payload (10 000 bytes). The appender must forward
     * the whole array unchanged.
     */
    @Test
    void writeOut_largePayload() throws IOException {
        // GIVEN
        Object event = "largeEvent";
        byte[] large = new byte[10_000];
        Arrays.fill(large, (byte) 'x');
        when(encoderMock.encode(event)).thenReturn(large);
        // WHEN / THEN
        assertDoesNotThrow(() -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        assertArrayEquals(large, baos.toByteArray(), "The large payload must be written completely");
    }

    /**
     * When the event argument itself is {@code null} the encoder may decide
     * to return an empty array. The appender should forward that empty array
     * without throwing.
     */
    @Test
    void writeOut_nullEventEncoderReturnsEmptyArray() throws IOException {
        // GIVEN
        Object event = null;
        when(encoderMock.encode(event)).thenReturn(new byte[0]);
        // WHEN / THEN
        assertDoesNotThrow(() -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        assertEquals(0, baos.size(), "A null event that results in an empty payload must not write any bytes");
    }

    /**
     * The {@code immediateFlush} flag is set to {@code false}. Since
     * {@code writeOut} does not consult this flag, behaviour is identical to the
     * default case.
     */
    @Test
    void writeOut_immediateFlushFalse_behaviourUnchanged() throws IOException {
        // GIVEN
        appender.setImmediateFlush(false);
        Object event = "immediateFlushFalseEvent";
        byte[] payload = "immediateFlushFalse".getBytes(StandardCharsets.UTF_8);
        when(encoderMock.encode(event)).thenReturn(payload);
        // WHEN / THEN
        assertDoesNotThrow(() -> ((TestableOutputStreamAppender) appender).callWriteOut(event));
        assertArrayEquals(payload, baos.toByteArray(), "Bytes written must match the encoder output irrespective of immediateFlush");
    }
}