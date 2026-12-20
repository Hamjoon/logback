package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * Unit tests for {@link NonClosableInputStream}.
 * The tests verify that:
 * <ul>
 *   <li>Calling {@code close()} on the wrapper does NOT close the underlying stream.</li>
 *   <li>The {@code realClose()} method delegates to the super implementation and actually closes the underlying stream.</li>
 *   <li>All read operations are correctly delegated to the underlying stream irrespective of the wrapper's {@code close()} calls.</li>
 * </ul>
 */
public class NonClosableInputStreamTest {

    /**
     * Simple {@link InputStream} implementation that records whether {@code close()}
     * has been invoked and throws {@link IOException} on any read after being closed.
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
    public void testCloseIsIgnoredByWrapper() throws IOException {
        byte[] payload = "Hello".getBytes("UTF-8");
        RecordingInputStream underlying = new RecordingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Invoke the overridden close() – it should do nothing.
        wrapper.close();

        // The underlying stream must remain open.
        assertFalse("Underlying stream should not be closed after wrapper.close()", underlying.isClosed());

        // Reading should still work normally.
        assertEquals('H', wrapper.read());
        assertEquals('e', wrapper.read());
    }

    @Test
    public void testRealCloseActuallyClosesUnderlying() throws IOException {
        byte[] payload = "World".getBytes("UTF-8");
        RecordingInputStream underlying = new RecordingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // First read a byte to ensure the stream is functional.
        assertEquals('W', wrapper.read());

        // Now invoke the realClose() method.
        wrapper.realClose();

        // The underlying stream must now be marked as closed.
        assertTrue("Underlying stream should be closed after wrapper.realClose()", underlying.isClosed());

        // Any subsequent read should throw an IOException.
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected outcome.
        }
    }

    @Test
    public void testReadDelegationBeforeAndAfterWrapperClose() throws IOException {
        byte[] payload = "ABC".getBytes("UTF-8");
        RecordingInputStream underlying = new RecordingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Normal read sequence.
        assertEquals('A', wrapper.read());

        // Call the no‑op close – should not affect the stream.
        wrapper.close();

        // Continue reading; data should be uninterrupted.
        assertEquals('B', wrapper.read());
        assertEquals('C', wrapper.read());

        // End of stream.
        assertEquals(-1, wrapper.read());
    }

    @Test
    public void testMultipleCloseCallsDoNotAffectState() throws IOException {
        byte[] payload = "XYZ".getBytes("UTF-8");
        RecordingInputStream underlying = new RecordingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Call close several times.
        wrapper.close();
        wrapper.close();
        wrapper.close();

        // Underlying still open.
        assertFalse(underlying.isClosed());

        // Read all data.
        assertEquals('X', wrapper.read());
        assertEquals('Y', wrapper.read());
        assertEquals('Z', wrapper.read());

        // Verify that realClose still works after many no‑op closes.
        wrapper.realClose();
        assertTrue(underlying.isClosed());
    }

    @Test
    public void testRealCloseAfterWrapperCloseBehavesCorrectly() throws IOException {
        byte[] payload = "12345".getBytes("UTF-8");
        RecordingInputStream underlying = new RecordingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Consume part of the stream.
        assertEquals('1', wrapper.read());
        assertEquals('2', wrapper.read());

        // Call the ignored close.
        wrapper.close();

        // Still able to read.
        assertEquals('3', wrapper.read());

        // Now perform realClose.
        wrapper.realClose();
        assertTrue(underlying.isClosed());

        // Subsequent read must fail.
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected.
        }
    }
}
