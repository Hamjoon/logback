package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link NonClosableInputStream}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal behaviour of {@code close()} (it must NOT close the wrapped stream).</li>
 *   <li>Behaviour of {@code realClose()} (it must delegate to the wrapped stream).</li>
 *   <li>Edge cases such as multiple {@code close()} calls, null wrapped streams,
 *       and wrapped streams that throw on {@code close()}.</li>
 * </ul>
 */
public class NonClosableInputStreamTest {

    /**
     * Helper InputStream that throws an {@link IOException} when {@code close()}
     * is invoked. Used to verify that {@code realClose()} propagates the exception.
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

    /**
     * Verify that the overridden {@code close()} does nothing – the underlying
     * stream stays readable after the call.
     */
    @Test
    public void testCloseDoesNotCloseUnderlyingStream() throws IOException {
        byte[] data = "hello".getBytes("UTF-8");
        InputStream base = new ByteArrayInputStream(data);
        NonClosableInputStream nci = new NonClosableInputStream(base);

        // invoke the no‑op close
        nci.close();

        // the stream must still be readable
        byte[] buf = new byte[data.length];
        int read = nci.read(buf);
        assertEquals("All bytes should be read", data.length, read);
        assertArrayEquals("Content must match original", data, buf);
    }

    /**
     * Verify that {@code realClose()} really closes the wrapped stream – any
     * subsequent read must throw an {@link IOException}.
     */
    @Test(expected = IOException.class)
    public void testRealCloseClosesUnderlyingStream() throws IOException {
        byte[] data = "world".getBytes("UTF-8");
        InputStream base = new ByteArrayInputStream(data);
        NonClosableInputStream nci = new NonClosableInputStream(base);

        // realClose should close the underlying ByteArrayInputStream
        nci.realClose();

        // any further operation must fail
        nci.read();
    }

    /**
     * Multiple invocations of the no‑op {@code close()} must not affect the
     * ability to read from the stream.
     */
    @Test
    public void testMultipleCloseCalls() throws IOException {
        byte[] data = "repeat".getBytes("UTF-8");
        InputStream base = new ByteArrayInputStream(data);
        NonClosableInputStream nci = new NonClosableInputStream(base);

        nci.close();
        nci.close(); // second call – still a no‑op
        nci.close();

        // Stream must still be readable
        byte[] buf = new byte[data.length];
        int read = nci.read(buf);
        assertEquals(data.length, read);
        assertArrayEquals(data, buf);
    }

    /**
     * Calling {@code close()} (no‑op) followed by {@code realClose()} must still
     * close the underlying stream.
     */
    @Test(expected = IOException.class)
    public void testRealCloseAfterNoOpClose() throws IOException {
        byte[] data = "mix".getBytes("UTF-8");
        InputStream base = new ByteArrayInputStream(data);
        NonClosableInputStream nci = new NonClosableInputStream(base);

        nci.close();      // no‑op
        nci.realClose(); // should really close

        // any further read must fail
        nci.read();
    }

    /**
     * The constructor accepts a {@code null} wrapped stream (package‑private),
     * but invoking {@code realClose()} on such an instance should result in a
     * {@link NullPointerException} because {@code FilterInputStream.close()}
     * dereferences the wrapped stream.
     */
    @Test(expected = NullPointerException.class)
    public void testRealCloseWithNullWrappedStream() throws IOException {
        NonClosableInputStream nci = new NonClosableInputStream(null);
        // No‑op close must be safe
        nci.close();

        // realClose should attempt to delegate and therefore NPE
        nci.realClose();
    }

    /**
     * If the wrapped {@link InputStream} throws an {@link IOException} when
     * {@code close()} is called, {@code realClose()} must propagate that
     * exception unchanged.
     */
    @Test
    public void testRealClosePropagatesIOException() {
        InputStream throwing = new ThrowingCloseInputStream();
        NonClosableInputStream nci = new NonClosableInputStream(throwing);

        try {
            nci.realClose();
            fail("Expected IOException to be thrown by realClose()");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("forced close failure"));
        }
    }
}
