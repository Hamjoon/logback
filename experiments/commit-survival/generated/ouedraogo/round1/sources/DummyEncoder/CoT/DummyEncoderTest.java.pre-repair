package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoderTest {

    /* ------------------------------------------------------------------ */
    /* 1.  Tests for getCharset() / setCharset()                           */
    /* ------------------------------------------------------------------ */

    @Test
    public void testDefaultCharsetIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull("Default charset should be null", encoder.getCharset());
    }

    @Test
    public void testSetAndGetCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset());
    }

    @Test
    public void testSetCharsetToNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8); // set first
        encoder.setCharset(null);                  // then reset to null
        assertNull(encoder.getCharset());
    }

    /* ------------------------------------------------------------------ */
    /* 2.  Tests for encode(E)                                            */
    /* ------------------------------------------------------------------ */

    @Test
    public void testEncodeUsesDefaultVal() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        byte[] result = encoder.encode(new Object());
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), result);
    }

    @Test
    public void testEncodeWithCustomValViaConstructor() {
        String custom = "myCustomValue";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] result = encoder.encode(null); // event is ignored
        assertArrayEquals(custom.getBytes(), result);
    }

    @Test
    public void testEncodeRespectsCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] result = encoder.encode(new Object());
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(StandardCharsets.UTF_8), result);
    }

    @Test
    public void testEncodeIgnoresEventParameter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("fixed");
        // pass a non‑null event
        byte[] result1 = encoder.encode("event1");
        // pass a null event
        byte[] result2 = encoder.encode(null);
        assertArrayEquals("fixed".getBytes(), result1);
        assertArrayEquals(result1, result2);
    }

    /* ------------------------------------------------------------------ */
    /* 3.  Tests for headerBytes()                                        */
    /* ------------------------------------------------------------------ */

    @Test
    public void testHeaderBytesWhenHeaderIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // fileHeader defaults to null
        byte[] header = encoder.headerBytes();
        assertNotNull("Header byte array should never be null", header);
        assertEquals("Header should be empty when fileHeader is null", 0, header.length);
    }

    @Test
    public void testHeaderBytesWithEmptyStringHeader() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        // Empty string does not trigger line separator
        assertEquals(0, header.length);
    }

    @Test
    public void testHeaderBytesWithNonEmptyHeader() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String hdr = "HEADER";
        encoder.setFileHeader(hdr);
        byte[] header = encoder.headerBytes();

        String expected = hdr + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytesReflectsHeaderChange() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("First");
        assertArrayEquals("First".concat(CoreConstants.LINE_SEPARATOR).getBytes(),
                encoder.headerBytes());

        encoder.setFileHeader("Second");
        assertArrayEquals("Second".concat(CoreConstants.LINE_SEPARATOR).getBytes(),
                encoder.headerBytes());

        encoder.setFileHeader(null);
        assertEquals(0, encoder.headerBytes().length);
    }

    /* ------------------------------------------------------------------ */
    /* 4.  Tests for footerBytes()                                        */
    /* ------------------------------------------------------------------ */

    @Test
    public void testFooterBytesWhenFooterIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull("footerBytes should be null when fileFooter is null", encoder.footerBytes());
    }

    @Test
    public void testFooterBytesWithEmptyStringFooter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("");
        byte[] footer = encoder.footerBytes();
        assertNotNull(footer);
        assertEquals(0, footer.length);
    }

    @Test
    public void testFooterBytesWithNonEmptyFooter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String foot = "FOOTER";
        encoder.setFileFooter(foot);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals(foot.getBytes(), footer);
    }

    @Test
    public void testFooterBytesReflectsFooterChange() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("FirstFooter");
        assertArrayEquals("FirstFooter".getBytes(), encoder.footerBytes());

        encoder.setFileFooter("SecondFooter");
        assertArrayEquals("SecondFooter".getBytes(), encoder.footerBytes());

        encoder.setFileFooter(null);
        assertNull(encoder.footerBytes());
    }

    /* ------------------------------------------------------------------ */
    /* 5.  Tests for get/setFileHeader & get/setFileFooter                */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetSetFileHeader() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.getFileHeader());

        encoder.setFileHeader("H1");
        assertEquals("H1", encoder.getFileHeader());

        encoder.setFileHeader(null);
        assertNull(encoder.getFileHeader());
    }

    @Test
    public void testGetSetFileFooter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.getFileFooter());

        encoder.setFileFooter("F1");
        assertEquals("F1", encoder.getFileFooter());

        encoder.setFileFooter(null);
        assertNull(encoder.getFileFooter());
    }

    /* ------------------------------------------------------------------ */
    /* 6.  Constructor behaviour                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void testDefaultConstructorUsesDummyConstant() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), encoder.encode(null));
    }

    @Test
    public void testConstructorWithCustomValue() {
        String custom = "customValue";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        assertArrayEquals(custom.getBytes(), encoder.encode(null));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullValueThrowsNPEOnEncode() {
        // The class does not guard against a null `val`. Passing null leads to
        // a NullPointerException when encodeString attempts to call getBytes().
        DummyEncoder<Object> encoder = new DummyEncoder<>(null);
        encoder.encode(null); // should throw NPE
    }
}
