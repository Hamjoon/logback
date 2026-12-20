package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * Unit tests for {@link NonClosableInputStream}.
 * The tests verify that:
 * <ul>
 *   <li>{@code close()} does **not** close the wrapped InputStream.</li>
 *   <li>{@code realClose()} actually closes the wrapped InputStream.</li>
 *   <li>Reading works correctly before any close operation.</li>
 *   <li>Repeated invocations of {@code close()} and {@code realClose()} behave idempotently.</li>
 * </ul>
 */
public class NonClosableInputStreamTest {

    /**
     * Simple {@link InputStream} implementation that records whether {@code close()}
     * has been invoked and throws an {@link IOException} on any read after being closed.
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

    @Test
    public void testCloseDoesNotCloseUnderlying() throws IOException {
        byte[] payload = {10, 20, 30};
        TrackingInputStream raw = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        // Verify initial state: underlying stream not closed.
        assertFalse("Underlying stream should be open before any operation", raw.isClosed());

        // Read a byte to ensure the stream works.
        assertEquals(10, wrapper.read());

        // Invoke the overridden close() – it should be a no‑op.
        wrapper.close();

        // Underlying stream must still be open.
        assertFalse("close() on NonClosableInputStream must NOT close the wrapped stream", raw.isClosed());

        // Continue reading – should succeed.
        assertEquals(20, wrapper.read());
        assertEquals(30, wrapper.read());
        assertEquals(-1, wrapper.read()); // EOF
    }

    @Test
    public void testRealCloseClosesUnderlying() throws IOException {
        byte[] payload = {1, 2, 3, 4};
        TrackingInputStream raw = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        // Read a couple of bytes first.
        assertEquals(1, wrapper.read());
        assertEquals(2, wrapper.read());

        // Now invoke realClose – this should delegate to the super implementation
        // and close the wrapped stream.
        wrapper.realClose();

        // The underlying stream must be marked as closed.
        assertTrue("realClose() should close the wrapped stream", raw.isClosed());

        // Any further read must throw IOException.
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected exception.
            assertEquals("Stream already closed", e.getMessage());
        }
    }

    @Test
    public void testMultipleCloseInvocationsAreIdempotent() throws IOException {
        byte[] payload = {5, 6};
        TrackingInputStream raw = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        // Call close() several times – should remain a no‑op.
        wrapper.close();
        wrapper.close();
        wrapper.close();

        // Underlying stream must still be open.
        assertFalse(raw.isClosed());

        // Read remaining data – should work.
        assertEquals(5, wrapper.read());
        assertEquals(6, wrapper.read());

        // Now call realClose() twice.
        wrapper.realClose();
        // Second call should not throw – closing an already‑closed stream is allowed.
        wrapper.realClose();

        // Underlying stream must be closed.
        assertTrue(raw.isClosed());

        // Subsequent reads must fail.
        try {
            wrapper.read();
            fail("Expected IOException after second realClose()");
        } catch (IOException e) {
            // Expected.
        }
    }

    @Test
    public void testReadAfterCloseThenRealClose() throws IOException {
        byte[] payload = {42};
        TrackingInputStream raw = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        // Close the wrapper (no‑op) – stream stays open.
        wrapper.close();
        assertFalse(raw.isClosed());

        // Read the only byte.
        assertEquals(42, wrapper.read());

        // At this point we are at EOF; reading again returns -1.
        assertEquals(-1, wrapper.read());

        // Now perform realClose – underlying stream becomes closed.
        wrapper.realClose();
        assertTrue(raw.isClosed());

        // Any further read must throw IOException.
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected.
        }
    }
}
