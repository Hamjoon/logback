package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EchoEncoderTest {

    /*** 1. List of public methods in EchoEncoder ***/
    // public byte[] encode(E event)
    // public byte[] footerBytes()
    // public byte[] headerBytes()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testEncode_AppendsLineSeparator() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String message = "hello world";
        byte[] result = encoder.encode(message);
        String expected = message + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testEncode_WithNonStringEvent() {
        EchoEncoder<Integer> encoder = new EchoEncoder<>();
        Integer event = 12345;
        byte[] result = encoder.encode(event);
        String expected = event.toString() + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testEncode_NullEventProducesStringNull() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        byte[] result = encoder.encode(null);
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testHeaderBytes_WhenHeaderIsNull_ReturnsNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // fileHeader is default null
        assertNull(encoder.headerBytes());
    }

    @Test
    public void testFooterBytes_WhenFooterIsNull_ReturnsNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // fileFooter is default null
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testHeaderBytes_WithNonEmptyHeader() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "HEADER";
        byte[] result = encoder.headerBytes();
        assertArrayEquals("HEADER".getBytes(), result);
    }

    @Test
    public void testFooterBytes_WithNonEmptyFooter() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "FOOTER";
        byte[] result = encoder.footerBytes();
        assertArrayEquals("FOOTER".getBytes(), result);
    }

    /*** 3. Edge‑case and exception‑handling tests ***/

    @Test
    public void testHeaderBytes_WithEmptyString_ReturnsZeroLengthArray() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";
        byte[] result = encoder.headerBytes();
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFooterBytes_WithEmptyString_ReturnsZeroLengthArray() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "";
        byte[] result = encoder.footerBytes();
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testEncode_WithUnicodeCharacters() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String unicode = "こんにちは世界"; // Japanese "Hello World"
        byte[] result = encoder.encode(unicode);
        String expected = unicode + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testEncode_WithVeryLongString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append("a");
        }
        String longString = sb.toString();
        byte[] result = encoder.encode(longString);
        String expected = longString + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testHeaderBytes_ReflectsLatestValue() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "first";
        assertArrayEquals("first".getBytes(), encoder.headerBytes());

        encoder.fileHeader = "second";
        assertArrayEquals("second".getBytes(), encoder.headerBytes());
    }

    @Test
    public void testFooterBytes_ReflectsLatestValue() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "first";
        assertArrayEquals("first".getBytes(), encoder.footerBytes());

        encoder.fileFooter = "second";
        assertArrayEquals("second".getBytes(), encoder.footerBytes());
    }

    /*** 4. Additional sanity checks using Hamcrest matchers ***/

    @Test
    public void testEncode_ResultContainsLineSeparator() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String msg = "msg";
        byte[] result = encoder.encode(msg);
        String asString = new String(result);
        assertThat(asString, endsWith(CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testHeaderBytes_NullAfterReset() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "temp";
        assertNotNull(encoder.headerBytes());

        // reset to null
        encoder.fileHeader = null;
        assertNull(encoder.headerBytes());
    }

    @Test
    public void testFooterBytes_NullAfterReset() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "temp";
        assertNotNull(encoder.footerBytes());

        // reset to null
        encoder.fileFooter = null;
        assertNull(encoder.footerBytes());
    }
}
