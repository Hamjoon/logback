package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoderTest {

    /* ----------------------------------------------------------------------
     *  Public method list (extracted from DummyEncoder)
     * ----------------------------------------------------------------------
     *
     * public Charset getCharset()
     * public void setCharset(Charset charset)
     * public DummyEncoder()
     * public DummyEncoder(String val)
     * public byte[] encode(E event)
     * public byte[] headerBytes()
     * public byte[] footerBytes()
     * public String getFileHeader()
     * public void setFileHeader(String fileHeader)
     * public String getFileFooter()
     * public void setFileFooter(String fileFooter)
     *
     * ---------------------------------------------------------------------- */

    /** Basic test for the no‑arg constructor and default values. */
    @Test
    public void testNoArgConstructorDefaults() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        // default internal value is DummyEncoder.DUMMY
        byte[] bytes = enc.encode("anyEvent");
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), bytes);
        assertNull(enc.getCharset());
        assertNull(enc.getFileHeader());
        assertNull(enc.getFileFooter());
    }

    /** Basic test for the constructor that accepts a custom value. */
    @Test
    public void testValConstructor() {
        String custom = "myCustomValue" + CoreConstants.LINE_SEPARATOR;
        DummyEncoder<String> enc = new DummyEncoder<>(custom);
        assertArrayEquals(custom.getBytes(), enc.encode("ignored"));
    }

    /** Test getCharset / setCharset behaviour and its effect on encodeString. */
    @Test
    public void testCharsetSettingAffectsEncoding() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        enc.setCharset(StandardCharsets.UTF_8);
        assertEquals(StandardCharsets.UTF_8, enc.getCharset());

        // encodeString is package‑private, but we can reach it from the test class
        // because the test resides in the same package.
        byte[] utf8Bytes = enc.encode("ignored");
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(StandardCharsets.UTF_8), utf8Bytes);
    }

    /** Edge case: charset set to null should fall back to platform default. */
    @Test
    public void testEncodeWithNullCharsetFallsBackToDefault() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        enc.setCharset(null); // explicitly null
        byte[] bytes = enc.encode("ignored");
        // We cannot know the platform default charset, but we can assert that the
        // returned array equals the result of String#getBytes() without charset.
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), bytes);
    }

    /** Test headerBytes when fileHeader is null – should return an empty array. */
    @Test
    public void testHeaderBytesWhenHeaderIsNull() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        enc.setFileHeader(null);
        byte[] header = enc.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    /** Test headerBytes when fileHeader is non‑null – should include line separator. */
    @Test
    public void testHeaderBytesWhenHeaderIsPresent() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        String hdr = "HEADER";
        enc.setFileHeader(hdr);
        byte[] header = enc.headerBytes();

        String expected = hdr + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    /** Test headerBytes with a custom charset. */
    @Test
    public void testHeaderBytesWithCustomCharset() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        enc.setCharset(StandardCharsets.UTF_16);
        enc.setFileHeader("H");
        byte[] header = enc.headerBytes();

        String expected = "H" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_16), header);
    }

    /** Test footerBytes returns null when fileFooter is null. */
    @Test
    public void testFooterBytesWhenFooterIsNull() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        enc.setFileFooter(null);
        assertNull(enc.footerBytes());
    }

    /** Test footerBytes returns the exact bytes of the footer (no line separator). */
    @Test
    public void testFooterBytesWhenFooterIsPresent() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        String foot = "FOOTER";
        enc.setFileFooter(foot);
        byte[] footer = enc.footerBytes();
        assertArrayEquals(foot.getBytes(), footer);
    }

    /** Test footerBytes with an empty string – should return a zero‑length array. */
    @Test
    public void testFooterBytesWithEmptyString() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        enc.setFileFooter("");
        byte[] footer = enc.footerBytes();
        assertNotNull(footer);
        assertEquals(0, footer.length);
    }

    /** Test footerBytes with a custom charset. */
    @Test
    public void testFooterBytesWithCustomCharset() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        enc.setCharset(StandardCharsets.UTF_16);
        enc.setFileFooter("F");
        byte[] footer = enc.footerBytes();
        assertArrayEquals("F".getBytes(StandardCharsets.UTF_16), footer);
    }

    /** Verify that getters and setters for fileHeader work as expected. */
    @Test
    public void testFileHeaderGetterSetter() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        assertNull(enc.getFileHeader());

        String header = "MyHeader";
        enc.setFileHeader(header);
        assertEquals(header, enc.getFileHeader());
    }

    /** Verify that getters and setters for fileFooter work as expected. */
    @Test
    public void testFileFooterGetterSetter() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        assertNull(enc.getFileFooter());

        String footer = "MyFooter";
        enc.setFileFooter(footer);
        assertEquals(footer, enc.getFileFooter());
    }

    /** Edge case: encodeString with characters not representable in the chosen charset. */
    @Test
    public void testEncodeStringWithUnsupportedCharacters() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        // Use ISO‑8859‑1 which cannot represent the Euro sign (€)
        enc.setCharset(StandardCharsets.ISO_8859_1);
        String text = "Euro sign: €";
        byte[] bytes = enc.encodeString(text);
        // The unsupported character will be replaced by '?' (0x3F) in the default
        // charset conversion. Verify that the length matches and that the
        // replacement character is present.
        String decoded = new String(bytes, StandardCharsets.ISO_8859_1);
        assertTrue(decoded.contains("?"));
    }

    /** Edge case: header() when fileHeader is an empty string – should still add line separator. */
    @Test
    public void testHeaderWhenHeaderIsEmptyString() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        enc.setFileHeader("");
        byte[] header = enc.headerBytes();

        // Empty string + line separator
        String expected = CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    /** Edge case: calling encode(null) – the method ignores the event argument. */
    @Test
    public void testEncodeWithNullEvent() {
        DummyEncoder<String> enc = new DummyEncoder<>();
        byte[] result = enc.encode(null);
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), result);
    }
}
