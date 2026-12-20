package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoEncoderTest {

    @Test
    public void testEncodeAppendsLineSeparator() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "testMessage";

        byte[] result = encoder.encode(event);
        byte[] expected = (event + CoreConstants.LINE_SEPARATOR).getBytes();

        assertArrayEquals("Encoded bytes should match event + line separator", expected, result);
    }

    @Test
    public void testEncodeWithNullEventProducesStringLiteralNull() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        // Passing null should result in the literal "null" plus line separator
        byte[] result = encoder.encode(null);
        byte[] expected = ("null" + CoreConstants.LINE_SEPARATOR).getBytes();

        assertArrayEquals("Encoding a null event should produce 'null' string with line separator", expected, result);
    }

    @Test
    public void testHeaderBytesWhenHeaderIsNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // fileHeader is package‑private; default value is null
        assertNull("headerBytes should return null when fileHeader is not set", encoder.headerBytes());
    }

    @Test
    public void testHeaderBytesWhenHeaderIsSet() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // Directly set the package‑private field (same package as the test)
        encoder.fileHeader = "HEADER";
        byte[] result = encoder.headerBytes();
        byte[] expected = "HEADER".getBytes();

        assertArrayEquals("headerBytes should return the bytes of the set header", expected, result);
    }

    @Test
    public void testHeaderBytesWithEmptyString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";
        byte[] result = encoder.headerBytes();
        assertNotNull("headerBytes should not be null for empty string", result);
        assertEquals("headerBytes length should be 0 for empty string", 0, result.length);
    }

    @Test
    public void testFooterBytesWhenFooterIsNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // fileFooter defaults to null
        assertNull("footerBytes should return null when fileFooter is not set", encoder.footerBytes());
    }

    @Test
    public void testFooterBytesWhenFooterIsSet() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "FOOTER";
        byte[] result = encoder.footerBytes();
        byte[] expected = "FOOTER".getBytes();

        assertArrayEquals("footerBytes should return the bytes of the set footer", expected, result);
    }

    @Test
    public void testFooterBytesWithEmptyString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "";
        byte[] result = encoder.footerBytes();
        assertNotNull("footerBytes should not be null for empty string", result);
        assertEquals("footerBytes length should be 0 for empty string", 0, result.length);
    }

    @Test
    public void testEncodeMultipleCallsDoNotShareState() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String first = "first";
        String second = "second";

        byte[] firstResult = encoder.encode(first);
        byte[] secondResult = encoder.encode(second);

        assertArrayEquals("First encode result should be correct",
                (first + CoreConstants.LINE_SEPARATOR).getBytes(),
                firstResult);
        assertArrayEquals("Second encode result should be correct",
                (second + CoreConstants.LINE_SEPARATOR).getBytes(),
                secondResult);
        // Ensure the two result arrays are distinct objects
        assertNotSame("Each encode call should produce a new byte array", firstResult, secondResult);
    }
}
