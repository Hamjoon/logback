package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoderTest {

    @Test
    public void testDefaultConstructorUsesDummyConstant() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        byte[] bytes = encoder.encode(new Object());
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), bytes);
    }

    @Test
    public void testCustomConstructorUsesProvidedValue() {
        String custom = "custom-value" + CoreConstants.LINE_SEPARATOR;
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] bytes = encoder.encode(new Object());
        assertArrayEquals(custom.getBytes(), bytes);
    }

    @Test
    public void testEncodeIgnoresEventParameter() {
        DummyEncoder<String> encoder = new DummyEncoder<>("ignored");
        byte[] first = encoder.encode("event1");
        byte[] second = encoder.encode("event2");
        assertArrayEquals(first, second);
        assertArrayEquals("ignored".getBytes(), first);
    }

    @Test
    public void testCharsetNullUsesPlatformDefault() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("text");
        encoder.setCharset(null); // explicit, though default is null
        byte[] bytes = encoder.encode(new Object());
        assertArrayEquals("text".getBytes(), bytes);
    }

    @Test
    public void testCharsetSetAffectsEncoding() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("漢字");
        encoder.setCharset(StandardCharsets.UTF_16);
        byte[] bytes = encoder.encode(new Object());
        assertArrayEquals("漢字".getBytes(StandardCharsets.UTF_16), bytes);
    }

    @Test
    public void testHeaderWhenNoFileHeader() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // fileHeader is null by default
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void testHeaderWithNonNullFileHeaderAddsLineSeparator() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("myHeader");
        byte[] header = encoder.headerBytes();
        String expected = "myHeader" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderWithEmptyFileHeaderDoesNotAddLineSeparator() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        // Empty string appended, length stays 0 → no separator
        assertEquals(0, header.length);
    }

    @Test
    public void testHeaderRespectsCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("ß"); // character that differs in UTF-8 vs ISO-8859-1
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        byte[] header = encoder.headerBytes();
        String expected = "ß" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.ISO_8859_1), header);
    }

    @Test
    public void testFooterWhenNullReturnsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // fileFooter defaults to null
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testFooterWhenSetReturnsBytes() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("myFooter");
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("myFooter".getBytes(), footer);
    }

    @Test
    public void testFooterRespectsCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("π");
        encoder.setCharset(StandardCharsets.UTF_16);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("π".getBytes(StandardCharsets.UTF_16), footer);
    }

    @Test
    public void testGetSetFileHeaderAndFooter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("header");
        encoder.setFileFooter("footer");
        assertEquals("header", encoder.getFileHeader());
        assertEquals("footer", encoder.getFileFooter());
    }

    @Test
    public void testEncodeStringPrivateMethodViaEncode() {
        // Verify that encode uses the internal encodeString logic
        DummyEncoder<Object> encoder = new DummyEncoder<>("abc");
        encoder.setCharset(StandardCharsets.US_ASCII);
        byte[] result = encoder.encode(new Object());
        assertArrayEquals("abc".getBytes(StandardCharsets.US_ASCII), result);
    }
}
