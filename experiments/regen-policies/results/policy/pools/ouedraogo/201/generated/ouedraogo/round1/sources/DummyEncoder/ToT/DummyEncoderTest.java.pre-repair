package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class DummyEncoderTest {

    /*** Constructor and default field tests ***/

    @Test
    public void defaultConstructor_initialisesFieldsCorrectly() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // default value should be DUMMY (contains line separator)
        assertEquals(DummyEncoder.DUMMY, getInternalVal(encoder));
        assertNull(encoder.getFileHeader());
        assertNull(encoder.getFileFooter());
        assertNull(encoder.getCharset());
    }

    @Test
    public void constructorWithCustomVal_setsVal() {
        String custom = "custom-value";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        assertEquals(custom, getInternalVal(encoder));
    }

    /*** Charset handling ***/

    @Test
    public void charsetCanBeSetAndRetrieved() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        Charset cs = StandardCharsets.UTF_16;
        encoder.setCharset(cs);
        assertEquals(cs, encoder.getCharset());
    }

    @Test
    public void encodeStringUsesDefaultCharsetWhenNoneSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("π");
        // No charset set → platform default (we cannot guarantee which, so compare using getBytes() without charset)
        byte[] expected = "π".getBytes();
        byte[] actual = invokeEncodeString(encoder, "π");
        assertArrayEquals(expected, actual);
    }

    @Test
    public void encodeStringUsesProvidedCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("π");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] expected = "π".getBytes(StandardCharsets.UTF_8);
        byte[] actual = invokeEncodeString(encoder, "π");
        assertArrayEquals(expected, actual);
    }

    @Test
    public void encodeRespectsCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("µ");
        encoder.setCharset(StandardCharsets.UTF_16BE);
        byte[] expected = "µ".getBytes(StandardCharsets.UTF_16BE);
        byte[] actual = encoder.encode(new Object());
        assertArrayEquals(expected, actual);
    }

    /*** Header handling ***/

    @Test
    public void headerBytesReturnsEmptyArrayWhenNoHeaderSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void headerBytesReturnsEmptyArrayWhenHeaderIsEmptyString() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void headerBytesAppendsLineSeparatorWhenHeaderPresent() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String hdr = "my-header";
        encoder.setFileHeader(hdr);
        byte[] header = encoder.headerBytes();
        String expected = hdr + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, new String(header));
    }

    @Test
    public void headerBytesRespectsCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("αβγ");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] header = encoder.headerBytes();
        String expected = "αβγ" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), header);
    }

    /*** Footer handling ***/

    @Test
    public void footerBytesReturnsNullWhenNoFooterSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.footerBytes());
    }

    @Test
    public void footerBytesReturnsBytesOfFooterWhenSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String foot = "my-footer";
        encoder.setFileFooter(foot);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals(foot.getBytes(), footer);
    }

    @Test
    public void footerBytesRespectsCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("δεζ");
        encoder.setCharset(StandardCharsets.UTF_16LE);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("δεζ".getBytes(StandardCharsets.UTF_16LE), footer);
    }

    /*** Encode method ***/

    @Test
    public void encodeReturnsBytesOfDefaultVal() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        byte[] result = encoder.encode(new Object());
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), result);
    }

    @Test
    public void encodeReturnsBytesOfCustomVal() {
        String custom = "custom-event";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] result = encoder.encode(new Object());
        assertArrayEquals(custom.getBytes(), result);
    }

    @Test
    public void encodeUsesCharsetIfSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("ß");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] result = encoder.encode(new Object());
        assertArrayEquals("ß".getBytes(StandardCharsets.UTF_8), result);
    }

    /*** Getter / Setter for fileHeader and fileFooter ***/

    @Test
    public void setAndGetFileHeaderRoundTrip() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String hdr = "header-data";
        encoder.setFileHeader(hdr);
        assertEquals(hdr, encoder.getFileHeader());
    }

    @Test
    public void setAndGetFileFooterRoundTrip() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String ftr = "footer-data";
        encoder.setFileFooter(ftr);
        assertEquals(ftr, encoder.getFileFooter());
    }

    /*** Helper methods to access package‑private members ***/

    /**
     * Retrieves the internal {@code val} field using reflection.
     */
    private String getInternalVal(DummyEncoder<?> encoder) {
        try {
            java.lang.reflect.Field f = DummyEncoder.class.getDeclaredField("val");
            f.setAccessible(true);
            return (String) f.get(encoder);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Invokes the package‑private {@code encodeString} method via reflection.
     */
    private byte[] invokeEncodeString(DummyEncoder<?> encoder, String s) {
        try {
            java.lang.reflect.Method m = DummyEncoder.class.getDeclaredMethod("encodeString", String.class);
            m.setAccessible(true);
            return (byte[]) m.invoke(encoder, s);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
