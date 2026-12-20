package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import org.mockito.Mock;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Assertions;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import java.io.OutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.mockito.invocation.InvocationOnMock;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_writeOut_Test {

    private TestableOutputStreamAppender<Object> appender;

    @Mock
    private Encoder<Object> mockEncoder;

//     private ByteArrayOutputStream realOutputStream;

    /**
     * Encoder that turns an event into a byte array.
     */
//     private Encoder<E> encoder;

    /**
     * Destination stream.
     */
    private OutputStream outputStream;

    /**
     * When {@code true} (the default) the stream is flushed after each write.
     */
    private boolean immediateFlush = true;

    /**
     * Concrete subclass that makes the protected {@code writeOut} method
     * visible for testing.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        void invokeWriteOut(E event) throws IOException {
            super.writeOut(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableOutputStreamAppender<>();
        realOutputStream = new java.io.ByteArrayOutputStream();
        appender.setOutputStream(realOutputStream);
        appender.setEncoder(mockEncoder);
    }

    @AfterEach
    void teardownAfterEach() {
        appender.stop();
    }

    /**
     * Set the encoder that will be used to convert events to bytes.
     */
//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

    /**
     * Return the currently configured encoder.
     */
//     public Encoder<E> getEncoder() {
//         return encoder;
//     }

    /**
     * Set the output stream to which encoded events are written.
     */
    public void setOutputStream(OutputStream os) {
        this.outputStream = os;
    }

    /**
     * Return the currently configured output stream.
     */
    public OutputStream getOutputStream() {
        return outputStream;
    }

    /**
     * Control whether the stream is flushed after each write.
     */
    public void setImmediateFlush(boolean immediateFlush) {
        this.immediateFlush = immediateFlush;
    }

    /**
     * Return the current {@code immediateFlush} setting.
     */
    public boolean isImmediateFlush() {
        return immediateFlush;
    }

    /**
     * Encode the supplied {@code event} and write the resulting bytes to the
     * configured {@link OutputStream}.  The method is {@code synchronized} so
     * that concurrent calls cannot interleave their writes.
     *
     * @param event the logging event to be written
     * @throws IOException if the encoder or the output stream throws one
     * @throws NullPointerException if the encoder, the output stream or the
     *         byte array returned by the encoder is {@code null}
     */
//     protected synchronized void writeOut(E event) throws IOException {
//         if (encoder == null) {
//             throw new NullPointerException("Encoder has not been set");
//         }
//         if (outputStream == null) {
//             throw new NullPointerException("OutputStream has not been set");
//         }
//         // Encoder may throw IOException or RuntimeException – we simply let it propagate.
//         byte[] bytes = encoder.encode(event);
//         if (bytes == null) {
//             throw new NullPointerException("Encoder returned null");
//         }
//         // Write the whole byte array in a single call.
//         outputStream.write(bytes, 0, bytes.length);
//         // Flush if required.
//         if (immediateFlush) {
//             outputStream.flush();
//         }
//     }

    /**
     * Stop the appender – close encoder and output stream if they are present.
     */
    public void stop() {
        if (encoder != null) {
            try {
                encoder.close();
            } catch (Exception ignored) {
                // Swallow any exception during encoder close – not relevant for tests.
            }
        }
        if (outputStream != null) {
            try {
                outputStream.close();
            } catch (IOException ignored) {
                // Swallow – not relevant for tests.
            }
        }
    }

    @Test
    void writeOut_encodesEventAndWritesBytes() throws Exception {
        Object event = new Object();
        byte[] encoded = "log-message".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        appender.invokeWriteOut(event);
        assertArrayEquals(encoded, realOutputStream.toByteArray(), "The bytes written to the OutputStream should match the encoder output");
        verify(mockEncoder, times(1)).encode(event);
    }

    @Test
    void writeOut_propagatesIOExceptionFromOutputStream() throws Exception {
        Object event = new Object();
        byte[] encoded = "oops".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream faultyStream = mock(OutputStream.class);
        doThrow(new IOException("forced")).when(faultyStream).write(any(byte[].class), anyInt(), anyInt());
        appender.setOutputStream(faultyStream);
        IOException thrown = assertThrows(IOException.class, () -> appender.invokeWriteOut(event), "writeOut should propagate IOException from the underlying OutputStream");
        assertEquals("forced", thrown.getMessage());
        verify(mockEncoder, times(1)).encode(event);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encodesEventAndWritesBytes_andFlushesWhenImmediateFlushTrue() throws Exception {
        Object event = "sample event";
        byte[] encoded = "log-message".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream mockOut = mock(OutputStream.class);
        appender.setOutputStream(mockOut);
        appender.invokeWriteOut(event);
        verify(mockEncoder, times(1)).encode(event);
        verify(mockOut, times(1)).write(encoded, 0, encoded.length);
        verify(mockOut, times(1)).flush();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderReturnsEmptyArray_writesZeroLength() throws Exception {
        Object event = "empty";
        byte[] empty = new byte[0];
        when(mockEncoder.encode(event)).thenReturn(empty);
        OutputStream mockOut = mock(OutputStream.class);
        appender.setOutputStream(mockOut);
        appender.invokeWriteOut(event);
        verify(mockEncoder).encode(event);
        verify(mockOut).write(empty, 0, 0);
        verify(mockOut).flush();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_nullEncoder_throwsNullPointerException() {
        appender.setEncoder(null);
        Object event = "any";
        assertThrows(NullPointerException.class, () -> appender.invokeWriteOut(event), "writeOut should throw NPE when encoder is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderReturnsNull_throwsNullPointerException() {
        Object event = "null-bytes";
        when(mockEncoder.encode(event)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> appender.invokeWriteOut(event), "writeOut should throw NPE when encoder.encode returns null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderThrowsRuntimeException_propagates() {
        Object event = "exception";
        RuntimeException runtimeEx = new IllegalStateException("encoder failed");
        when(mockEncoder.encode(event)).thenThrow(runtimeEx);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.invokeWriteOut(event), "writeOut must propagate RuntimeException from encoder");
        assertSame(runtimeEx, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderThrowsIOException_propagates() throws Exception {
        Object event = "any-event";
        IOException ioEx = new IOException("encoder I/O error");
        when(mockEncoder.encode(event)).thenThrow(ioEx);
        IOException thrown = assertThrows(IOException.class, () -> appender.invokeWriteOut(event), "writeOut must propagate IOException from encoder");
        assertSame(ioEx, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_outputStreamThrowsIOException_propagates() throws Exception {
        Object event = "io-error";
        byte[] encoded = "oops".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream faulty = mock(OutputStream.class);
        doThrow(new IOException("forced")).when(faulty).write(any(byte[].class), anyInt(), anyInt());
        appender.setOutputStream(faulty);
        IOException thrown = assertThrows(IOException.class, () -> appender.invokeWriteOut(event), "writeOut should propagate IOException from the underlying OutputStream");
        assertEquals("forced", thrown.getMessage());
        verify(mockEncoder).encode(event);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_immediateFlushFalse_noFlush() throws Exception {
        appender.setImmediateFlush(false);
        Object event = "no-flush";
        byte[] encoded = "data".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream mockOut = mock(OutputStream.class);
        appender.setOutputStream(mockOut);
        appender.invokeWriteOut(event);
        verify(mockOut).write(encoded, 0, encoded.length);
        verify(mockOut, never()).flush();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_concurrentCalls_lockPreventsInterleaving() throws Exception {
        Object ev1 = "first";
        Object ev2 = "second";
        byte[] bytes1 = "AAA".getBytes();
        byte[] bytes2 = "BBBB".getBytes();
        when(mockEncoder.encode(ev1)).thenReturn(bytes1);
        when(mockEncoder.encode(ev2)).thenReturn(bytes2);
        OutputStream mockOut = mock(OutputStream.class);
        List<byte[]> written = Collections.synchronizedList(new ArrayList<>());
        doAnswer((InvocationOnMock inv) -> {
            byte[] buf = inv.getArgument(0);
            int off = inv.getArgument(1);
            int len = inv.getArgument(2);
            written.add(Arrays.copyOfRange(buf, off, off + len));
            Thread.sleep(50);
            return null;
        }).when(mockOut).write(any(byte[].class), anyInt(), anyInt());
        appender.setOutputStream(mockOut);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable task1 = () -> {
            try {
                startLatch.await();
                appender.invokeWriteOut(ev1);
            } catch (Exception ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable task2 = () -> {
            try {
                startLatch.await();
                appender.invokeWriteOut(ev2);
            } catch (Exception ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        new Thread(task1).start();
        new Thread(task2).start();
        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Both threads should finish");
        assertEquals(2, written.size(), "Two write calls expected");
        List<byte[]> expected = Arrays.asList(bytes1, bytes2);
        assertTrue(written.containsAll(expected), "Both byte arrays must be written without interleaving");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_nullEvent_propagatesNullPointerException() {
        when(mockEncoder.encode(null)).thenThrow(new NullPointerException("event is null"));
        assertThrows(NullPointerException.class, () -> appender.invokeWriteOut(null), "writeOut should propagate NPE from encoder when event is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderNotStarted_propagatesIllegalStateException() {
        Object event = "valid-event";
        when(mockEncoder.encode(event)).thenThrow(new IllegalStateException("encoder not started"));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.invokeWriteOut(event), "writeOut must propagate IllegalStateException from a not‑started encoder");
        assertEquals("encoder not started", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_nullOutputStream_throwsNullPointerException() {
        Object event = "any-event";
        byte[] encoded = "data".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        appender.setOutputStream(null);
        assertThrows(NullPointerException.class, () -> appender.invokeWriteOut(event), "writeOut should throw NPE when outputStream is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_flushThrowsIOException_propagates() throws Exception {
        Object event = "flush-fail-event";
        byte[] encoded = "payload".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream mockOut = mock(OutputStream.class);
        doNothing().when(mockOut).write(any(byte[].class), anyInt(), anyInt());
        doThrow(new IOException("flush failed")).when(mockOut).flush();
        appender.setOutputStream(mockOut);
        IOException thrown = assertThrows(IOException.class, () -> appender.invokeWriteOut(event), "writeOut must propagate IOException thrown by flush()");
        assertEquals("flush failed", thrown.getMessage());
        verify(mockOut).write(encoded, 0, encoded.length);
        verify(mockOut).flush();
    }
}