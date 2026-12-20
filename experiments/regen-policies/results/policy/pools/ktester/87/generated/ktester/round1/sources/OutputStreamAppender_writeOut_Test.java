package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import ch.qos.logback.core.encoder.Encoder;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_writeOut_Test {

    private TestableOutputStreamAppender<Object> appender;

    @Mock
    private Encoder<Object> mockEncoder;

    private ByteArrayOutputStream realOutputStream;

    /**
     * A concrete subclass that exposes the protected {@code writeOut} method for testing.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        void invokeWriteOut(E event) throws IOException {
            super.writeOut(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test.
        appender = new TestableOutputStreamAppender<>();
        // Use a real ByteArrayOutputStream so we can inspect the written bytes.
        realOutputStream = new ByteArrayOutputStream();
        appender.setOutputStream(realOutputStream);
        // Inject the mocked encoder.
        appender.setEncoder(mockEncoder);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to release any resources.
        appender.stop();
    }

    @Test
    void writeOut_encodesEventAndWritesBytes() throws Exception {
        // GIVEN
        Object event = new Object();
        byte[] encoded = "log-message".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        // WHEN
        appender.invokeWriteOut(event);
        // THEN
        // The output stream must contain exactly the encoded bytes.
        Assertions.assertArrayEquals(encoded, realOutputStream.toByteArray(), "The bytes written to the OutputStream should match the encoder output");
        // Verify that the encoder was called exactly once.
        verify(mockEncoder, times(1)).encode(event);
    }

    @Test
    void writeOut_propagatesIOExceptionFromOutputStream() throws Exception {
        // GIVEN
        Object event = new Object();
        byte[] encoded = "oops".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        // Replace the real output stream with a mock that throws IOException on write.
        OutputStream faultyStream = mock(OutputStream.class);
        doThrow(new IOException("forced")).when(faultyStream).write(any(byte[].class), anyInt(), anyInt());
        appender.setOutputStream(faultyStream);
        // WHEN / THEN
        IOException thrown = Assertions.assertThrows(IOException.class, () -> appender.invokeWriteOut(event), "writeOut should propagate IOException from the underlying OutputStream");
        Assertions.assertEquals("forced", thrown.getMessage());
        // Ensure encoder was still invoked before the exception.
        verify(mockEncoder, times(1)).encode(event);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encodesEventAndWritesBytes_andFlushesWhenImmediateFlushTrue() throws Exception {
        // GIVEN
        Object event = "sample event";
        byte[] encoded = "log-message".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        // Use a mock OutputStream to verify flush().
        OutputStream mockOut = mock(OutputStream.class);
        appender.setOutputStream(mockOut);
        // WHEN
        appender.invokeWriteOut(event);
        // THEN
        // Verify encoder interaction.
        verify(mockEncoder, times(1)).encode(event);
        // Verify that the whole byte array is written in a single call.
        verify(mockOut, times(1)).write(encoded, 0, encoded.length);
        // Verify that flush is performed because immediateFlush defaults to true.
        verify(mockOut, times(1)).flush();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderReturnsEmptyArray_writesZeroLength() throws Exception {
        // GIVEN
        Object event = "empty";
        byte[] empty = new byte[0];
        when(mockEncoder.encode(event)).thenReturn(empty);
        OutputStream mockOut = mock(OutputStream.class);
        appender.setOutputStream(mockOut);
        // WHEN
        appender.invokeWriteOut(event);
        // THEN
        verify(mockEncoder).encode(event);
        // The write method must be invoked with length 0.
        verify(mockOut).write(empty, 0, 0);
        // Flush should still happen (default immediateFlush = true).
        verify(mockOut).flush();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_nullEncoder_throwsNullPointerException() {
        // GIVEN
        appender.setEncoder(null);
        Object event = "any";
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class, () -> appender.invokeWriteOut(event), "writeOut should throw NPE when encoder is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderReturnsNull_throwsNullPointerException() {
        // GIVEN
        Object event = "null-bytes";
        when(mockEncoder.encode(event)).thenReturn(null);
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class, () -> appender.invokeWriteOut(event), "writeOut should throw NPE when encoder.encode returns null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderThrowsRuntimeException_propagates() {
        // GIVEN
        Object event = "exception";
        RuntimeException runtimeEx = new IllegalStateException("encoder failed");
        when(mockEncoder.encode(event)).thenThrow(runtimeEx);
        // WHEN / THEN
        IllegalStateException thrown = Assertions.assertThrows(IllegalStateException.class, () -> appender.invokeWriteOut(event), "writeOut must propagate RuntimeException from encoder");
        Assertions.assertSame(runtimeEx, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderThrowsIOException_propagates() throws Exception {
        // GIVEN
        Object event = "any-event";
        IOException ioEx = new IOException("encoder I/O error");
        when(mockEncoder.encode(event)).thenThrow(ioEx);
        // WHEN / THEN
        IOException thrown = Assertions.assertThrows(IOException.class, () -> appender.invokeWriteOut(event), "writeOut must propagate IOException from encoder");
        Assertions.assertSame(ioEx, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_outputStreamThrowsIOException_propagates() throws Exception {
        // GIVEN
        Object event = "io-error";
        byte[] encoded = "oops".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream faulty = mock(OutputStream.class);
        doThrow(new IOException("forced")).when(faulty).write(any(byte[].class), anyInt(), anyInt());
        appender.setOutputStream(faulty);
        // WHEN / THEN
        IOException thrown = Assertions.assertThrows(IOException.class, () -> appender.invokeWriteOut(event), "writeOut should propagate IOException from the underlying OutputStream");
        Assertions.assertEquals("forced", thrown.getMessage());
        verify(mockEncoder).encode(event);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_immediateFlushFalse_noFlush() throws Exception {
        // GIVEN
        appender.setImmediateFlush(false);
        Object event = "no-flush";
        byte[] encoded = "data".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream mockOut = mock(OutputStream.class);
        appender.setOutputStream(mockOut);
        // WHEN
        appender.invokeWriteOut(event);
        // THEN
        verify(mockOut).write(encoded, 0, encoded.length);
        verify(mockOut, never()).flush();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_concurrentCalls_lockPreventsInterleaving() throws Exception {
        // GIVEN
        Object ev1 = "first";
        Object ev2 = "second";
        byte[] bytes1 = "AAA".getBytes();
        byte[] bytes2 = "BBBB".getBytes();
        // Encoder returns different arrays depending on the event instance.
        when(mockEncoder.encode(ev1)).thenReturn(bytes1);
        when(mockEncoder.encode(ev2)).thenReturn(bytes2);
        // Use a mock OutputStream that records each write call.
        OutputStream mockOut = mock(OutputStream.class);
        List<byte[]> written = Collections.synchronizedList(new ArrayList<>());
        doAnswer((InvocationOnMock inv) -> {
            byte[] buf = inv.getArgument(0);
            int off = inv.getArgument(1);
            int len = inv.getArgument(2);
            byte[] copy = Arrays.copyOfRange(buf, off, off + len);
            written.add(copy);
            // Simulate a small delay to increase chance of contention.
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
        Thread t1 = new Thread(task1);
        Thread t2 = new Thread(task2);
        t1.start();
        t2.start();
        // Release both threads simultaneously.
        startLatch.countDown();
        // Wait for both to finish.
        Assertions.assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Both threads should finish");
        // THEN – we should have exactly two write calls, each with a whole array.
        Assertions.assertEquals(2, written.size(), "Two write calls expected");
        // Verify content (order is not important, but each array must be intact).
        List<byte[]> expected = Arrays.asList(bytes1, bytes2);
        Assertions.assertTrue(written.containsAll(expected), "Both byte arrays must be written without interleaving");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_nullEvent_propagatesNullPointerException() {
        // GIVEN
        when(mockEncoder.encode(null)).thenThrow(new NullPointerException("event is null"));
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class, () -> appender.invokeWriteOut(null), "writeOut should propagate NPE from encoder when event is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_encoderNotStarted_propagatesIllegalStateException() {
        // GIVEN
        Object event = "valid-event";
        when(mockEncoder.encode(event)).thenThrow(new IllegalStateException("encoder not started"));
        // WHEN / THEN
        IllegalStateException thrown = Assertions.assertThrows(IllegalStateException.class, () -> appender.invokeWriteOut(event), "writeOut must propagate IllegalStateException from a not‑started encoder");
        Assertions.assertEquals("encoder not started", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_nullOutputStream_throwsNullPointerException() {
        // GIVEN
        Object event = "any-event";
        byte[] encoded = "data".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        appender.setOutputStream(null);
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class, () -> appender.invokeWriteOut(event), "writeOut should throw NPE when outputStream is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeOut_flushThrowsIOException_propagates() throws Exception {
        // GIVEN
        Object event = "flush-fail-event";
        byte[] encoded = "payload".getBytes();
        when(mockEncoder.encode(event)).thenReturn(encoded);
        OutputStream mockOut = mock(OutputStream.class);
        // Write succeeds.
        doNothing().when(mockOut).write(any(byte[].class), anyInt(), anyInt());
        // Flush throws.
        doThrow(new IOException("flush failed")).when(mockOut).flush();
        appender.setOutputStream(mockOut);
        // WHEN / THEN
        IOException thrown = Assertions.assertThrows(IOException.class, () -> appender.invokeWriteOut(event), "writeOut must propagate IOException thrown by flush()");
        Assertions.assertEquals("flush failed", thrown.getMessage());
        // Verify that write was performed before the flush exception.
        verify(mockOut).write(encoded, 0, encoded.length);
        verify(mockOut).flush();
    }
}
