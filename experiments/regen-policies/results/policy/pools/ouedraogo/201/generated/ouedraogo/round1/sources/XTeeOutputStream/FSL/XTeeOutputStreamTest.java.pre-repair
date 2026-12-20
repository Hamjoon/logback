package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Comprehensive unit tests for {@link XTeeOutputStream}.
 *
 * The tests focus on the behaviour introduced by {@code XTeeOutputStream}
 * (the {@code closed} flag) as well as the contract of its superclass
 * {@link TeeOutputStream} (writing to the internal {@code ByteArrayOutputStream}
 * and teeing the data to the supplied {@link PrintStream}).
 *
 * No mocking frameworks are used – all objects are real instances created
 * via their public constructors.
 */
public class XTeeOutputStreamTest {

    /**
     * Verify the initial state of a newly created instance.
     */
    @Test
    public void initialState() {
        PrintStream dummy = new PrintStream(new ByteArrayOutputStream());
        XTeeOutputStream xtee = new XTeeOutputStream(dummy);
        assertFalse("closed flag must be false before close()", xtee.isClosed());
        assertEquals("No data should be present initially", "", xtee.toString());
        assertArrayEquals("Byte array should be empty initially", new byte[0], xtee.toByteArray());
    }

    /**
     * Write a sequence of bytes using the {@code write(int)} method and verify
     * that the data is present in both the internal buffer and the target
     * {@link PrintStream}.
     */
    @Test
    public void writeSingleBytesAndVerifyContent() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPs = new PrintStream(targetBaos);
        XTeeOutputStream xtee = new XTeeOutputStream(targetPs);

        String data = "Hello, XTee!";
        for (char c : data.toCharArray()) {
            xtee.write(c);
        }

        // Verify internal buffer (via toString and toByteArray)
        assertEquals("Internal buffer must contain written data", data, xtee.toString());
        assertArrayEquals("Internal byte array must match written data",
                data.getBytes(), xtee.toByteArray());

        // Verify that the same data was written to the target PrintStream
        assertEquals("Target PrintStream must receive identical data",
                data, targetBaos.toString());
    }

    /**
     * Write a byte array using {@code write(byte[])} (inherited from {@link java.io.OutputStream})
     * and ensure that both buffers contain the exact same content.
     */
    @Test
    public void writeByteArrayAndVerifyTeeBehavior() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPs = new PrintStream(targetBaos);
        XTeeOutputStream xtee = new XTeeOutputStream(targetPs);

        byte[] payload = "ByteArrayPayload".getBytes();
        xtee.write(payload); // uses OutputStream.write(byte[])

        // Internal buffer checks
        assertEquals("Internal buffer string representation must match payload",
                new String(payload), xtee.toString());
        assertArrayEquals("Internal byte array must be identical to payload",
                payload, xtee.toByteArray());

        // Target PrintStream checks
        assertEquals("Target PrintStream must receive the same bytes",
                new String(payload), targetBaos.toString());
    }

    /**
     * Closing the stream must set the {@code closed} flag to {@code true}
     * and still allow the superclass to perform its own close logic.
     */
    @Test
    public void closeSetsClosedFlag() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPs = new PrintStream(targetBaos);
        XTeeOutputStream xtee = new XTeeOutputStream(targetPs);

        assertFalse("closed flag should be false before close()", xtee.isClosed());

        xtee.close();

        assertTrue("closed flag must be true after close()", xtee.isClosed());

        // After close, the internal buffer should still be accessible
        assertEquals("Internal buffer should still be empty after close", "", xtee.toString());
    }

    /**
     * Attempting to write after the stream has been closed should result in an {@link IOException}.
     * This confirms that the superclass's {@code close()} implementation behaves as expected.
     */
    @Test
    public void writeAfterCloseThrowsIOException() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPs = new PrintStream(targetBaos);
        XTeeOutputStream xtee = new XTeeOutputStream(targetPs);

        xtee.close();
        assertTrue("closed flag must be true after close()", xtee.isClosed());

        try {
            xtee.write('a');
            fail("Writing after close() should throw IOException");
        } catch (IOException e) {
            // Expected path – the superclass throws IOException because the underlying
            // stream is closed.
            assertThat(e.getMessage(), anyOf(
                    containsString("closed"),
                    containsString("Stream closed")
            ));
        }
    }

    /**
     * Verify that multiple close calls are idempotent: the {@code closed} flag
     * stays {@code true} and no exception is thrown.
     */
    @Test
    public void multipleCloseCallsAreIdempotent() throws IOException {
        PrintStream dummy = new PrintStream(new ByteArrayOutputStream());
        XTeeOutputStream xtee = new XTeeOutputStream(dummy);

        xtee.close();
        assertTrue(xtee.isClosed());

        // Second close should not change the state nor throw
        xtee.close();
        assertTrue("closed flag must remain true after second close()", xtee.isClosed());
    }

    /**
     * Ensure that the internal {@code ByteArrayOutputStream} provided by the
     * superclass is not {@code null} and can be used directly.
     */
    @Test
    public void internalByteArrayOutputStreamIsAccessible() {
        PrintStream dummy = new PrintStream(new ByteArrayOutputStream());
        XTeeOutputStream xtee = new XTeeOutputStream(dummy);
        assertNotNull("Superclass field baos must be non‑null", xtee.baos);
        // Directly write via the stream and compare with the public API
        xtee.baos.write(65); // ASCII 'A'
        assertEquals("A", xtee.toString());
    }
}
