package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Public methods of {@link NonClosableInputStream}
 * ------------------------------------------------
 * 1. {@code public void close()}
 *    – Overrides {@link FilterInputStream#close()} and intentionally does nothing.
 *
 * 2. {@code public void realClose() throws IOException}
 *    – Calls {@code super.close()} which closes the wrapped {@link InputStream}.
 *
 * The class also has a package‑private constructor:
 * {@code NonClosableInputStream(InputStream is)}
 * which simply forwards the supplied stream to {@link FilterInputStream}.
 */
public class NonClosableInputStreamTest {

    /**
     * Helper InputStream that records whether {@code close()} has been called.
     */
    private static class TrackableInputStream extends InputStream {
        private final byte[] data;
        private int pos = 0;
        boolean closed = false;

        TrackableInputStream(byte[] data) {
            this.data = data != null ? data : new byte[0];
        }

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("Stream closed");
            }
            return (pos < data.length) ? (data[pos++] & 0xFF) : -1;
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }
    }

    /**
     * Helper InputStream whose {@code close()} always throws an {@link IOException}.
     */
    private static class ThrowingCloseInputStream extends InputStream {
        @Override
        public int read() throws IOException {
            return -1; // end of stream
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced close exception");
        }
    }

    /*** Basic functionality tests ***/

    @Test
    public void testCloseDoesNotCloseUnderlying() throws IOException {
        byte[] payload = "hello".getBytes("UTF-8");
        TrackableInputStream delegate = new TrackableInputStream(payload);
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        // invoke the overridden close – should be a no‑op
        ncis.close();

        // underlying stream must still be open
        assertFalse("Underlying stream should not be closed after NonClosableInputStream.close()", delegate.closed);

        // reading should succeed
        int firstByte = ncis.read();
        assertEquals("First byte must match original data", payload[0] & 0xFF, firstByte);
    }

    @Test
    public void testRealCloseClosesUnderlying() throws IOException {
        byte[] payload = "world".getBytes("UTF-8");
        TrackableInputStream delegate = new TrackableInputStream(payload);
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        // realClose should close the wrapped stream
        ncis.realClose();

        assertTrue("Underlying stream must be closed after realClose()", delegate.closed);

        // any further read should throw IOException
        try {
            ncis.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // expected
        }
    }

    @Test
    public void testReadDelegation() throws IOException {
        byte[] payload = "abc".getBytes("UTF-8");
        ByteArrayInputStream bais = new ByteArrayInputStream(payload);
        NonClosableInputStream ncis = new NonClosableInputStream(bais);

        // read bytes one by one and compare
        for (byte b : payload) {
            int read = ncis.read();
            assertEquals("Byte read must match underlying stream", b & 0xFF, read);
        }

        // end of stream
        assertEquals("Should return -1 at end of stream", -1, ncis.read());
    }

    /*** Edge‑case and exception handling tests ***/

    @Test
    public void testMultipleCloseCallsAreIdempotent() throws IOException {
        TrackableInputStream delegate = new TrackableInputStream(new byte[]{1, 2, 3});
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        // call close several times – none should affect the delegate
        ncis.close();
        ncis.close();
        ncis.close();

        assertFalse("Delegate must stay open after multiple close() calls", delegate.closed);
    }

    @Test
    public void testCloseAfterRealCloseDoesNotThrow() throws IOException {
        TrackableInputStream delegate = new TrackableInputStream(new byte[]{4, 5});
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        ncis.realClose();

        // after the stream is really closed, invoking the overridden close must still be safe
        ncis.close(); // should be a no‑op, not re‑throw

        // verify delegate is still marked as closed
        assertTrue(delegate.closed);
    }

    @Test
    public void testRealClosePropagatesIOExceptionFromUnderlying() {
        ThrowingCloseInputStream delegate = new ThrowingCloseInputStream();
        NonClosableInputStream ncis = new NonClosableInputStream(delegate);

        try {
            ncis.realClose();
            fail("Expected IOException to be propagated from underlying close()");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("forced close exception"));
        }
    }

    @Test
    public void testConstructorWithNullInputStream() {
        // The constructor accepts null (as FilterInputStream does), but any operation should NPE
        NonClosableInputStream ncis = new NonClosableInputStream(null);

        // close() should be safe (does nothing)
        ncis.close();

        // any read operation must throw NullPointerException
        try {
            ncis.read();
            fail("Expected NullPointerException when reading from a NonClosableInputStream with null delegate");
        } catch (NullPointerException e) {
            // expected
        }

        // realClose should also throw NPE because super.close() dereferences the null delegate
        try {
            ncis.realClose();
            fail("Expected NullPointerException from realClose() when delegate is null");
        } catch (NullPointerException e) {
            // expected
        } catch (IOException e) {
            fail("Did not expect an IOException here");
        }
    }
}
