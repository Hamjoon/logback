package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoderTest {

    /**
     * Verify that {@link EchoEncoder#encode(Object)} appends the platform line separator
     * and correctly converts the result to a byte array using the default charset.
     */
    @Test
    public void testEncodeWithStringEvent() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "hello world";

        byte[] result = encoder.encode(event);

        // Build the expected string manually
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals("Encoded bytes should match the expected string + line separator",
                expected.getBytes(), result);
    }

    /**
     * Encode should handle a {@code null} event gracefully – the string "null"
     * (produced by String concatenation) followed by the line separator must be returned.
     */
    @Test
    public void testEncodeWithNullEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        byte[] result = encoder.encode(null);

        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals("Encoding a null event should produce the literal \"null\" plus line separator",
                expected.getBytes(), result);
    }

    /**
     * Verify that the encoder works with a non‑String event (e.g., an Integer),
     * relying on {@code Object.toString()}.
     */
    @Test
    public void testEncodeWithNonStringEvent() {
        EchoEncoder<Integer> encoder = new EchoEncoder<>();
        Integer event = 42;

        byte[] result = encoder.encode(event);

        String expected = event.toString() + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals("Encoded bytes should match Integer.toString() + line separator",
                expected.getBytes(), result);
    }

    /**
     * When no header is set, {@link EchoEncoder#headerBytes()} must return {@code null}.
     */
    @Test
    public void testHeaderBytesWhenHeaderIsNull() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        assertNull("headerBytes() should return null when fileHeader is not set", encoder.headerBytes());
    }

    /**
     * When a header string is set, headerBytes() must return a fresh byte array
     * representing that string using the default charset.
     */
    @Test
    public void testHeaderBytesWithNonNullHeader() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "HEADER";

        byte[] firstCall = encoder.headerBytes();
        byte[] secondCall = encoder.headerBytes();

        assertNotNull("headerBytes() should not be null when fileHeader is set", firstCall);
        assertArrayEquals("headerBytes() should contain the exact bytes of the header string",
                "HEADER".getBytes(), firstCall);

        // Ensure a new array is created for each call (no shared mutable state)
        assertNotSame("Each call to headerBytes() should return a new array instance",
                firstCall, secondCall);
    }

    /**
     * An empty string header must result in an empty (zero‑length) byte array,
     * not {@code null}.
     */
    @Test
    public void testHeaderBytesWithEmptyHeader() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";

        byte[] bytes = encoder.headerBytes();

        assertNotNull("headerBytes() should not be null for empty header", bytes);
        assertEquals("Empty header should produce a zero‑length byte array", 0, bytes.length);
    }

    /**
     * When no footer is set, {@link EchoEncoder#footerBytes()} must return {@code null}.
     */
    @Test
    public void testFooterBytesWhenFooterIsNull() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        assertNull("footerBytes() should return null when fileFooter is not set", encoder.footerBytes());
    }

    /**
     * When a footer string is set, footerBytes() must return a fresh byte array
     * representing that string using the default charset.
     */
    @Test
    public void testFooterBytesWithNonNullFooter() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileFooter = "FOOTER";

        byte[] firstCall = encoder.footerBytes();
        byte[] secondCall = encoder.footerBytes();

        assertNotNull("footerBytes() should not be null when fileFooter is set", firstCall);
        assertArrayEquals("footerBytes() should contain the exact bytes of the footer string",
                "FOOTER".getBytes(), firstCall);

        // Ensure a new array is returned for each invocation
        assertNotSame("Each call to footerBytes() should return a new array instance",
                firstCall, secondCall);
    }

    /**
     * An empty string footer must produce an empty (zero‑length) byte array,
     * not {@code null}.
     */
    @Test
    public void testFooterBytesWithEmptyFooter() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileFooter = "";

        byte[] bytes = encoder.footerBytes();

        assertNotNull("footerBytes() should not be null for empty footer", bytes);
        assertEquals("Empty footer should produce a zero‑length byte array", 0, bytes.length);
    }

    /**
     * Verify that the encoder's inherited LifeCycle methods do not interfere
     * with encode/header/footer behaviour. The test simply starts and stops the
     * encoder and ensures the core methods still work.
     */
    @Test
    public void testLifecycleDoesNotAffectEncoding() {
        EchoEncoder<String> encoder = new EchoEncoder<>();

        // Start the encoder (no-op in current implementation)
        encoder.start();
        assertTrue("Encoder should report started after start()", encoder.isStarted());

        // Encode while started
        byte[] startedBytes = encoder.encode("started");

        // Stop the encoder
        encoder.stop();
        assertFalse("Encoder should report not started after stop()", encoder.isStarted());

        // Encode while stopped – behaviour should be unchanged
        byte[] stoppedBytes = encoder.encode("stopped");

        String expectedStarted = "started" + CoreConstants.LINE_SEPARATOR;
        String expectedStopped = "stopped" + CoreConstants.LINE_SEPARATOR;

        assertArrayEquals("Encode output while started should be correct", expectedStarted.getBytes(), startedBytes);
        assertArrayEquals("Encode output while stopped should be correct", expectedStopped.getBytes(), stoppedBytes);
    }
}
