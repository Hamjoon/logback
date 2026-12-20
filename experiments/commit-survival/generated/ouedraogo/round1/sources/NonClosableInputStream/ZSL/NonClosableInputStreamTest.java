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
 *   <li>Reading works exactly like the wrapped {@link InputStream}.</li>
 *   <li>{@code close()} does **not** close the underlying stream.</li>
 *   <li>{@code realClose()} delegates to {@code super.close()} and therefore really closes the wrapped stream.</li>
 *   <li>Multiple invocations of {@code close()} are safe and idempotent.</li>
 * </ul>
 */
public class NonClosableInputStreamTest {

    /**
     * Simple {@link InputStream} implementation that records whether {@code close()}
     * has been called and supplies a predictable byte sequence.
     */
    private static class RecordingInputStream extends InputStream {
        private final byte[] data;
        private int pos = 0;
        private boolean closed = false;

        RecordingInputStream(byte[] data) {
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
        public int read(byte[] b, int off, int len) throws IOException {
            if (closed) {
                throw new IOException("Stream is closed");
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

        @Override
        public void close() throws IOException {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testReadSingleBytes() throws IOException {
        byte[] payload = "HelloWorld".getBytes("UTF-8");
        RecordingInputStream raw = new RecordingInputStream(payload);
        NonClosableInputStream nci = new NonClosableInputStream(raw);

        // Read each byte and verify it matches the source.
        for (byte expected : payload) {
            int read = nci.read();
            assertEquals("Byte read should match the underlying data", expected & 0xFF, read);
        }

        // End of stream should be -1.
        assertEquals(-1, nci.read());
        // Underlying stream should also be at EOF but not closed.
        assertFalse("Underlying stream must not be closed after normal reads", raw.isClosed());
    }

    @Test
    public void testReadIntoBuffer() throws IOException {
        byte[] payload = "JUnitTesting".getBytes("UTF-8");
        RecordingInputStream raw = new RecordingInputStream(payload);
        NonClosableInputStream nci = new NonClosableInputStream(raw);

        byte[] buffer = new byte[4];
        int totalRead = 0;
        int read;
        while ((read = nci.read(buffer, 0, buffer.length)) != -1) {
            // Verify that the bytes copied into the buffer match the source slice.
            for (int i = 0; i < read; i++) {
                assertEquals(payload[totalRead + i] & 0xFF, buffer[i] & 0xFF);
            }
            totalRead += read;
        }
        assertEquals("All bytes must be read", payload.length, totalRead);
        assertFalse("Underlying stream must stay open after buffered reads", raw.isClosed());
    }

    @Test
    public void testCloseDoesNotCloseUnderlyingStream() throws IOException {
        byte[] payload = "CloseTest".getBytes("UTF-8");
        RecordingInputStream raw = new RecordingInputStream(payload);
        NonClosableInputStream nci = new NonClosableInputStream(raw);

        // Invoke the overridden close (which should be a no‑op).
        nci.close();

        // The underlying stream must still be usable.
        assertFalse("Underlying stream should not be marked as closed after NonClosableInputStream.close()", raw.isClosed());

        // Reading after the no‑op close must still succeed.
        int firstByte = nci.read();
        assertEquals(payload[0] & 0xFF, firstByte);
        assertFalse("Underlying stream must stay open after read post‑close", raw.isClosed());
    }

    @Test
    public void testRealCloseClosesUnderlyingStream() throws IOException {
        byte[] payload = "RealClose".getBytes("UTF-8");
        RecordingInputStream raw = new RecordingInputStream(payload);
        NonClosableInputStream nci = new NonClosableInputStream(raw);

        // Real close should delegate to FilterInputStream.close() which calls underlying close().
        nci.realClose();

        assertTrue("Underlying stream must be marked as closed after realClose()", raw.isClosed());

        // Subsequent reads must fail with IOException.
        try {
            nci.read();
            fail("Reading after realClose() should throw IOException");
        } catch (IOException expected) {
            // Expected path.
        }
    }

    @Test
    public void testMultipleCloseCallsAreIdempotent() throws IOException {
        byte[] payload = "Idempotent".getBytes("UTF-8");
        RecordingInputStream raw = new RecordingInputStream(payload);
        NonClosableInputStream nci = new NonClosableInputStream(raw);

        // Call close() several times – it should remain a no‑op.
        nci.close();
        nci.close();
        nci.close();

        assertFalse("Underlying stream must still be open after multiple close() calls", raw.isClosed());

        // Verify that we can still read after the repeated no‑op closes.
        int first = nci.read();
        assertEquals(payload[0] & 0xFF, first);
    }

    @Test
    public void testCloseAfterRealCloseHasNoEffect() throws IOException {
        byte[] payload = "AfterRealClose".getBytes("UTF-8");
        RecordingInputStream raw = new RecordingInputStream(payload);
        NonClosableInputStream nci = new NonClosableInputStream(raw);

        // First really close the stream.
        nci.realClose();
        assertTrue(raw.isClosed());

        // Now invoke the overridden close – it should not throw and should not resurrect the stream.
        nci.close();

        // Still closed, further reads must fail.
        try {
            nci.read();
            fail("Reading after realClose() followed by close() must still throw IOException");
        } catch (IOException expected) {
            // Expected.
        }
    }
}
