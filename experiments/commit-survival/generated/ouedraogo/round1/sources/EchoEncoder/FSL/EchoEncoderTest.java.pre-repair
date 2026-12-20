package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoEncoderTest {

    /**
     * Verify that {@code encode} appends the platform line separator to the
     * string representation of the event and returns the correct byte array.
     */
    @Test
    public void testEncodeAppendsLineSeparator() {
        EchoEncoder<String> encoder = new EchoEncoder<>();

        String event = "sample message";
        byte[] result = encoder.encode(event);

        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    /**
     * Encode should handle {@code null} events gracefully – the string
     * {@code "null"} (the result of {@code String.valueOf(null)}) is
     * concatenated with the line separator.
     */
    @Test
    public void testEncodeWithNullEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        byte[] result = encoder.encode(null);

        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    /**
     * Encode an empty string – only the line separator should be present.
     */
    @Test
    public void testEncodeEmptyString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();

        byte[] result = encoder.encode("");

        String expected = "" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    /**
     * {@code headerBytes} must return {@code null} when no header was set.
     */
    @Test
    public void testHeaderBytesWhenHeaderIsNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // fileHeader is package‑private; default value is null.
        assertNull(encoder.headerBytes());
    }

    /**
     * After setting {@code fileHeader}, {@code headerBytes} should return the
     * exact byte representation of that header.
     */
    @Test
    public void testHeaderBytesWithValue() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String header = "=== LOG START ===";
        encoder.fileHeader = header; // direct field access (package‑private)

        byte[] result = encoder.headerBytes();
        assertNotNull(result);
        assertArrayEquals(header.getBytes(), result);
    }

    /**
     * {@code footerBytes} must return {@code null} when no footer was set.
     */
    @Test
    public void testFooterBytesWhenFooterIsNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        assertNull(encoder.footerBytes());
    }

    /**
     * After setting {@code fileFooter}, {@code footerBytes} should return the
     * exact byte representation of that footer.
     */
    @Test
    public void testFooterBytesWithValue() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String footer = "=== LOG END ===";
        encoder.fileFooter = footer; // direct field access (package‑private)

        byte[] result = encoder.footerBytes();
        assertNotNull(result);
        assertArrayEquals(footer.getBytes(), result);
    }

    /**
     * Changing the header after a call to {@code headerBytes} must not affect
     * the previously returned byte array (defensive copy semantics are not
     * required by the implementation, but the test documents the current
     * behaviour).
     */
    @Test
    public void testHeaderBytesImmutability() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "first";

        byte[] firstCall = encoder.headerBytes();
        encoder.fileHeader = "second";

        // The first byte array must still contain the original value.
        assertArrayEquals("first".getBytes(), firstCall);
        // A new call reflects the updated header.
        assertArrayEquals("second".getBytes(), encoder.headerBytes());
    }

    /**
     * Verify that the generic type does not interfere with functionality.
     * Using a custom object whose {@code toString} returns a specific value.
     */
    @Test
    public void testEncodeWithCustomObject() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        Object custom = new Object() {
            @Override
            public String toString() {
                return "CustomObject";
            }
        };

        byte[] result = encoder.encode(custom);
        String expected = "CustomObject" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }
}
