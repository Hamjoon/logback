package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.InputStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link NonClosableInputStream}.
 *
 * <p>The tests verify that:
 * <ul>
 *   <li>{@code close()} does **not** close the wrapped {@link InputStream}.</li>
 *   <li>{@code realClose()} correctly forwards the close operation to the wrapped stream.</li>
 *   <li>Read operations behave normally before a real close and throw {@link IOException}
 *       after a real close.</li>
 *   <li>Repeated invocations of {@code close()} are harmless.</li>
 *   <li>Calling {@code realClose()} after an earlier {@code close()} still closes the
 *       underlying stream.</li>
 * </ul>
 *
 * <p>Only standard JDK classes and the public API of {@code NonClosableInputStream}
 * are used – no mocking frameworks or library‑specific subclasses are employed.
 */
public class NonClosableInputStreamTest {

    /**
     * A tiny {@link InputStream} implementation that records whether {@code close()}
     * has been invoked and throws {@link IOException} on any read after being closed.
     */
    private static class TrackingInputStream extends InputStream {
        private final byte[] data;
        private int pos = 0;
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
        public void close() throws IOException {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    /** Helper to create a fresh NonClosableInputStream wrapping a TrackingInputStream. */
    private NonClosableInputStream newWrappedStream(byte[] payload) {
        return new NonClosableInputStream(new TrackingInputStream(payload));
    }

    @Test
    public void testCloseDoesNotCloseUnderlyingStream() throws IOException {
        byte[] payload = {10, 20, 30};
        NonClosableInputStream ncis = newWrappedStream(payload);

        // Cast to access the underlying TrackingInputStream for verification
        TrackingInputStream underlying = (TrackingInputStream) ((FilterInputStream) ncis).in;

        // Ensure stream is initially open
        assertFalse("Underlying stream should start open", underlying.isClosed());

        // Invoke the overridden close (which does nothing)
        ncis.close();

        // The underlying stream must still be open
        assertFalse("Underlying stream must remain open after NonClosableInputStream.close()", underlying.isClosed());

        // Reading should still succeed
        assertEquals(10, ncis.read());
        assertEquals(20, ncis.read());
        assertEquals(30, ncis.read());
        assertEquals(-1, ncis.read()); // EOF
    }

    @Test
    public void testRealCloseClosesUnderlyingStream() throws IOException {
        byte[] payload = {1, 2, 3, 4};
        NonClosableInputStream ncis = newWrappedStream(payload);
        TrackingInputStream underlying = (TrackingInputStream) ((FilterInputStream) ncis).in;

        // Verify initial state
        assertFalse(underlying.isClosed());

        // Perform the real close
        ncis.realClose();

        // Underlying stream must now be marked as closed
        assertTrue("Underlying stream should be closed after realClose()", underlying.isClosed());

        // Any subsequent read must throw IOException
        try {
            ncis.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected exception
            assertThat(e.getMessage(), containsString("closed"));
        }
    }

    @Test
    public void testMultipleCloseCallsAreHarmless() throws IOException {
        byte[] payload = {5, 6};
        NonClosableInputStream ncis = newWrappedStream(payload);
        TrackingInputStream underlying = (TrackingInputStream) ((FilterInputStream) ncis).in;

        // Call close repeatedly
        ncis.close();
        ncis.close();
        ncis.close();

        // Underlying stream must still be open
        assertFalse(underlying.isClosed());

        // Reads should work normally
        assertEquals(5, ncis.read());
        assertEquals(6, ncis.read());
        assertEquals(-1, ncis.read());
    }

    @Test
    public void testRealCloseAfterNoOpCloseStillCloses() throws IOException {
        byte[] payload = {42};
        NonClosableInputStream ncis = newWrappedStream(payload);
        TrackingInputStream underlying = (TrackingInputStream) ((FilterInputStream) ncis).in;

        // First invoke the no‑op close
        ncis.close();
        assertFalse("Underlying should still be open after first close()", underlying.isClosed());

        // Then invoke realClose
        ncis.realClose();
        assertTrue("Underlying must be closed after realClose()", underlying.isClosed());

        // Verify that further reads fail
        try {
            ncis.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected
        }
    }

    @Test
    public void testReadBeforeAndAfterRealClose() throws IOException {
        byte[] payload = {9, 8, 7};
        NonClosableInputStream ncis = newWrappedStream(payload);
        TrackingInputStream underlying = (TrackingInputStream) ((FilterInputStream) ncis).in;

        // Read a single byte before closing
        assertEquals(9, ncis.read());

        // Real close now
        ncis.realClose();
        assertTrue(underlying.isClosed());

        // Remaining bytes must not be readable
        try {
            ncis.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected
        }
    }
}
