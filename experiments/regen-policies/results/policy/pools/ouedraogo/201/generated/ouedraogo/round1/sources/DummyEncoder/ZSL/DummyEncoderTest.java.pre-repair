package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoderTest {

    @Test
    public void testDefaultConstructorAndEncodeUsesDefaultVal() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // Default val is DummyEncoder.DUMMY (includes line separator)
        byte[] bytes = encoder.encode(null);
        String result = new String(bytes);
        assertEquals(DummyEncoder.DUMMY, result);
    }

    @Test
    public void testConstructorWithCustomVal() {
        String custom = "customValue";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] bytes = encoder.encode(null);
        assertEquals(custom, new String(bytes));
    }

    @Test
    public void testEncodeRespectsCharset() {
        // Use a character that is encoded differently in UTF‑8 vs default charset on many platforms
        String value = "é"; // U+00E9
        DummyEncoder<Object> encoder = new DummyEncoder<>(value);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] bytes = encoder.encode(null);
        // Verify that the bytes are exactly the UTF‑8 representation
        assertArrayEquals(value.getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testHeaderWhenNoHeaderSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        byte[] header = encoder.headerBytes();
        // No fileHeader -> empty string -> empty byte array
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void testHeaderWhenHeaderSetWithoutCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String headerStr = "FILE_HEADER";
        encoder.setFileHeader(headerStr);
        byte[] headerBytes = encoder.headerBytes();
        // Expected: headerStr + line separator
        String expected = headerStr + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, new String(headerBytes));
    }

    @Test
    public void testHeaderWhenHeaderSetWithCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String headerStr = "ヘッダー"; // Japanese characters
        encoder.setFileHeader(headerStr);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] headerBytes = encoder.headerBytes();
        String expected = headerStr + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), headerBytes);
    }

    @Test
    public void testFooterWhenNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull("footerBytes should be null when fileFooter is not set", encoder.footerBytes());
    }

    @Test
    public void testFooterWhenSetWithoutCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String footerStr = "FILE_FOOTER";
        encoder.setFileFooter(footerStr);
        byte[] footerBytes = encoder.footerBytes();
        assertNotNull(footerBytes);
        assertEquals(footerStr, new String(footerBytes));
    }

    @Test
    public void testFooterWhenSetWithCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String footerStr = "尾部"; // Chinese characters
        encoder.setFileFooter(footerStr);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] footerBytes = encoder.footerBytes();
        assertArrayEquals(footerStr.getBytes(StandardCharsets.UTF_8), footerBytes);
    }

    @Test
    public void testGetSetFileHeaderAndFooter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String header = "H1";
        String footer = "F1";
        encoder.setFileHeader(header);
        encoder.setFileFooter(footer);
        assertEquals(header, encoder.getFileHeader());
        assertEquals(footer, encoder.getFileFooter());
    }

    @Test
    public void testCharsetGetterAndSetter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull("Default charset should be null", encoder.getCharset());
        Charset cs = StandardCharsets.ISO_8859_1;
        encoder.setCharset(cs);
        assertEquals(cs, encoder.getCharset());
    }

    @Test
    public void testEncodeIgnoresEventParameter() {
        DummyEncoder<String> encoder = new DummyEncoder<>("fixed");
        byte[] first = encoder.encode("event1");
        byte[] second = encoder.encode("differentEvent");
        // Both calls should return the same bytes because event is ignored
        assertArrayEquals(first, second);
    }

    @Test
    public void testEncodeStringUsesCharsetWhenSet() throws Exception {
        DummyEncoder<Object> encoder = new DummyEncoder<>("abc");
        // No charset -> platform default
        byte[] defaultBytes = encoder.encode(null);
        // Set charset to UTF‑16LE
        encoder.setCharset(StandardCharsets.UTF_16LE);
        byte[] utf16Bytes = encoder.encode(null);
        // Ensure the two byte arrays differ (UTF‑16LE has null bytes)
        assertNotEquals(defaultBytes.length, utf16Bytes.length);
        // Verify UTF‑16LE encoding is correct
        assertArrayEquals("abc".getBytes(StandardCharsets.UTF_16LE), utf16Bytes);
    }
}
