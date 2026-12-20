package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.Charset;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link DummyEncoder}.
 */
public class DummyEncoderTest {

    @Test
    public void testDefaultConstructorUsesDummyValue() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        byte[] bytes = encoder.encode(null);
        String expected = DummyEncoder.DUMMY;
        assertArrayEquals(expected.getBytes(), bytes);
    }

    @Test
    public void testConstructorWithCustomValue() {
        String custom = "customValue";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] bytes = encoder.encode(new Object());
        assertArrayEquals(custom.getBytes(), bytes);
    }

    @Test
    public void testCharsetAffectsEncoding() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("áßç");
        Charset utf8 = Charset.forName("UTF-8");
        encoder.setCharset(utf8);
        byte[] bytes = encoder.encode(null);
        assertArrayEquals("áßç".getBytes(utf8), bytes);
    }

    @Test
    public void testHeaderWhenFileHeaderIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader(null);
        byte[] header = encoder.headerBytes();
        // When fileHeader is null the header should be an empty byte array.
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void testHeaderWhenFileHeaderIsSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String headerStr = "myHeader";
        encoder.setFileHeader(headerStr);
        byte[] headerBytes = encoder.headerBytes();
        String expected = headerStr + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), headerBytes);
    }

    @Test
    public void testHeaderUsesCharsetIfSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("hdr");
        Charset utf8 = Charset.forName("UTF-8");
        encoder.setCharset(utf8);
        byte[] headerBytes = encoder.headerBytes();
        String expected = "hdr" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(utf8), headerBytes);
    }

    @Test
    public void testFooterWhenFileFooterIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testFooterWhenFileFooterIsSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String footer = "myFooter";
        encoder.setFileFooter(footer);
        byte[] footerBytes = encoder.footerBytes();
        assertArrayEquals(footer.getBytes(), footerBytes);
    }

    @Test
    public void testGetSetFileHeaderAndFooter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String h = "header";
        String f = "footer";
        encoder.setFileHeader(h);
        encoder.setFileFooter(f);
        assertEquals(h, encoder.getFileHeader());
        assertEquals(f, encoder.getFileFooter());
    }

    @Test
    public void testGetSetCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        Charset cs = Charset.forName("UTF-16LE");
        encoder.setCharset(cs);
        assertEquals(cs, encoder.getCharset());
    }

    @Test
    public void testEncodeIgnoresEventParameter() {
        DummyEncoder<String> encoder = new DummyEncoder<>("value");
        byte[] first = encoder.encode("event1");
        byte[] second = encoder.encode("event2");
        assertArrayEquals(first, second);
        assertArrayEquals("value".getBytes(), first);
    }

    @Test
    public void testHeaderDoesNotAddLineSeparatorForEmptyString() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] headerBytes = encoder.headerBytes();
        // Empty string yields length 0, therefore no line separator is appended.
        assertEquals(0, headerBytes.length);
    }

    @Test
    public void testHeaderBytesEqualsPrivateHeaderMethodResult() throws Exception {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("test");
        // Invoke the private header() method via reflection.
        Method m = DummyEncoder.class.getDeclaredMethod("header");
        m.setAccessible(true);
        byte[] direct = (byte[]) m.invoke(encoder);
        byte[] viaPublic = encoder.headerBytes();
        assertArrayEquals(direct, viaPublic);
    }
}
