package ch.qos.logback.core.encoder;

import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import static org.junit.Assert.*;

public class NonClosableInputStreamTest {

    /**
     * List of public methods in {@link NonClosableInputStream}
     *
     * <ul>
     *   <li>void close()</li>
     *   <li>void realClose() throws IOException</li>
     * </ul>
     */

    /**
     * Helper method to create a NonClosableInputStream wrapping the given byte array.
     */
    private NonClosableInputStream createStream(byte[] data) {
        InputStream delegate = new ByteArrayInputStream(data);
        return new NonClosableInputStream(delegate);
    }

    /**
     * Basic test: calling {@code close()} on NonClosableInputStream must NOT close the
     * underlying stream. After the no‑op close we should still be able to read data.
     */
    @Test
    public void testCloseDoesNotCloseUnderlying() throws IOException {
        byte[] payload = "hello".getBytes("UTF-8");
        NonClosableInputStream nci = createStream(payload);

        // invoke the overridden close (no‑op)
        nci.close();

        // Stream should still be readable
        byte[] buffer = new byte[5];
        int read = nci.read(buffer);
        assertEquals(5, read);
        assertArrayEquals(payload, buffer);
    }

    /**
     * Basic test: {@code realClose()} must delegate to the super implementation and
     * actually close the wrapped stream. After a realClose any further read should
     * return -1 (EOF) or throw IOException depending on the underlying implementation.
     */
    @Test
    public void testRealCloseClosesUnderlying() throws IOException {
        byte[] payload = "world".getBytes("UTF-8");
        NonClosableInputStream nci = createStream(payload);

        // realClose should close the underlying ByteArrayInputStream
        nci.realClose();

        // After real close the stream is closed; reading should return -1
        int read = nci.read();
        assertEquals(-1, read);
    }

    /**
     * Edge case: calling {@code close()} multiple times must still be a no‑op and must
     * never affect the ability to read from the underlying stream.
     */
    @Test
    public void testMultipleCloseCallsAreNoOp() throws IOException {
        byte[] payload = "repeat".getBytes("UTF-8");
        NonClosableInputStream nci = createStream(payload);

        nci.close();
        nci.close(); // second call
        nci.close(); // third call

        // Stream should still be readable
        byte[] buffer = new byte[6];
        int read = nci.read(buffer);
        assertEquals(6, read);
        assertArrayEquals(payload, buffer);
    }

    /**
     * Edge case: calling {@code realClose()} after a no‑op {@code close()} must still close
     * the underlying stream.
     */
    @Test
    public void testRealCloseAfterNoOpClose() throws IOException {
        byte[] payload = "mix".getBytes("UTF-8");
        NonClosableInputStream nci = createStream(payload);

        nci.close(); // no‑op
        nci.realClose(); // actual close

        int read = nci.read();
        assertEquals(-1, read);
    }

    /**
     * Edge case: calling {@code realClose()} on a stream whose underlying {@code close()}
     * throws an {@link IOException}. The exception must propagate.
     */
    @Test(expected = IOException.class)
    public void testRealClosePropagatesIOException() throws IOException {
        // Create an InputStream that throws IOException on close()
        InputStream faulty = new InputStream() {
            @Override
            public int read() throws IOException {
                return -1; // EOF – not relevant for this test
            }

            @Override
            public void close() throws IOException {
                throw new IOException("forced failure");
            }
        };

        NonClosableInputStream nci = new NonClosableInputStream(faulty);
        // This should throw the IOException from the delegate's close()
        nci.realClose();
    }

    /**
     * Edge case: after {@code realClose()} has been called, invoking the no‑op {@code close()}
     * must not re‑open the stream or cause any exception.
     */
    @Test
    public void testCloseAfterRealCloseDoesNotReopen() throws IOException {
        byte[] payload = "final".getBytes("UTF-8");
        NonClosableInputStream nci = createStream(payload);

        nci.realClose(); // actually close the delegate
        // Now invoke the overridden close (no‑op). It should not throw.
        nci.close();

        // Stream should remain closed
        int read = nci.read();
        assertEquals(-1, read);
    }

    /**
     * Verify that the constructor correctly stores the delegate stream. This is indirectly
     * validated by the functional tests above, but we add an explicit sanity check.
     */
    @Test
    public void testConstructorStoresDelegate() throws IOException {
        byte[] data = {1, 2, 3, 4};
        NonClosableInputStream nci = createStream(data);

        // Read the whole content to ensure the delegate is correctly wired
        byte[] buf = new byte[4];
        int totalRead = 0;
        int r;
        while ((r = nci.read(buf, totalRead, buf.length - totalRead)) != -1) {
            totalRead += r;
        }
        assertEquals(4, totalRead);
        assertArrayEquals(data, buf);
    }
}
