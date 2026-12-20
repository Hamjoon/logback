package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link DummyEncoder}.
 *
 * The test cases cover:
 * <ul>
 *   <li>All public methods and constructors.</li>
 *   <li>Normal behaviour with default settings.</li>
 *   <li>Behaviour when a custom {@link Charset} is supplied.</li>
 *   <li>Edge‑cases for header/footer handling (null, empty strings).</li>
 *   <li>Verification that the internal {@code val} field is honoured by {@code encode}.</li>
 * </ul>
 */
public class DummyEncoderTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  List of public methods (including constructors)                     */
    /* ---------------------------------------------------------------------- */
    // public DummyEncoder()
    // public DummyEncoder(String val)
    // public Charset getCharset()
    // public void setCharset(Charset charset)
    // public byte[] encode(E event)
    // public byte[] headerBytes()
    // public byte[] footerBytes()
    // public String getFileHeader()
    // public void setFileHeader(String fileHeader)
    // public String getFileFooter()
    // public void setFileFooter(String fileFooter)

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorAndEncode() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // default val is DummyEncoder.DUMMY ("dummy" + line separator)
        byte[] bytes = encoder.encode(new Object());
        String result = new String(bytes);
        assertEquals(DummyEncoder.DUMMY, result);
    }

    @Test
    public void testConstructorWithCustomVal() {
        String custom = "customValue";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] bytes = encoder.encode(new Object());
        assertEquals(custom, new String(bytes));
    }

    @Test
    public void testCharsetSetterAndGetter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.getCharset());

        encoder.setCharset(StandardCharsets.UTF_8);
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset());
    }

    @Test
    public void testEncodeRespectsCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // value containing a non‑ASCII character
        encoder = new DummyEncoder<>("café" + CoreConstants.LINE_SEPARATOR);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] bytes = encoder.encode(new Object());
        // verify that bytes are UTF‑8 encoded
        assertArrayEquals("café".concat(CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testEncodeFallsBackToDefaultCharsetWhenCharsetIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("plain");
        // ensure charset is null (default)
        encoder.setCharset(null);
        byte[] bytes = encoder.encode(new Object());

        // compare using the platform default charset
        assertArrayEquals("plain".getBytes(), bytes);
    }

    @Test
    public void testHeaderBytesWhenFileHeaderIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader(null);
        byte[] header = encoder.headerBytes();
        // Expected empty byte array (no header, no line separator)
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void testHeaderBytesWhenFileHeaderIsEmptyString() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        // Empty string does not trigger line separator
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void testHeaderBytesWhenFileHeaderIsNonEmpty() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String headerStr = "HEADER";
        encoder.setFileHeader(headerStr);
        byte[] header = encoder.headerBytes();

        // Should be headerStr + line separator, encoded with default charset
        String expected = headerStr + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytesRespectsCustomCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("Üñïçødë");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] header = encoder.headerBytes();

        String expected = "Üñïçødë" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), header);
    }

    @Test
    public void testFooterBytesWhenFileFooterIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testFooterBytesWhenFileFooterIsNonNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String footer = "FOOTER";
        encoder.setFileFooter(footer);
        byte[] footerBytes = encoder.footerBytes();
        assertArrayEquals(footer.getBytes(), footerBytes);
    }

    @Test
    public void testFooterBytesRespectsCustomCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("ßøøtër");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] footerBytes = encoder.footerBytes();

        assertArrayEquals("ßøøtër".getBytes(StandardCharsets.UTF_8), footerBytes);
    }

    @Test
    public void testGetSetFileHeader() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.getFileHeader());

        encoder.setFileHeader("myHeader");
        assertEquals("myHeader", encoder.getFileHeader());
    }

    @Test
    public void testGetSetFileFooter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.getFileFooter());

        encoder.setFileFooter("myFooter");
        assertEquals("myFooter", encoder.getFileFooter());
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Edge‑case / exception scenarios                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetCharsetToNullAfterHavingACharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setCharset(null); // reset to default

        // Encode a string containing non‑ASCII chars; result should be platform default
        encoder = new DummyEncoder<>("é");
        byte[] bytes = encoder.encode(new Object());

        // Using platform default charset for verification
        assertArrayEquals("é".getBytes(), bytes);
    }

    @Test
    public void testEncodeWithNullEventDoesNotThrow() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // encode method ignores the event argument, so passing null should be safe
        byte[] bytes = encoder.encode(null);
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), bytes);
    }

    @Test
    public void testHeaderWhenFileHeaderContainsLineSeparatorItself() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String customHeader = "line1" + CoreConstants.LINE_SEPARATOR + "line2";
        encoder.setFileHeader(customHeader);
        byte[] header = encoder.headerBytes();

        // Expected: customHeader + additional line separator (because sb length > 0)
        String expected = customHeader + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testFooterWhenFileFooterIsEmptyString() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("");
        byte[] footer = encoder.footerBytes();

        // Empty string should produce a zero‑length byte array (not null)
        assertNotNull(footer);
        assertEquals(0, footer.length);
    }
}
