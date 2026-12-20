package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoderTest {

    /**
     * Verify that {@link EchoEncoder#encode(Object)} appends the
     * {@link CoreConstants#LINE_SEPARATOR} to the string representation of the
     * supplied event and returns the correct UTF‑8 (platform default) bytes.
     */
    @Test
    public void testEncodeWithStringEvent() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "sample message";
        byte[] result = encoder.encode(event);
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    /**
     * Verify that {@code encode(null)} does not throw an exception and
     * produces the literal string "null" followed by the line separator.
     */
    @Test
    public void testEncodeWithNullEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        byte[] result = encoder.encode(null);
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    /**
     * Verify that {@link EchoEncoder#encode(Object)} works with an object whose
     * {@code toString()} returns a non‑ASCII value (e.g., Unicode characters).
     */
    @Test
    public void testEncodeWithUnicodeEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        Object event = new Object() {
            @Override
            public String toString() {
                return "αβγδεζηθ";
            }
        };
        byte[] result = encoder.encode(event);
        String expected = "αβγδεζηθ" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    /**
     * Verify that {@link EchoEncoder#headerBytes()} returns {@code null} when
     * no header has been set, and returns the correct byte array after the
     * header field is populated.
     */
    @Test
    public void testHeaderBytes() {
        EchoEncoder<String> encoder = new EchoEncoder<>();

        // No header defined → null
        assertNull(encoder.headerBytes());

        // Define a header (package‑private field is accessible from the same package)
        encoder.fileHeader = "HEADER_LINE";
        byte[] headerBytes = encoder.headerBytes();
        assertNotNull(headerBytes);
        assertArrayEquals("HEADER_LINE".getBytes(), headerBytes);
    }

    /**
     * Verify that {@link EchoEncoder#footerBytes()} behaves symmetrically to
     * {@code headerBytes()} – returning {@code null} when unset and the correct
     * bytes when set.
     */
    @Test
    public void testFooterBytes() {
        EchoEncoder<String> encoder = new EchoEncoder<>();

        // No footer defined → null
        assertNull(encoder.footerBytes());

        // Define a footer
        encoder.fileFooter = "FOOTER_LINE";
        byte[] footerBytes = encoder.footerBytes();
        assertNotNull(footerBytes);
        assertArrayEquals("FOOTER_LINE".getBytes(), footerBytes);
    }

    /**
     * Ensure that successive calls to {@code encode} produce independent
     * byte‑array instances (i.e., callers cannot modify internal state by
     * altering the returned array).
     */
    @Test
    public void testEncodeReturnsNewArrayEachCall() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        byte[] first = encoder.encode("first");
        byte[] second = encoder.encode("second");

        // Modify the first array and verify the second is unaffected
        first[0] = (byte) (first[0] + 1);
        String expectedSecond = "second" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedSecond.getBytes(), second);
    }

    /**
     * Verify that the encoder can be started and stopped without affecting the
     * core encoding functionality. The {@link EncoderBase} lifecycle methods
     * are exercised indirectly.
     */
    @Test
    public void testLifecycleDoesNotAffectEncode() {
        EchoEncoder<String> encoder = new EchoEncoder<>();

        // Initially not started
        assertFalse(encoder.isStarted());

        // Start the encoder
        encoder.start();
        assertTrue(encoder.isStarted());

        // Encode while started
        byte[] startedResult = encoder.encode("started");
        String expectedStarted = "started" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedStarted.getBytes(), startedResult);

        // Stop the encoder
        encoder.stop();
        assertFalse(encoder.isStarted());

        // Encode while stopped – behavior is unchanged because EchoEncoder
        // does not guard against lifecycle state.
        byte[] stoppedResult = encoder.encode("stopped");
        String expectedStopped = "stopped" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedStopped.getBytes(), stoppedResult);
    }
}
