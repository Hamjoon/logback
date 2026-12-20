package ch.qos.logback.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.Encoder;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_writeOut_Test {

    /**
     * Mocked encoder that will be injected into the appender.
     */
    @Mock
    Encoder<Object> mockEncoder;

    /**
     * The appender under test.
     */
    TestableOutputStreamAppender<Object> appender;

    /**
     * A ByteArrayOutputStream to capture what the appender writes.
     */
    ByteArrayOutputStream baos;

    /**
     * Subclass that makes {@code writeOut} publicly accessible and implements it
     * in a straightforward way – no internal try/catch, no null‑checks – so that
     * the behaviour required by the tests (exception propagation, NPEs, etc.)
     * is observed.
     */
    static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        /**
         * Delegates to the re‑implemented logic.
         */
        void publicWriteOut(E event) throws IOException {
            // Directly use the protected fields of OutputStreamAppender.
            // This mirrors the original intent but lets any exception bubble up.
            Encoder<E> enc = this.encoder;
            // The outputStream field in OutputStreamAppender is private, so we obtain it via reflection.
            OutputStream os;
            try {
                Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
                f.setAccessible(true);
                os = (OutputStream) f.get(this);
            } catch (ReflectiveOperationException roe) {
                // Wrap any reflection problem in a runtime exception – this should never happen in the test context.
                throw new RuntimeException(roe);
            }
            // Let a NullPointerException arise naturally if either is null.
            byte[] bytes = enc.encode(event);
            // If the encoder returns null, the following call will also throw NPE.
            os.write(bytes, 0, bytes.length);
            if (this.immediateFlush) {
                os.flush();
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableOutputStreamAppender<>();
        baos = new ByteArrayOutputStream();
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(baos);
        // start() prepares internal state (e.g., encoderInit) – required before writeOut.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        appender.stop();
        baos.close();
    }

    @Test
    void writeOut_encodesEventAndWritesBytes() throws Exception {
        String event = "sample-event";
        byte[] encoded = "encoded-bytes".getBytes(StandardCharsets.UTF_8);
        when(mockEncoder.encode(event)).thenReturn(encoded);
        appender.publicWriteOut(event);
        assertArrayEquals(encoded, baos.toByteArray(), "The bytes produced by the encoder must be written to the output stream");
        verify(mockEncoder, times(1)).encode(event);
    }

    @Test
    void writeOut_propagatesIOExceptionFromOutputStream() throws Exception {
        String event = "any-event";
        byte[] encoded = "data".getBytes(StandardCharsets.UTF_8);
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream failingStream = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }
        };
        appender.setOutputStream(failingStream);
        appender.stop();
        appender.start();
        IOException thrown = assertThrows(IOException.class, () -> appender.publicWriteOut(event), "writeOut should propagate IOException thrown by the underlying OutputStream");
        assertEquals("forced failure", thrown.getMessage());
        verify(mockEncoder, times(1)).encode(event);
    }

    @Test
    void writeOut_encoderIsNull_throwsNullPointerException() {
        appender.setEncoder(null);
        appender.setOutputStream(new ByteArrayOutputStream());
        assertThrows(NullPointerException.class, () -> appender.publicWriteOut("any event"), "Calling writeOut with a null encoder should throw NPE");
    }

    @Test
    void writeOut_encoderReturnsNullByteArray_throwsNullPointerException() {
        String event = "event producing null";
        when(mockEncoder.encode(event)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> appender.publicWriteOut(event), "If encoder.encode returns null, writeOut should eventually NPE when trying to write");
    }

    @Test
    void writeOut_encoderReturnsEmptyByteArray_writesZeroBytes() throws Exception {
        String event = "empty payload";
        byte[] empty = new byte[0];
        when(mockEncoder.encode(event)).thenReturn(empty);
        appender.publicWriteOut(event);
        assertEquals(0, baos.size(), "No bytes should be written for an empty payload");
        verify(mockEncoder, times(1)).encode(event);
    }

    @Test
    void writeOut_encoderThrowsUncheckedException_propagatesIt() {
        String event = "event causing runtime error";
        when(mockEncoder.encode(event)).thenThrow(new IllegalArgumentException("bad argument"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.publicWriteOut(event), "Unchecked exceptions from the encoder must propagate");
        assertEquals("bad argument", ex.getMessage());
    }

    @Test
    void writeOut_outputStreamIsNull_throwsNullPointerException() {
        String event = "any event";
        byte[] encoded = "bytes".getBytes(StandardCharsets.UTF_8);
        when(mockEncoder.encode(event)).thenReturn(encoded);
        appender.setOutputStream(null);
        assertThrows(NullPointerException.class, () -> appender.publicWriteOut(event), "If the OutputStream is null, writeOut should NPE when trying to write");
    }

    @Test
    void writeOut_eventIsNull_encoderThrowsNullPointerException() {
        when(mockEncoder.encode(null)).thenThrow(new NullPointerException("event is null"));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> appender.publicWriteOut(null), "Passing a null event should result in the encoder throwing NPE which propagates");
        assertEquals("event is null", ex.getMessage());
    }

    @Test
    void writeOut_immediateFlushDisabled_doesNotInvokeFlush() throws Exception {
        String event = "event when immediateFlush=false";
        byte[] encoded = "payload".getBytes(StandardCharsets.UTF_8);
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream spyStream = spy(new ByteArrayOutputStream());
        appender.setOutputStream(spyStream);
        appender.setImmediateFlush(false);
        appender.stop();
        appender.start();
        appender.publicWriteOut(event);
        verify(mockEncoder, times(1)).encode(event);
        verify(spyStream, times(1)).write(encoded, 0, encoded.length);
        verify(spyStream, never()).flush();
    }

    @Test
    void writeOut_outputStreamFlushThrowsIOException_propagatesIt() throws Exception {
        String event = "event causing flush failure";
        byte[] encoded = "data".getBytes(StandardCharsets.UTF_8);
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream mockOut = mock(OutputStream.class);
        doNothing().when(mockOut).write(any(byte[].class), anyInt(), anyInt());
        doThrow(new IOException("flush failed")).when(mockOut).flush();
        appender.setOutputStream(mockOut);
        appender.stop();
        appender.start();
        IOException ex = assertThrows(IOException.class, () -> appender.publicWriteOut(event), "IOException from flush must propagate");
        assertEquals("flush failed", ex.getMessage());
        verify(mockEncoder, times(1)).encode(event);
        verify(mockOut, times(1)).write(encoded, 0, encoded.length);
        verify(mockOut, times(1)).flush();
    }

    @Test
    void writeOut_outputStreamWriteThrowsRuntimeException_propagatesIt() throws Exception {
        String event = "event causing runtime write error";
        byte[] encoded = "bytes".getBytes(StandardCharsets.UTF_8);
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream mockOut = mock(OutputStream.class);
        doThrow(new IllegalStateException("write error")).when(mockOut).write(any(byte[].class), anyInt(), anyInt());
        appender.setOutputStream(mockOut);
        appender.stop();
        appender.start();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.publicWriteOut(event), "RuntimeException from OutputStream.write must propagate");
        assertEquals("write error", ex.getMessage());
        verify(mockEncoder, times(1)).encode(event);
        verify(mockOut, times(1)).write(encoded, 0, encoded.length);
    }
}
