package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.InputStream;

/**
 * Unit tests for {@link NonClosableInputStream}.
 *
 * The tests verify that:
 * <ul>
 *   <li>the overridden {@code close()} method does **nothing** (the underlying stream stays open)</li>
 *   <li>{@code realClose()} really closes the wrapped stream</li>
 *   <li>normal {@link InputStream} operations (read, available, skip, mark/reset) continue to work</li>
 *   <li>the constructor behaves as expected when passed a {@code null}</li>
 * </ul>
 */
public class NonClosableInputStreamTest {

    /**
     * Simple {@link InputStream} implementation that records whether {@code close()}
     * has been invoked and throws an {@link IOException} on any subsequent read
     * after being closed.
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
        public int available() throws IOException {
            if (closed) {
                throw new IOException("Stream already closed");
            }
            return data.length - pos;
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
     * Verify that the overridden {@code close()} method does **not** close the
     * wrapped stream. After invoking {@code close()} on the wrapper,
     * the underlying {@link RecordingInputStream} must still be readable.
     */
    @Test
    public void testCloseDoesNotCloseUnderlying() throws IOException {
        byte[] payload = "HelloWorld".getBytes("UTF-8");
        RecordingInputStream raw = new RecordingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        // Read a few bytes before calling close()
        assertEquals('H', wrapper.read());
        assertEquals('e', wrapper.read());

        // Invoke the no‑op close()
        wrapper.close();

        // The underlying stream must still be open
        assertFalse("Underlying stream should not be marked as closed", raw.isClosed());

        // Continue reading the rest of the bytes
        byte[] remaining = new byte[payload.length - 2];
        int readCount = wrapper.read(remaining);
        assertEquals(remaining.length, readCount);
        String rest = new String(remaining, "UTF-8");
        assertEquals("lloWorld", rest);

        // End of stream
        assertEquals(-1, wrapper.read());
    }

    /**
     * Verify that {@code realClose()} really forwards the call to the wrapped
     * stream's {@code close()} implementation. After calling {@code realClose()}
     * any further read must fail with an {@link IOException}.
     */
    @Test
    public void testRealCloseActuallyCloses() throws IOException {
        byte[] payload = "ABC".getBytes("UTF-8");
        RecordingInputStream raw = new RecordingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        // Normal read before closing
        assertEquals('A', wrapper.read());

        // Real close the stream
        wrapper.realClose();

        // Underlying stream must now be marked closed
        assertTrue("Underlying stream should be closed after realClose()", raw.isClosed());

        // Any further operation should throw IOException
        try {
            wrapper.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("closed"));
        }

        try {
            wrapper.available();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // Expected
        }
    }

    /**
     * Ensure that other {@link InputStream} behaviours (available, skip,
     * mark/reset) continue to work both before and after invoking the no‑op
     * {@code close()}.
     */
    @Test
    public void testOtherOperationsRemainFunctional() throws IOException {
        byte[] payload = "1234567890".getBytes("UTF-8");
        RecordingInputStream raw = new RecordingInputStream(payload);
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        // available()
        assertEquals(payload.length, wrapper.available());

        // skip()
        long skipped = wrapper.skip(5);
        assertEquals(5L, skipped);
        assertEquals('6', wrapper.read());

        // mark/reset
        wrapper.mark(100);
        assertEquals('7', wrapper.read());
        wrapper.reset();
        assertEquals('7', wrapper.read());

        // invoke the no‑op close and verify the above still works
        wrapper.close();

        // after close, read remaining bytes
        StringBuilder sb = new StringBuilder();
        int b;
        while ((b = wrapper.read()) != -1) {
            sb.append((char) b);
        }
        assertEquals("8910", sb.toString());
    }

    /**
     * The constructor of {@link NonClosableInputStream} is package‑private.
     * Passing {@code null} to it should result in a {@link NullPointerException}
     * from the superclass {@link FilterInputStream} constructor.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNull() {
        new NonClosableInputStream(null);
    }

    /**
     * Verify that calling {@code realClose()} multiple times does not cause
     * unexpected exceptions and that the underlying stream stays closed.
     */
    @Test
    public void testRealCloseIdempotent() throws IOException {
        RecordingInputStream raw = new RecordingInputStream(new byte[] {1, 2, 3});
        NonClosableInputStream wrapper = new NonClosableInputStream(raw);

        wrapper.realClose(); // first close
        assertTrue(raw.isClosed());

        // second call should be harmless – the underlying stream's close()
        // method is allowed to be called multiple times.
        wrapper.realClose();

        // Still closed, and any read must fail.
        try {
            wrapper.read();
            fail("Expected IOException after second realClose()");
        } catch (IOException e) {
            // Expected
        }
    }
}
