package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;

/**
 * Unit tests for {@link NonClosableInputStream}.
 *
 * The tests verify that:
 * <ul>
 *   <li>{@code close()} does **not** close the wrapped {@link InputStream}.</li>
 *   <li>{@code realClose()} delegates to {@link FilterInputStream#close()} and therefore
 *       closes the wrapped stream.</li>
 *   <li>Reading from the stream after a call to {@code close()} still works,
 *       while reading after {@code realClose()} throws {@link IOException}.</li>
 * </ul>
 *
 * A small custom {@link InputStream} implementation is used to detect when the
 * underlying stream has been closed.
 */
public class NonClosableInputStreamTest {

    /**
     * Simple {@link InputStream} that records whether {@code close()} has been
     * invoked and throws {@link IOException} on any read operation after it
     * has been closed.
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
                throw new IOException("Stream is closed");
            }
            return (pos < data.length) ? (data[pos++] & 0xFF) : -1;
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }

        /**
         * Returns {@code true} if {@code close()} has been called on this stream.
         */
        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testCloseDoesNotCloseUnderlyingStream() throws IOException {
        byte[] payload = "hello".getBytes("UTF-8");
        TrackingInputStream underlying = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Verify that the stream is initially open.
        assertFalse("Underlying stream should start open", underlying.isClosed());

        // Call the no‑op close() on the wrapper.
        wrapper.close();

        // The underlying stream must still be open.
        assertFalse("Underlying stream must remain open after wrapper.close()", underlying.isClosed());

        // Reading should succeed.
        byte[] buffer = new byte[5];
        int read = wrapper.read(buffer);
        assertEquals("Should read all bytes", payload.length, read);
        assertArrayEquals("Read bytes must match original payload", payload, buffer);
    }

    @Test
    public void testRealCloseClosesUnderlyingStream() throws IOException {
        byte[] payload = "world".getBytes("UTF-8");
        TrackingInputStream underlying = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Ensure the stream is open before realClose().
        assertFalse(underlying.isClosed());

        // Perform the real close.
        wrapper.realClose();

        // Underlying stream must now be marked as closed.
        assertTrue("Underlying stream must be closed after wrapper.realClose()", underlying.isClosed());

        // Any subsequent read must throw IOException.
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected exception.
        }
    }

    @Test
    public void testReadAfterCloseAndAfterRealClose() throws IOException {
        byte[] payload = "abcdef".getBytes("UTF-8");
        TrackingInputStream underlying = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Read first three bytes.
        byte[] firstPart = new byte[3];
        int n1 = wrapper.read(firstPart);
        assertEquals(3, n1);
        assertArrayEquals(new byte[] { 'a', 'b', 'c' }, firstPart);

        // Call wrapper.close() – should be a no‑op.
        wrapper.close();
        assertFalse("Underlying stream must stay open after wrapper.close()", underlying.isClosed());

        // Read the remaining three bytes.
        byte[] secondPart = new byte[3];
        int n2 = wrapper.read(secondPart);
        assertEquals(3, n2);
        assertArrayEquals(new byte[] { 'd', 'e', 'f' }, secondPart);

        // Now close for real.
        wrapper.realClose();
        assertTrue("Underlying stream must be closed after wrapper.realClose()", underlying.isClosed());

        // Any further read must fail.
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected.
        }
    }

    @Test
    public void testMultipleRealCloseCallsAreIdempotent() throws IOException {
        byte[] payload = "xyz".getBytes("UTF-8");
        TrackingInputStream underlying = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // First realClose()
        wrapper.realClose();
        assertTrue(underlying.isClosed());

        // Second call should not throw (our TrackingInputStream is idempotent).
        wrapper.realClose(); // no exception expected
        assertTrue(underlying.isClosed());

        // Verify that read still fails.
        try {
            wrapper.read();
            fail("Expected IOException after multiple realClose() calls");
        } catch (IOException e) {
            // Expected.
        }
    }

    @Test
    public void testConstructorWithByteArrayInputStream() throws IOException {
        // Use a standard ByteArrayInputStream as the delegate.
        byte[] data = "logback".getBytes("UTF-8");
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        NonClosableInputStream wrapper = new NonClosableInputStream(bais);

        // Normal read should work.
        byte[] buf = new byte[data.length];
        int read = wrapper.read(buf);
        assertEquals(data.length, read);
        assertArrayEquals(data, buf);

        // wrapper.close() must not affect the underlying ByteArrayInputStream (which is already at EOF anyway).
        wrapper.close();
        // realClose should also not cause any exception.
        wrapper.realClose();
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullThrowsNPEOnRead() throws IOException {
        // The FilterInputStream constructor accepts null, but any operation will NPE.
        NonClosableInputStream wrapper = new NonClosableInputStream(null);
        wrapper.read(); // should throw NPE
    }
}
