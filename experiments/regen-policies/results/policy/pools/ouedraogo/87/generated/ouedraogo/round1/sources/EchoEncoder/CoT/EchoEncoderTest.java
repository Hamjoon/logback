package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoEncoderTest {

    /**
     * List of public methods in EchoEncoder:
     *  - public byte[] encode(E event)
     *  - public byte[] footerBytes()
     *  - public byte[] headerBytes()
     */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testEncodeWithStringEvent() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "Hello World";
        byte[] result = encoder.encode(event);

        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testEncodeWithNullEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        // According to Java string concatenation rules, null becomes the literal "null"
        byte[] result = encoder.encode(null);

        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testEncodeWithNonStringObject() {
        EchoEncoder<Integer> encoder = new EchoEncoder<>();
        Integer event = 12345;
        byte[] result = encoder.encode(event);

        String expected = event.toString() + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testHeaderBytesWhenHeaderIsNull() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        // fileHeader is package‑private; default value is null
        assertNull(encoder.headerBytes());
    }

    @Test
    public void testHeaderBytesWhenHeaderIsSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        // Directly set the package‑private field because the test resides in the same package
        encoder.fileHeader = "HEADER";
        byte[] result = encoder.headerBytes();

        assertArrayEquals("HEADER".getBytes(), result);
    }

    @Test
    public void testFooterBytesWhenFooterIsNull() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        // fileFooter defaults to null
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testFooterBytesWhenFooterIsSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileFooter = "FOOTER";
        byte[] result = encoder.footerBytes();

        assertArrayEquals("FOOTER".getBytes(), result);
    }

    @Test
    public void testHeaderAndFooterWithEmptyString() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";
        encoder.fileFooter = "";

        assertArrayEquals(new byte[0], encoder.headerBytes());
        assertArrayEquals(new byte[0], encoder.footerBytes());
    }

    /* -------------------------------------------------
     *  Edge‑case / robustness tests
     * ------------------------------------------------- */

    @Test
    public void testEncodeWithLargeString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String largeEvent = sb.toString();
        byte[] result = encoder.encode(largeEvent);
        String expected = largeEvent + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testEncodeWithUnicodeCharacters() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "こんにちは世界 🌍";
        byte[] result = encoder.encode(event);
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testHeaderBytesDoesNotExposeInternalArray() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "mutable";
        byte[] firstCall = encoder.headerBytes();
        // Modify the returned array
        firstCall[0] = (byte) 'X';
        // A second call should return the original, unmodified bytes
        byte[] secondCall = encoder.headerBytes();
        assertArrayEquals("mutable".getBytes(), secondCall);
    }

    @Test
    public void testFooterBytesDoesNotExposeInternalArray() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileFooter = "mutableFooter";
        byte[] firstCall = encoder.footerBytes();
        firstCall[0] = (byte) 'Y';
        byte[] secondCall = encoder.footerBytes();
        assertArrayEquals("mutableFooter".getBytes(), secondCall);
    }
}
