package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link NonClosableInputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour of {@code close()} – it must NOT close the wrapped stream.</li>
 *   <li>Behaviour of {@code realClose()} – it must delegate to {@code FilterInputStream.close()}
 *       and therefore really close the wrapped stream.</li>
 *   <li>Edge cases such as multiple invocations and exception propagation from the
 *       underlying stream’s {@code close()} method.</li>
 * </ul>
 *
 * The test class lives in the same package as {@code NonClosableInputStream} so it can
 * invoke the package‑private constructor.
 */
public class NonClosableInputStreamTest {

    /**
     * Helper {@link InputStream} that records whether {@code close()} has been called.
     */
    private static class RecordingInputStream extends InputStream {
        private boolean closed = false;
        private final byte[] data;
        private int pos = 0;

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

    /**
     * Helper {@link InputStream} whose {@code close()} always throws an {@link IOException}.
     */
    private static class ThrowingCloseInputStream extends InputStream {
        @Override
        public int read() throws IOException {
            return -1; // end‑of‑stream
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced close failure");
        }
    }

    /*** 1. Test that the overridden {@code close()} does nothing to the wrapped stream. ***/
    @Test
    public void testCloseDoesNotCloseUnderlyingStream() throws IOException {
        byte[] payload = "test".getBytes("UTF-8");
        RecordingInputStream delegate = new RecordingInputStream(payload);
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        // invoke the overridden close – should be a no‑op
        ncis.close();

        // the delegate must still be open
        assertFalse("Delegate should not be marked as closed after NonClosableInputStream.close()", delegate.isClosed());

        // reading must still succeed
        int firstByte = ncis.read();
        assertEquals("First byte must match original data", payload[0] & 0xFF, firstByte);
    }

    /*** 2. Test that {@code realClose()} really closes the underlying stream. ***/
    @Test
    public void testRealCloseClosesUnderlyingStream() throws IOException {
        byte[] payload = "abc".getBytes("UTF-8");
        RecordingInputStream delegate = new RecordingInputStream(payload);
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        // first, verify the stream works before realClose
        assertEquals(payload[0] & 0xFF, ncis.read());

        // now really close it
        ncis.realClose();

        // delegate must be closed
        assertTrue("Delegate should be marked as closed after realClose()", delegate.isClosed());

        // subsequent read should fail with IOException
        try {
            ncis.read();
            fail("Reading after realClose() should throw IOException");
        } catch (IOException e) {
            // expected
            assertThat(e.getMessage(), anyOf(containsString("closed"), containsString("Stream already closed")));
        }
    }

    /*** 3. Test that {@code realClose()} propagates an IOException thrown by the wrapped stream. ***/
    @Test
    public void testRealClosePropagatesIOExceptionFromDelegate() {
        ThrowingCloseInputStream delegate = new ThrowingCloseInputStream();
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        try {
            ncis.realClose();
            fail("realClose() should propagate IOException from the delegate");
        } catch (IOException e) {
            assertEquals("forced close failure", e.getMessage());
        }
    }

    /*** 4. Edge case: calling close() multiple times must remain a no‑op. ***/
    @Test
    public void testMultipleCloseCallsAreIdempotent() throws IOException {
        RecordingInputStream delegate = new RecordingInputStream(new byte[] {1, 2, 3});
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        ncis.close(); // first call – no‑op
        ncis.close(); // second call – still no‑op
        ncis.close(); // third call

        assertFalse("Delegate must stay open after repeated close() calls", delegate.isClosed());

        // ensure we can still read the whole payload
        assertEquals(1, ncis.read());
        assertEquals(2, ncis.read());
        assertEquals(3, ncis.read());
        assertEquals(-1, ncis.read()); // EOF
    }

    /*** 5. Edge case: calling realClose() after a no‑op close() still closes the delegate. ***/
    @Test
    public void testRealCloseAfterNoOpCloseClosesDelegate() throws IOException {
        RecordingInputStream delegate = new RecordingInputStream(new byte[] {9});
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        // no‑op close first
        ncis.close();
        assertFalse("Delegate should still be open after no‑op close()", delegate.isClosed());

        // now really close
        ncis.realClose();
        assertTrue("Delegate must be closed after realClose()", delegate.isClosed());

        // reading now must fail
        try {
            ncis.read();
            fail("Reading after realClose() must throw IOException");
        } catch (IOException expected) {
            // ok
        }
    }

    /*** 6. Verify that the constructor correctly forwards the supplied InputStream. ***/
    @Test
    public void testConstructorWrapsSuppliedStream() throws IOException {
        ByteArrayInputStream raw = new ByteArrayInputStream(new byte[] {42, 43});
        NonClosableInputStream ncis = new NonClosableInputStream(raw);

        // read through the wrapper – should get the same bytes
        assertEquals(42, ncis.read());
        assertEquals(43, ncis.read());
        assertEquals(-1, ncis.read());
    }
}
