package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoderTest {

    /**
     * Extracted public methods of EchoEncoder:
     *  - public byte[] encode(E event)
     *  - public byte[] footerBytes()
     *  - public byte[] headerBytes()
     */

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEncode_WithStringEvent_ReturnsEventPlusLineSeparator() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "sample-event";
        byte[] result = encoder.encode(event);

        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testEncode_WithNullEvent_ReturnsStringNullPlusLineSeparator() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        byte[] result = encoder.encode(null);

        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testEncode_WithIntegerEvent_ReturnsIntegerStringPlusLineSeparator() {
        EchoEncoder<Integer> encoder = new EchoEncoder<>();
        Integer event = 42;
        byte[] result = encoder.encode(event);

        String expected = event.toString() + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testHeaderBytes_WhenHeaderIsNull_ReturnsNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // fileHeader is package‑private; we are in the same package, so we can set it directly.
        encoder.fileHeader = null;
        assertNull(encoder.headerBytes());
    }

    @Test
    public void testHeaderBytes_WhenHeaderIsEmpty_ReturnsEmptyArray() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";
        byte[] result = encoder.headerBytes();
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testHeaderBytes_WithNonEmptyHeader_ReturnsHeaderBytes() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String header = "HEADER_LINE";
        encoder.fileHeader = header;
        assertArrayEquals(header.getBytes(), encoder.headerBytes());
    }

    @Test
    public void testFooterBytes_WhenFooterIsNull_ReturnsNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = null;
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testFooterBytes_WhenFooterIsEmpty_ReturnsEmptyArray() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "";
        byte[] result = encoder.footerBytes();
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFooterBytes_WithNonEmptyFooter_ReturnsFooterBytes() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String footer = "FOOTER_LINE";
        encoder.fileFooter = footer;
        assertArrayEquals(footer.getBytes(), encoder.footerBytes());
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEncode_WithVeryLongStringEvent() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // Build a long string (e.g., 10,000 characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longEvent = sb.toString();

        byte[] result = encoder.encode(longEvent);
        String expected = longEvent + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testEncode_WithUnicodeCharacters() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "漢字テスト😊";
        byte[] result = encoder.encode(event);
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testHeaderBytes_WithUnicodeHeader() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String header = "ヘッダー🚀";
        encoder.fileHeader = header;
        assertArrayEquals(header.getBytes(), encoder.headerBytes());
    }

    @Test
    public void testFooterBytes_WithUnicodeFooter() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String footer = "フッター🌟";
        encoder.fileFooter = footer;
        assertArrayEquals(footer.getBytes(), encoder.footerBytes());
    }

    @Test
    public void testEncode_AfterChangingLineSeparatorConstant() throws Exception {
        // This test demonstrates that encode uses CoreConstants.LINE_SEPARATOR at runtime.
        // We cannot modify the final constant, but we can verify that the current value is used.
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "test";
        byte[] result = encoder.encode(event);
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }
}
