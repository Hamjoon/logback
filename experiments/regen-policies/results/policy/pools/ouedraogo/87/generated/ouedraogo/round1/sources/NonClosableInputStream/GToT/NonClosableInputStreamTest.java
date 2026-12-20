package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link NonClosableInputStream}.
 *
 * <p>The class under test is a very small wrapper around another {@link InputStream}
 * that deliberately ignores calls to {@code close()} while still exposing a
 * {@code realClose()} method that really closes the wrapped stream.</p>
 *
 * <p>The tests are organised as follows:</p>
 * <ul>
 *   <li>Extraction of the public API (two public methods).</li>
 *   <li>Basic functionality tests for each method.</li>
 *   <li>Edge‑case &amp; exception tests (multiple close calls, behaviour after a real close,
 *       and verification that the wrapper really does ignore the normal {@code close()} call).</li>
 * </ul>
 */
public class NonClosableInputStreamTest {

    /**
     * Simple {@link InputStream} implementation that records whether it has been closed
     * and throws an {@link IOException} on any read operation after being closed.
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

    // -------------------------------------------------------------------------
    // Public API extraction (for documentation / sanity‑check)
    // -------------------------------------------------------------------------
    // 1. public void close()               – overridden, does nothing.
    // 2. public void realClose() throws IOException – delegates to super.close().

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    /**
     * Verify that calling {@code close()} on {@link NonClosableInputStream}
     * does **not** close the underlying stream.
     */
    @Test
    public void testCloseDoesNotCloseUnderlying() throws IOException {
        byte[] payload = "hello".getBytes("UTF-8");
        TrackingInputStream raw = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        // Invoke the overridden close – it should be a no‑op.
        wrapper.close();

        // The underlying stream must still be open.
        assertFalse("Underlying stream should remain open after wrapper.close()", raw.isClosed());

        // Reading should still work and return the original bytes.
        for (byte b : payload) {
            int read = wrapper.read();
            assertEquals("Byte read after wrapper.close()", b & 0xFF, read);
        }
        // End of stream
        assertEquals(-1, wrapper.read());
    }

    /**
     * Verify that {@code realClose()} really closes the wrapped stream.
     */
    @Test
    public void testRealCloseClosesUnderlying() throws IOException {
        byte[] payload = "world".getBytes("UTF-8");
        TrackingInputStream raw = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        // Normal close should not affect the underlying stream.
        wrapper.close();
        assertFalse(raw.isClosed());

        // Real close must close the underlying stream.
        wrapper.realClose();
        assertTrue("Underlying stream should be closed after wrapper.realClose()", raw.isClosed());

        // Any subsequent read must fail with IOException.
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected path.
        }
    }

    // -------------------------------------------------------------------------
    // Edge‑case & exception tests
    // -------------------------------------------------------------------------

    /**
     * Calling {@code close()} repeatedly must remain a no‑op and never close the
     * underlying stream.
     */
    @Test
    public void testCloseIdempotent() throws IOException {
        TrackingInputStream raw = new TrackingInputStream(new byte[]{1, 2, 3});
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        wrapper.close();
        wrapper.close(); // second call
        wrapper.close(); // third call

        assertFalse("Underlying stream must stay open after multiple wrapper.close()", raw.isClosed());
    }

    /**
     * Calling {@code realClose()} multiple times should not throw an exception
     * (the underlying stream's {@code close()} is idempotent in our test helper)
     * and the stream stays closed.
     */
    @Test
    public void testRealCloseIdempotent() throws IOException {
        TrackingInputStream raw = new TrackingInputStream(new byte[]{9, 8, 7});
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        wrapper.realClose();
        assertTrue(raw.isClosed());

        // Second call – should be safe and leave the stream closed.
        wrapper.realClose();
        assertTrue(raw.isClosed());
    }

    /**
     * Ensure that after a normal {@code close()} the wrapper can still be
     * {@code realClose()}d and that the underlying stream is closed exactly once.
     */
    @Test
    public void testCloseThenRealClose() throws IOException {
        TrackingInputStream raw = new TrackingInputStream(new byte[]{5, 6});
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        wrapper.close(); // no‑op
        assertFalse(raw.isClosed());

        wrapper.realClose(); // actual close
        assertTrue(raw.isClosed());

        // Attempting another realClose must not change the closed flag or throw.
        wrapper.realClose();
        assertTrue(raw.isClosed());
    }

    /**
     * Verify that the wrapper behaves correctly when the underlying stream
     * throws an {@link IOException} during its own {@code close()}.
     *
     * <p>We achieve this by using a custom {@link InputStream} whose {@code close()}
     * always throws.</p>
     */
    @Test
    public void testRealClosePropagatesIOException() {
        InputStream exploding = new InputStream() {
            @Override public int read() { return -1; }
            @Override public void close() throws IOException {
                throw new IOException("boom");
            }
        };

        NonClosableInputStream wrapper = new NonClosableInputStream(exploding);

        try {
            wrapper.realClose();
            fail("Expected IOException to be propagated from underlying close()");
        } catch (IOException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
