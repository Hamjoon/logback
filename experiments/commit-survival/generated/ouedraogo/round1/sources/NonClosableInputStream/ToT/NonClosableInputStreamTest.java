package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Unit tests for {@link NonClosableInputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a valid underlying stream.</li>
 *   <li>The overridden {@code close()} method – it must NOT close the underlying stream.</li>
 *   <li>The {@code realClose()} method – it must delegate to {@code FilterInputStream.close()}
 *       and therefore close the underlying stream.</li>
 *   <li>Propagation of {@link IOException} from the underlying stream when {@code realClose()}
 *       is invoked.</li>
 *   <li>Repeated invocations of {@code close()} (no‑op) and {@code realClose()} (idempotent
 *       close behaviour).</li>
 *   <li>Behaviour when the underlying stream is {@code null} (the constructor is package‑private
 *       and does not guard against null; subsequent operations should throw NPE).</li>
 * </ul>
 */
public class NonClosableInputStreamTest {

    /**
     * Helper that creates a NonClosableInputStream wrapping a ByteArrayInputStream
     * containing the given bytes.
     */
    private NonClosableInputStream wrap(byte[] data) {
        InputStream delegate = new ByteArrayInputStream(data);
        return new NonClosableInputStream(delegate);
    }

    @Test
    public void testReadAfterNoOpClose() throws IOException {
        byte[] payload = "hello".getBytes("UTF-8");
        NonClosableInputStream nis = wrap(payload);

        // read a single byte, then invoke the no‑op close()
        int first = nis.read();
        assertEquals('h', first);
        nis.close(); // should do nothing

        // the stream must still be readable after the no‑op close
        byte[] remaining = new byte[payload.length - 1];
        int read = nis.read(remaining);
        assertEquals(remaining.length, read);
        assertArrayEquals("ello".getBytes("UTF-8"), remaining);
    }

    @Test
    public void testMultipleNoOpCloseCalls() throws IOException {
        NonClosableInputStream nis = wrap("abc".getBytes("UTF-8"));

        // call close() many times – none should affect the stream
        for (int i = 0; i < 5; i++) {
            nis.close();
        }

        // stream must still be usable
        byte[] buf = new byte[3];
        int read = nis.read(buf);
        assertEquals(3, read);
        assertArrayEquals("abc".getBytes("UTF-8"), buf);
    }

    @Test
    public void testRealCloseClosesUnderlyingStream() throws IOException {
        byte[] payload = "data".getBytes("UTF-8");
        NonClosableInputStream nis = wrap(payload);

        // the stream works before realClose()
        assertEquals('d', nis.read());

        // now really close it
        nis.realClose();

        // any further read must throw IOException (the underlying ByteArrayInputStream is closed)
        try {
            nis.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // expected
        }
    }

    @Test
    public void testRealCloseIsIdempotent() throws IOException {
        NonClosableInputStream nis = wrap("x".getBytes("UTF-8"));

        // first realClose succeeds
        nis.realClose();

        // second realClose should also succeed (no additional exception)
        nis.realClose();

        // still closed – any read throws
        try {
            nis.read();
            fail("Expected IOException after second realClose()");
        } catch (IOException ignored) {
        }
    }

    /**
     * Custom InputStream that throws a specific IOException when {@code close()} is called.
     */
    private static class ExplodingInputStream extends InputStream {
        private final IOException toThrow;

        ExplodingInputStream(IOException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public int read() throws IOException {
            return -1; // end of stream
        }

        @Override
        public void close() throws IOException {
            throw toThrow;
        }
    }

    @Test
    public void testRealClosePropagatesIOExceptionFromUnderlyingStream() {
        IOException expected = new IOException("boom");
        InputStream exploding = new ExplodingInputStream(expected);
        NonClosableInputStream nis = new NonClosableInputStream(exploding);

        try {
            nis.realClose();
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertSame("The propagated exception must be the original one", expected, e);
        }
    }

    @Test
    public void testConstructorWithNullUnderlyingCausesNPEOnOperation() {
        NonClosableInputStream nis = new NonClosableInputStream(null);

        // Any operation that touches the underlying stream should NPE
        try {
            nis.read();
            fail("Expected NullPointerException when reading from a stream with null delegate");
        } catch (NullPointerException ignored) {
        }

        try {
            nis.close(); // no‑op, should not NPE
        } catch (Exception e) {
            fail("close() should be safe even if delegate is null, but got: " + e);
        }

        try {
            nis.realClose(); // this will call super.close() which dereferences the delegate
            fail("Expected NullPointerException from realClose() with null delegate");
        } catch (NullPointerException ignored) {
        }
    }
}
