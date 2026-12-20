package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoderTest {

    // -----------------------------------------------------------------
    // Constructor and basic getters/setters
    // -----------------------------------------------------------------
    @Test
    public void defaultConstructorInitialisesDefaultValue() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // the default value is DummyEncoder.DUMMY
        assertEquals(DummyEncoder.DUMMY, getInternalVal(encoder));
    }

    @Test
    public void valueConstructorOverridesDefaultValue() {
        String custom = "custom-value";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        assertEquals(custom, getInternalVal(encoder));
    }

    @Test
    public void charsetGetterAndSetterWork() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.getCharset());

        encoder.setCharset(StandardCharsets.UTF_8);
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset());

        encoder.setCharset(StandardCharsets.ISO_8859_1);
        assertEquals(StandardCharsets.ISO_8859_1, encoder.getCharset());
    }

    // -----------------------------------------------------------------
    // encode() and encodeString()
    // -----------------------------------------------------------------
    @Test
    public void encodeUsesDefaultPlatformCharsetWhenNoneSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("plain-text");
        assertNull(encoder.getCharset());

        byte[] bytes = encoder.encode(new Object());
        assertArrayEquals("plain-text".getBytes(), bytes);
    }

    @Test
    public void encodeRespectsExplicitCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("π"); // non‑ASCII character
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] utf8 = encoder.encode(new Object());
        assertArrayEquals("π".getBytes(StandardCharsets.UTF_8), utf8);

        encoder.setCharset(StandardCharsets.UTF_16BE);
        byte[] utf16 = encoder.encode(new Object());
        assertArrayEquals("π".getBytes(StandardCharsets.UTF_16BE), utf16);
    }

    // -----------------------------------------------------------------
    // headerBytes() – null, empty and non‑empty header handling
    // -----------------------------------------------------------------
    @Test
    public void headerBytesIsEmptyWhenNoHeaderSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        byte[] header = encoder.headerBytes();
        // No header => empty StringBuilder => empty byte array
        assertArrayEquals(new byte[0], header);
    }

    @Test
    public void headerBytesContainsHeaderAndLineSeparatorWhenHeaderIsNonEmpty() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("my-header");
        byte[] header = encoder.headerBytes();

        String expected = "my-header" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void headerBytesDoesNotAppendSeparatorWhenHeaderIsEmptyString() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();

        // Empty string => length 0 => no separator added
        assertArrayEquals(new byte[0], header);
    }

    // -----------------------------------------------------------------
    // footerBytes() – null and non‑null footer handling
    // -----------------------------------------------------------------
    @Test
    public void footerBytesIsNullWhenNoFooterSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.footerBytes());
    }

    @Test
    public void footerBytesReturnsEncodedFooterWhenSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("my-footer");
        byte[] footer = encoder.footerBytes();

        assertArrayEquals("my-footer".getBytes(), footer);
    }

    @Test
    public void footerBytesRespectsCharsetIfSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("ç");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] footer = encoder.footerBytes();

        assertArrayEquals("ç".getBytes(StandardCharsets.UTF_8), footer);
    }

    // -----------------------------------------------------------------
    // Combined scenario: header + footer with charset
    // -----------------------------------------------------------------
    @Test
    public void headerAndFooterEncodingWithCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("H");
        encoder.setFileFooter("F");
        encoder.setCharset(StandardCharsets.UTF_16BE);

        byte[] header = encoder.headerBytes();
        byte[] footer = encoder.footerBytes();

        String expectedHeader = "H" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedHeader.getBytes(StandardCharsets.UTF_16BE), header);
        assertArrayEquals("F".getBytes(StandardCharsets.UTF_16BE), footer);
    }

    // -----------------------------------------------------------------
    // Helper to read the private 'val' field (used only for assertions)
    // -----------------------------------------------------------------
    private String getInternalVal(DummyEncoder<?> encoder) {
        try {
            java.lang.reflect.Field f = DummyEncoder.class.getDeclaredField("val");
            f.setAccessible(true);
            return (String) f.get(encoder);
        } catch (Exception e) {
            throw new AssertionError("Unable to access internal field 'val'", e);
        }
    }
}
