package ch.qos.logback.core.encoder;

import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;

public class NonClosableInputStreamTest {

    /**
     * Simple InputStream that records whether {@code close()} has been called
     * and throws an {@link IOException} on any read after being closed.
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

    /**
     * InputStream whose {@code close()} method always throws an {@link IOException}.
     */
    private static class ExceptionThrowingInputStream extends InputStream {
        @Override
        public int read() throws IOException {
            return -1; // EOF – content is irrelevant for this test
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced close exception");
        }
    }

    // -------------------------------------------------------------------------
    // 1. Public methods of NonClosableInputStream
    // -------------------------------------------------------------------------
    //   - void close()
    //   - void realClose() throws IOException
    // -------------------------------------------------------------------------

    /**
     * Verify that data can be read through the NonClosableInputStream just like
     * through the wrapped InputStream.
     */
    @Test
    public void testReadThrough() throws IOException {
        byte[] payload = "Hello, World!".getBytes("UTF-8");
        InputStream raw = new ByteArrayInputStream(payload);
        NonClosableInputStream nis = new NonClosableInputStream(raw);

        byte[] buffer = new byte[payload.length];
        int readBytes = nis.read(buffer);
        assertEquals("All bytes should be read", payload.length, readBytes);
        assertArrayEquals("Content must be identical", payload, buffer);
    }

    /**
     * The overridden {@code close()} must *ignore* the request – the underlying
     * stream stays open and further reads succeed.
     */
    @Test
    public void testCloseDoesNotCloseUnderlying() throws IOException {
        byte[] payload = "data".getBytes("UTF-8");
        TrackingInputStream underlying = new TrackingInputStream(payload);
        NonClosableInputStream nis = new NonClosableInputStream(underlying);

        // invoke the no‑op close()
        nis.close();
        assertFalse("Underlying stream must stay open after close()", underlying.isClosed());

        // a read after the no‑op close should still succeed
        int firstByte = nis.read();
        assertEquals("First byte must match original data", payload[0] & 0xFF, firstByte);
        assertFalse("Underlying stream must still be open after read", underlying.isClosed());
    }

    /**
     * {@code realClose()} must delegate to {@code super.close()}, actually
     * closing the wrapped stream.
     */
    @Test(expected = IOException.class)
    public void testRealCloseClosesUnderlying() throws IOException {
        byte[] payload = "abc".getBytes("UTF-8");
        TrackingInputStream underlying = new TrackingInputStream(payload);
        NonClosableInputStream nis = new NonClosableInputStream(underlying);

        // close the wrapper for real – this should close the underlying stream
        nis.realClose();
        assertTrue("Underlying stream should be marked as closed", underlying.isClosed());

        // any subsequent read must fail with IOException
        nis.read(); // <-- should throw
    }

    /**
     * Calling {@code close()} repeatedly must remain a no‑op and never affect the
     * underlying stream.
     */
    @Test
    public void testMultipleCloseCalls() throws IOException {
        TrackingInputStream underlying = new TrackingInputStream("xyz".getBytes("UTF-8"));
        NonClosableInputStream nis = new NonClosableInputStream(underlying);

        nis.close();
        nis.close();
        nis.close();

        assertFalse("Underlying stream must still be open after many close() calls", underlying.isClosed());

        // ensure we can still read data
        assertEquals('x', nis.read());
    }

    /**
     * If the wrapped stream throws an {@link IOException} from its own
     * {@code close()}, {@code realClose()} must propagate that exception.
     */
    @Test(expected = IOException.class)
    public void testRealClosePropagatesIOException() throws IOException {
        ExceptionThrowingInputStream broken = new ExceptionThrowingInputStream();
        NonClosableInputStream nis = new NonClosableInputStream(broken);

        // This should re‑throw the IOException from the wrapped stream
        nis.realClose();
    }

    /**
     * Construction with a {@code null} underlying stream should result in a
     * {@link NullPointerException} when an operation that dereferences the
     * delegate is performed.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullUnderlying() throws IOException {
        NonClosableInputStream nis = new NonClosableInputStream(null);
        // any call that touches the delegate triggers NPE
        nis.read();
    }
}
