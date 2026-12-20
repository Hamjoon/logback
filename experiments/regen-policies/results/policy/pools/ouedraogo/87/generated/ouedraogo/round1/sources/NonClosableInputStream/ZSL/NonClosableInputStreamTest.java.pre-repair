package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * Unit tests for {@link NonClosableInputStream}.
 *
 * The tests verify that:
 * <ul>
 *   <li>The overridden {@code close()} method does **not** close the wrapped stream.</li>
 *   <li>The {@code realClose()} method delegates to {@code FilterInputStream.close()} and
 *       therefore closes the wrapped stream.</li>
 *   <li>Read operations are correctly delegated to the underlying stream.</li>
 *   <li>Multiple invocations of {@code close()} keep the wrapped stream open.</li>
 * </ul>
 */
public class NonClosableInputStreamTest {

    /**
     * Simple {@link InputStream} implementation that records whether {@code close()}
     * has been called and optionally throws {@link IOException} after being closed.
     */
    private static class TrackingInputStream extends InputStream {
        private final byte[] data;
        private int pos = 0;
        boolean closed = false;

        TrackingInputStream(byte[] data) {
            this.data = data != null ? data.clone() : new byte[0];
        }

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("Stream already closed");
            }
            if (pos >= data.length) {
                return -1;
            }
            return data[pos++] & 0xFF;
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            if (closed) {
                throw new IOException("Stream already closed");
            }
            if (b == null) {
                throw new NullPointerException();
            }
            if (off < 0 || len < 0 || off + len > b.length) {
                throw new IndexOutOfBoundsException();
            }
            if (pos >= data.length) {
                return -1;
            }
            int bytesToCopy = Math.min(len, data.length - pos);
            System.arraycopy(data, pos, b, off, bytesToCopy);
            pos += bytesToCopy;
            return bytesToCopy;
        }
    }

    @Test
    public void closeDoesNotCloseUnderlyingStream() throws IOException {
        TrackingInputStream underlying = new TrackingInputStream(new byte[]{1, 2, 3});
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Invoke the overridden close – it should be a no‑op.
        wrapper.close();

        // The underlying stream must remain open.
        assertFalse("Underlying stream should not be closed by wrapper.close()", underlying.closed);

        // Verify that normal read still works.
        assertEquals("First byte should be readable after wrapper.close()", 1, wrapper.read());
    }

    @Test
    public void realCloseClosesUnderlyingStream() throws IOException {
        TrackingInputStream underlying = new TrackingInputStream(new byte[]{4, 5});
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Real close should delegate to super.close() and close the underlying stream.
        wrapper.realClose();

        assertTrue("Underlying stream should be closed after wrapper.realClose()", underlying.closed);

        // Subsequent read must fail with IOException.
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException expected) {
            // Expected path.
        }
    }

    @Test
    public void multipleCloseCallsDoNotCloseUnderlying() throws IOException {
        TrackingInputStream underlying = new TrackingInputStream(new byte[]{9});
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Call close several times – none should affect the underlying stream.
        wrapper.close();
        wrapper.close();
        wrapper.close();

        assertFalse("Underlying stream should stay open after multiple wrapper.close()", underlying.closed);

        // Verify normal reading still works.
        assertEquals(9, wrapper.read());
        assertEquals(-1, wrapper.read()); // EOF
    }

    @Test
    public void readDelegatesCorrectly() throws IOException {
        byte[] payload = {10, 20, 30};
        TrackingInputStream underlying = new TrackingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        byte[] buf = new byte[3];
        int bytesRead = wrapper.read(buf);
        assertEquals("Should read exactly three bytes", 3, bytesRead);
        assertArrayEquals("Buffer content must match underlying data", payload, buf);
    }

    @Test
    public void readAfterCloseThenRealCloseBehavior() throws IOException {
        TrackingInputStream underlying = new TrackingInputStream(new byte[]{42});
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Normal read before any close.
        assertEquals(42, wrapper.read());

        // wrapper.close() does nothing – stream stays open.
        wrapper.close();
        assertFalse("Underlying should still be open after wrapper.close()", underlying.closed);

        // Now perform realClose.
        wrapper.realClose();
        assertTrue("Underlying should be closed after wrapper.realClose()", underlying.closed);

        // Any further read must throw.
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException expected) {
            // Expected.
        }
    }
}
