package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoderTest {

    private DummyEncoder<String> encoder;

    @Before
    public void setUp() {
        // fresh instance for each test
        encoder = new DummyEncoder<>();
    }

    /** --------------------------------------------------------------------
     *  Public API extraction (for reference)
     *  --------------------------------------------------------------------
     *  DummyEncoder()
     *  DummyEncoder(String val)
     *  Charset getCharset()
     *  void setCharset(Charset charset)
     *  byte[] encode(E event)
     *  byte[] headerBytes()
     *  byte[] footerBytes()
     *  String getFileHeader()
     *  void setFileHeader(String fileHeader)
     *  String getFileFooter()
     *  void setFileFooter(String fileFooter)
     * -------------------------------------------------------------------- */

    /** --------------------------------------------------------------
     *  1. encode() – default constructor, default charset (null)
     *  -------------------------------------------------------------- */
    @Test
    public void encode_DefaultConstructor_UsesDefaultValAndPlatformCharset() {
        byte[] result = encoder.encode(null);
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), result);
    }

    /** --------------------------------------------------------------
     *  2. encode(String) – custom constructor value
     *  -------------------------------------------------------------- */
    @Test
    public void encode_CustomValueConstructor_ReturnsCustomBytes() {
        String custom = "my‑custom‑value";
        DummyEncoder<String> customEncoder = new DummyEncoder<>(custom);
        assertArrayEquals(custom.getBytes(), customEncoder.encode(null));
    }

    /** --------------------------------------------------------------
     *  3. Charset handling – UTF‑8 vs platform charset
     *  -------------------------------------------------------------- */
    @Test
    public void encode_WithExplicitCharset_UsesThatCharset() {
        String payload = "café";               // contains non‑ASCII character
        encoder.setCharset(StandardCharsets.UTF_8);
        // Use constructor that sets the payload
        DummyEncoder<String> utf8Encoder = new DummyEncoder<>(payload);
        utf8Encoder.setCharset(StandardCharsets.UTF_8);
        byte[] encoded = utf8Encoder.encode(null);
        assertArrayEquals(payload.getBytes(StandardCharsets.UTF_8), encoded);
    }

    /** --------------------------------------------------------------
     *  4. headerBytes() – when fileHeader is null
     *  -------------------------------------------------------------- */
    @Test
    public void headerBytes_FileHeaderNull_ReturnsEmptyArray() {
        encoder.setFileHeader(null);
        byte[] header = encoder.headerBytes();
        assertNotNull("headerBytes must never be null", header);
        assertEquals(0, header.length);
    }

    /** --------------------------------------------------------------
     *  5. headerBytes() – when fileHeader is empty string
     *  -------------------------------------------------------------- */
    @Test
    public void headerBytes_FileHeaderEmpty_ReturnsEmptyArray() {
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    /** --------------------------------------------------------------
     *  6. headerBytes() – non‑empty fileHeader
     *  -------------------------------------------------------------- */
    @Test
    public void headerBytes_FileHeaderNonEmpty_AppendsLineSeparator() {
        String hdr = "HEADER";
        encoder.setFileHeader(hdr);
        byte[] header = encoder.headerBytes();

        // Expected content: header + line separator
        String expected = hdr + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    /** --------------------------------------------------------------
     *  7. footerBytes() – when fileFooter is null
     *  -------------------------------------------------------------- */
    @Test
    public void footerBytes_FileFooterNull_ReturnsNull() {
        encoder.setFileFooter(null);
        assertNull("footerBytes should be null when fileFooter is null", encoder.footerBytes());
    }

    /** --------------------------------------------------------------
     *  8. footerBytes() – non‑null fileFooter
     *  -------------------------------------------------------------- */
    @Test
    public void footerBytes_FileFooterNonNull_ReturnsFooterBytes() {
        String ftr = "FOOTER";
        encoder.setFileFooter(ftr);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals(ftr.getBytes(), footer);
    }

    /** --------------------------------------------------------------
     *  9. get/set Charset round‑trip
     *  -------------------------------------------------------------- */
    @Test
    public void charset_GetSet_RoundTrip() {
        Charset cs = StandardCharsets.ISO_8859_1;
        encoder.setCharset(cs);
        assertSame(cs, encoder.getCharset());
    }

    /** --------------------------------------------------------------
     * 10. get/set FileHeader round‑trip
     *  -------------------------------------------------------------- */
    @Test
    public void fileHeader_GetSet_RoundTrip() {
        String hdr = "myHeader";
        encoder.setFileHeader(hdr);
        assertEquals(hdr, encoder.getFileHeader());
    }

    /** --------------------------------------------------------------
     * 11. get/set FileFooter round‑trip
     *  -------------------------------------------------------------- */
    @Test
    public void fileFooter_GetSet_RoundTrip() {
        String ftr = "myFooter";
        encoder.setFileFooter(ftr);
        assertEquals(ftr, encoder.getFileFooter());
    }

    /** --------------------------------------------------------------
     * 12. encodeString respects charset when charset is null (platform default)
     *     – this is indirectly validated by encode() tests above, but we
     *     include an explicit check using reflection to call the package‑
     *     private method.
     *  -------------------------------------------------------------- */
    @Test
    public void encodeString_NoCharset_UsesPlatformEncoding() throws Exception {
        // Access the package‑private method via reflection
        java.lang.reflect.Method m = DummyEncoder.class.getDeclaredMethod("encodeString", String.class);
        m.setAccessible(true);
        String sample = "sample";
        byte[] result = (byte[]) m.invoke(encoder, sample);
        assertArrayEquals(sample.getBytes(), result);
    }

    /** --------------------------------------------------------------
     * 13. encodeString respects explicit charset
     *  -------------------------------------------------------------- */
    @Test
    public void encodeString_WithCharset_UsesProvidedEncoding() throws Exception {
        encoder.setCharset(StandardCharsets.UTF_16);
        java.lang.reflect.Method m = DummyEncoder.class.getDeclaredMethod("encodeString", String.class);
        m.setAccessible(true);
        String sample = "sample";
        byte[] result = (byte[]) m.invoke(encoder, sample);
        assertArrayEquals(sample.getBytes(StandardCharsets.UTF_16), result);
    }

    /** --------------------------------------------------------------
     * 14. appendIfNotNull – internal helper (indirectly exercised)
     *     We verify that a null value does not affect the header bytes.
     *  -------------------------------------------------------------- */
    @Test
    public void headerBytes_NullHeaderDoesNotAddSeparator() {
        encoder.setFileHeader(null);
        // No footer set, so header should be empty (no separator)
        byte[] header = encoder.headerBytes();
        assertEquals(0, header.length);
    }
}
