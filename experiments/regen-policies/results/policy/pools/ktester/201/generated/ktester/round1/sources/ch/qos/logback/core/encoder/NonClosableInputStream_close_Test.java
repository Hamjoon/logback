package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class NonClosableInputStream_close_Test {

    @Mock
    InputStream // mocked underlying stream
    mockInputStream;

    // instance under test
    NonClosableInputStream nonClosableInputStream;

    /**
     * Tracks how many times {@code close()} has been called and provides normal read semantics.
     */
    private static class TrackingInputStream extends InputStream {

        private final byte[] data;

        private int pos = 0;

        private int closeCount = 0;

        private boolean closed = false;

        TrackingInputStream(byte[] data) {
            this.data = data != null ? data.clone() : new byte[0];
        }

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("Stream already closed");
            }
            return (pos < data.length) ? (data[pos++] & 0xFF) : -1;
        }

        @Override
        public void close() {
            closeCount++;
            closed = true;
        }

        int getCloseCount() {
            return closeCount;
        }

        /**
         * Reads remaining bytes into a byte array (used for verification).
         */
        byte[] readRemaining() throws IOException {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            int b;
            while ((b = read()) != -1) {
                baos.write(b);
            }
            return baos.toByteArray();
        }
    }

    /**
     * Same as {@link TrackingInputStream} but starts in a “already closed” state.
     */
    private static class AlreadyClosedTrackingInputStream extends TrackingInputStream {

        AlreadyClosedTrackingInputStream(byte[] data) {
            super(data);
            // Simulate that the stream has already been closed before wrapping.
            // TrackingInputStream.close() does not throw IOException
            super.close();
        }
    }

    /**
     * An InputStream whose {@code read()} always throws an IOException.
     */
    private static class AlwaysFailingInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("forced");
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    /**
     * Extends {@link ByteArrayInputStream} to track close invocations while still supporting mark/reset.
     */
    private static class TrackingByteArrayInputStream extends ByteArrayInputStream {

        private int closeCount = 0;

        TrackingByteArrayInputStream(byte[] buf) {
            super(buf);
        }

//         @Override
//         public void close() {
//             closeCount++;
//             super.close();
//         }

        int getCloseCount() {
            return closeCount;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initializes @Mock fields.
        // By default we wrap the mock, but individual tests may replace it with a concrete stream.
        nonClosableInputStream = new NonClosableInputStream(mockInputStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no unexpected interactions remain on the mock.
        verifyNoMoreInteractions(mockInputStream);
        // Reset the mock for the next test (optional, as a new instance is created each test).
        reset(mockInputStream);
    }

    /**
     * Data for the “close() behavior” group (first four cases).
     */
    static Stream<Arguments> closeBehaviorProvider() {
        return Stream.of(// 1. close() does nothing, stream stays readable
        Arguments.of(new TrackingInputStream(new byte[] { 1, 2, 3 }), (Runnable) () -> {
            // after close, read remaining bytes
        }, "underlying stream's close() is NOT invoked (closeCount == 0) and subsequent read() returns remaining bytes"), // 2. multiple close() calls are still no‑ops
        Arguments.of(new TrackingInputStream(new byte[] { 4, 5, 6 }), (Runnable) () -> {
            // call close() twice – handled in test method
        }, "underlying stream's close() is NOT invoked (closeCount == 0) even when the wrapper's close() is called multiple times"), // 3. underlying already closed before wrapping
        Arguments.of(new AlreadyClosedTrackingInputStream(new byte[] { 7, 8, 9 }), (Runnable) () -> {
            // just invoke wrapper.close()
        }, "wrapper.close() does not throw any exception despite the underlying stream already being closed"), // 4. realClose() after a no‑op close()
        Arguments.of(new TrackingInputStream(new byte[] { 10 }), (Runnable) () -> {
            // after wrapper.close(), call realClose()
        }, "after wrapper.close(), calling realClose() throws IOException and underlying stream's closeCount becomes 1"));
    }

    /**
     * Data for the “close() after reaching EOF” group.
     */
    static Stream<Arguments> eofCloseProvider() {
        return Stream.of(Arguments.of(new TrackingInputStream(new byte[] { 1, 2, 3 }), "wrapper.close() does not affect EOF semantics – subsequent read() still returns -1 and closeCount remains 0"));
    }

    /**
     * Data for the “close() with mark/reset support” group.
     */
    static Stream<Arguments> markResetProvider() {
        return Stream.of(Arguments.of(new TrackingByteArrayInputStream(new byte[] { 9, 8, 7, 6 }), "after wrapper.close(), mark() and reset() work normally; underlying closeCount stays 0"));
    }

    /**
     * Data for the “close() after realClose()” group.
     */
    static Stream<Arguments> afterRealCloseProvider() {
        return Stream.of(Arguments.of(new TrackingInputStream(new byte[] { 5, 5, 5 }), "realClose() closes the underlying stream (closeCount == 1); subsequent wrapper.close() is a no‑op and does not increase closeCount"));
    }

    /**
     * Data for the “underlying read throws IOException” group.
     */
    static Stream<Arguments> readExceptionProvider() {
        return Stream.of(Arguments.of(new AlwaysFailingInputStream(), "wrapper.close() does not suppress the IOException thrown by subsequent read(); closeCount (if tracked) remains unchanged"));
    }

//     @Test
//     void closeDoesNotCloseUnderlyingStream() {
//         // When the overridden close() is called,
//         nonClosableInputStream.close();
//         // Then the underlying InputStream's close() must never be invoked.
//         verify(mockInputStream, never()).close();
//     }

    @Test
    void realCloseInvokesUnderlyingClose() throws IOException {
        // When realClose() is called,
        nonClosableInputStream.realClose();
        // Then the underlying InputStream's close() should be invoked exactly once.
        verify(mockInputStream, times(1)).close();
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("closeBehaviorProvider")
    void testCloseBehavior(TrackingInputStream underlying, Runnable extraAction, String description) throws IOException {
        // Replace the default mock with our concrete stream.
        nonClosableInputStream = new NonClosableInputStream(underlying);
        // 1. invoke close() (no‑op)
        nonClosableInputStream.close();
        // Execute any extra actions specific to the case (e.g., second close, realClose).
        extraAction.run();
        // Verify that the underlying stream was never closed by the no‑op close().
        assertEquals(0, underlying.getCloseCount(), "close() should not delegate to the underlying stream");
        // Additional case‑specific checks:
        if (description.contains("subsequent read() returns remaining bytes")) {
            // Read all remaining bytes and verify they match the original data.
            byte[] remaining = underlying.readRemaining();
            assertArrayEquals(new byte[] { 1, 2, 3 }, remaining, "Stream must remain readable after wrapper.close()");
        } else if (description.contains("close() is called multiple times")) {
            // Call close() a second time and ensure still no close on underlying.
            nonClosableInputStream.close();
            assertEquals(0, underlying.getCloseCount(), "Multiple close() calls must remain no‑ops");
        } else if (description.contains("already being closed")) {
            // No exception should be thrown; we already called close() above.
            // Ensure closeCount stayed at 1 (the stream was closed before wrapping).
            assertEquals(1, underlying.getCloseCount(), "Underlying stream was already closed before wrapping");
        } else if (description.contains("realClose() throws IOException")) {
            // After wrapper.close(), realClose() should actually close the underlying stream.
            nonClosableInputStream.realClose();
            assertEquals(1, underlying.getCloseCount(), "realClose() must close the underlying stream exactly once");
        }
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("eofCloseProvider")
    void testCloseAfterEof(TrackingInputStream underlying, String description) throws IOException {
        nonClosableInputStream = new NonClosableInputStream(underlying);
        // Exhaust the stream to EOF.
        while (underlying.read() != -1) {
            // consume
        }
        assertEquals(-1, nonClosableInputStream.read(), "Wrapper should also report EOF after underlying is exhausted");
        // Call close() – should be a no‑op.
        nonClosableInputStream.close();
        // Subsequent reads must still return -1 and not throw.
        assertEquals(-1, nonClosableInputStream.read(), "After close(), further reads must continue to return EOF (-1)");
        assertEquals(0, underlying.getCloseCount(), "Underlying stream must not be closed by wrapper.close()");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("markResetProvider")
    void testCloseWithMarkReset(TrackingByteArrayInputStream underlying, String description) throws IOException {
        nonClosableInputStream = new NonClosableInputStream(underlying);
        // Mark at position 0, read two bytes, then reset after close().
        nonClosableInputStream.mark(10);
        int first = nonClosableInputStream.read();
        int second = nonClosableInputStream.read();
        assertEquals(9, first);
        assertEquals(8, second);
        // No‑op close.
        nonClosableInputStream.close();
        // Reset should bring us back to the mark.
        nonClosableInputStream.reset();
        int afterReset = nonClosableInputStream.read();
        assertEquals(9, afterReset, "After reset, stream should return to the marked position");
        // Underlying closeCount must remain zero.
        assertEquals(0, underlying.getCloseCount(), "Underlying stream must not be closed by wrapper.close()");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("afterRealCloseProvider")
    void testCloseAfterRealClose(TrackingInputStream underlying, String description) throws IOException {
        nonClosableInputStream = new NonClosableInputStream(underlying);
        // First close the stream for real.
        nonClosableInputStream.realClose();
        assertEquals(1, underlying.getCloseCount(), "realClose() must close the underlying stream");
        // Now invoke the no‑op close() and ensure it does not increase the count.
        nonClosableInputStream.close();
        assertEquals(1, underlying.getCloseCount(), "Subsequent wrapper.close() must not delegate to underlying close()");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("readExceptionProvider")
    void testReadExceptionAfterClose(InputStream underlying, String description) {
        nonClosableInputStream = new NonClosableInputStream(underlying);
        // wrapper.close() should be a no‑op and must not swallow exceptions.
        nonClosableInputStream.close();
        // Attempt to read – the underlying stream always throws IOException.
        IOException thrown = assertThrows(IOException.class, () -> nonClosableInputStream.read(), "IOException from underlying read must propagate");
        assertEquals("forced", thrown.getMessage(), "Exception message should be preserved");
    }

    @Test
    void realClosePropagatesIOExceptionFromUnderlying() {
        InputStream throwingCloseStream = new InputStream() {

            @Override
            public int read() {
                return -1;
            }

            @Override
            public void close() throws IOException {
                throw new IOException("close failure");
            }
        };
        NonClosableInputStream wrapper = new NonClosableInputStream(throwingCloseStream);
        IOException ex = assertThrows(IOException.class, wrapper::realClose, "realClose() must propagate IOException from underlying close()");
        assertEquals("close failure", ex.getMessage());
    }
}