package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EchoEncoderTest {

    /**
     * Basic functionality test for {@link EchoEncoder#encode(Object)}.
     * Verifies that the returned byte array contains the string representation
     * of the event followed by the platform line separator.
     */
    @Test
    public void testEncodeBasic() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        String event = "sample event";
        byte[] result = encoder.encode(event);
        byte[] expected = (event + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("Encoded bytes should match event + line separator", expected, result);
    }

    /**
     * Verify that {@code encode(null)} does not throw and returns the literal
     * string "null" followed by the line separator.
     */
    @Test
    public void testEncodeNullEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        byte[] result = encoder.encode(null);
        byte[] expected = ("null" + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("Encoding a null event should produce \"null\" + line separator", expected, result);
    }

    /**
     * Ensure that a RuntimeException thrown from an object's {@code toString()}
     * propagates out of {@code encode}.
     */
    @Test(expected = RuntimeException.class)
    public void testEncodeEventToStringThrows() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        Object badObject = new Object() {
            @Override
            public String toString() {
                throw new RuntimeException("toString failure");
            }
        };
        encoder.encode(badObject);
    }

    /**
     * Verify that {@link EchoEncoder#headerBytes()} returns {@code null}
     * when no header has been set.
     */
    @Test
    public void testHeaderBytesWhenUnset() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        assertNull("headerBytes should be null when fileHeader is not set", encoder.headerBytes());
    }

    /**
     * Verify that {@link EchoEncoder#headerBytes()} returns the correct byte
     * representation after a header string is assigned.
     */
    @Test
    public void testHeaderBytesWhenSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        String header = "HEADER";
        // fileHeader has package‑private visibility – we can set it directly.
        encoder.fileHeader = header;
        byte[] result = encoder.headerBytes();
        assertNotNull("headerBytes should not be null after setting fileHeader", result);
        assertArrayEquals("headerBytes should match the header string bytes", header.getBytes(), result);
    }

    /**
     * Verify that an empty header string yields an empty (zero‑length) byte array.
     */
    @Test
    public void testHeaderBytesEmptyString() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";
        byte[] result = encoder.headerBytes();
        assertNotNull(result);
        assertEquals("Empty header should produce zero‑length byte array", 0, result.length);
    }

    /**
     * Verify that {@link EchoEncoder#footerBytes()} returns {@code null}
     * when no footer has been set.
     */
    @Test
    public void testFooterBytesWhenUnset() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        assertNull("footerBytes should be null when fileFooter is not set", encoder.footerBytes());
    }

    /**
     * Verify that {@link EchoEncoder#footerBytes()} returns the correct byte
     * representation after a footer string is assigned.
     */
    @Test
    public void testFooterBytesWhenSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        String footer = "FOOTER";
        encoder.fileFooter = footer;
        byte[] result = encoder.footerBytes();
        assertNotNull("footerBytes should not be null after setting fileFooter", result);
        assertArrayEquals("footerBytes should match the footer string bytes", footer.getBytes(), result);
    }

    /**
     * Verify that an empty footer string yields an empty (zero‑length) byte array.
     */
    @Test
    public void testFooterBytesEmptyString() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileFooter = "";
        byte[] result = encoder.footerBytes();
        assertNotNull(result);
        assertEquals("Empty footer should produce zero‑length byte array", 0, result.length);
    }

    /**
     * Stress test: encode a very large string (several kilobytes) and ensure the
     * result matches the expected bytes. This checks that there are no hidden
     * size limits or truncation bugs.
     */
    @Test
    public void testEncodeLargeEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append("x");
        }
        String largeEvent = sb.toString();
        byte[] result = encoder.encode(largeEvent);
        byte[] expected = (largeEvent + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("Encoding a large event should preserve all characters", expected, result);
    }

    /**
     * Verify that the encoder works with non‑String event types (e.g., Integer).
     * The integer's {@code toString()} should be used.
     */
    @Test
    public void testEncodeWithIntegerEvent() {
        EchoEncoder<Integer> encoder = new EchoEncoder<>();
        Integer event = 12345;
        byte[] result = encoder.encode(event);
        byte[] expected = (event.toString() + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("Encoded bytes for Integer event should match its toString()", expected, result);
    }

    /**
     * Verify that the encoder behaves correctly when the header/footer strings
     * contain characters that are not representable in the default charset.
     * The test uses a Unicode emoji to ensure round‑trip byte conversion works.
     */
    @Test
    public void testHeaderFooterUnicodeCharacters() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        String unicode = "Header\uD83D\uDE00Footer"; // "Header😀Footer"
        encoder.fileHeader = unicode;
        encoder.fileFooter = unicode;

        assertArrayEquals("Unicode header bytes should match", unicode.getBytes(), encoder.headerBytes());
        assertArrayEquals("Unicode footer bytes should match", unicode.getBytes(), encoder.footerBytes());
    }

    /**
     * Confirm that the encoder does not depend on the {@link LifeCycle}
     * methods inherited from {@link EncoderBase}. Starting and stopping the
     * encoder should not affect the output of encode/header/footer methods.
     */
    @Test
    public void testLifecycleIrrelevantToEncoding() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.start();   // from EncoderBase / LifeCycle
        encoder.fileHeader = "H";
        encoder.fileFooter = "F";

        assertTrue("Encoder should be started after start()", encoder.isStarted());

        byte[] header = encoder.headerBytes();
        byte[] footer = encoder.footerBytes();
        byte[] encoded = encoder.encode("event");

        encoder.stop();

        assertFalse("Encoder should not be started after stop()", encoder.isStarted());

        // Results must be identical before and after stop()
        assertArrayEquals(header, "H".getBytes());
        assertArrayEquals(footer, "F".getBytes());
        assertArrayEquals(encoded, ("event" + CoreConstants.LINE_SEPARATOR).getBytes());
    }
}
