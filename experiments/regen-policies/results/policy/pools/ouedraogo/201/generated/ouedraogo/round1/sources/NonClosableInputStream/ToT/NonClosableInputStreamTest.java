package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * Comprehensive JUnit‑4 test suite for {@link NonClosableInputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a valid {@link java.io.InputStream}.</li>
 *   <li>Construction with {@code null} (expected {@link NullPointerException}).</li>
 *   <li>The no‑op {@code close()} – the wrapped stream must stay open.</li>
 *   <li>The {@code realClose()} method – the wrapped stream must be really closed.</li>
 *   <li>Repeated invocations of {@code close()} and {@code realClose()}.</li>
 *   <li>Interaction between {@code close()} followed by {@code realClose()}.</li>
 * </ul>
 */
public class NonClosableInputStreamTest {

    /** Helper that creates a NonClosableInputStream around a known byte array. */
    private NonClosableInputStream wrap(byte[] data) {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        return new NonClosableInputStream(bais);
    }

    /** The underlying stream must stay open after calling {@code close()}. */
    @Test
    public void testCloseDoesNotCloseUnderlyingStream() throws IOException {
        byte[] payload = {10, 20, 30, 40};
        NonClosableInputStream nci = wrap(payload);

        // read first byte – normal operation
        assertEquals(10, nci.read());

        // invoke the overridden no‑op close()
        nci.close();

        // stream must still be readable
        assertEquals(20, nci.read());
        assertEquals(30, nci.read());
        assertEquals(40, nci.read());

        // end of stream should be -1
        assertEquals(-1, nci.read());
    }

    /** After {@code realClose()} the wrapped stream must be closed and further reads must fail. */
    @Test
    public void testRealCloseActuallyClosesUnderlyingStream() throws IOException {
        byte[] payload = {1, 2, 3};
        NonClosableInputStream nci = wrap(payload);

        // consume one byte to prove the stream is functional
        assertEquals(1, nci.read());

        // invoke the real close – this should close the underlying ByteArrayInputStream
        nci.realClose();

        // any subsequent read must throw IOException
        try {
            nci.read();
            fail("Expected IOException after realClose()");
        } catch (IOException e) {
            // expected path
            MatcherAssert.assertThat(e.getMessage(), anyOf(
                    containsString("Stream closed"),
                    containsString("closed")));
        }
    }

    /** Multiple calls to the no‑op {@code close()} must be harmless. */
    @Test
    public void testMultipleCloseCallsAreIdempotent() throws IOException {
        byte[] payload = {5, 6};
        NonClosableInputStream nci = wrap(payload);

        // first close – no effect
        nci.close();
        // second close – still no effect
        nci.close();

        // stream must remain readable
        assertEquals(5, nci.read());
        assertEquals(6, nci.read());
        assertEquals(-1, nci.read());
    }

    /** Calling {@code close()} then {@code realClose()} must close the stream. */
    @Test
    public void testCloseThenRealCloseClosesStream() throws IOException {
        byte[] payload = {9, 8, 7};
        NonClosableInputStream nci = wrap(payload);

        // read a byte while the stream is still open
        assertEquals(9, nci.read());

        // first invoke the no‑op close()
        nci.close();

        // now invoke realClose – the underlying stream should finally be closed
        nci.realClose();

        // further reads must fail
        try {
            nci.read();
            fail("Expected IOException after realClose() following close()");
        } catch (IOException e) {
            // expected
        }
    }

    /** Passing {@code null} to the constructor must throw {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullInputStream() {
        new NonClosableInputStream(null);
    }

    /** {@code realClose()} can be called repeatedly without throwing unexpected exceptions. */
    @Test
    public void testMultipleRealCloseCallsAreSafe() throws IOException {
        byte[] payload = {42};
        NonClosableInputStream nci = wrap(payload);

        // first realClose – closes underlying stream
        nci.realClose();

        // second realClose – should be a no‑op on an already closed stream, not crash
        nci.realClose();

        // any read must still throw IOException
        try {
            nci.read();
            fail("Expected IOException after repeated realClose()");
        } catch (IOException e) {
            // expected
        }
    }
}
