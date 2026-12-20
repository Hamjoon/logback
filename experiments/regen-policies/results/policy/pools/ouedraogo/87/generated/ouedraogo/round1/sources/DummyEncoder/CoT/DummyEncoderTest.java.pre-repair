package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoderTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including constructors) in DummyEncoder
     * ---------------------------------------------------------------------- */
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

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorEncodesDummyConstant() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        byte[] result = encoder.encode(new Object()); // event is ignored
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), result);
    }

    @Test
    public void testStringConstructorUsesProvidedValue() {
        String custom = "myCustomValue";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] result = encoder.encode(null); // event ignored
        assertArrayEquals(custom.getBytes(), result);
    }

    @Test
    public void testCharsetNullUsesPlatformDefault() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("charsetTest");
        // charset is null by default
        byte[] result = encoder.encode(null);
        assertArrayEquals("charsetTest".getBytes(), result);
    }

    @Test
    public void testCharsetSetAffectsEncoding() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("äöü");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] result = encoder.encode(null);
        assertArrayEquals("äöü".getBytes(StandardCharsets.UTF_8), result);
    }

    @Test
    public void testHeaderBytesWithNullHeaderReturnsEmptyArray() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader(null);
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void testHeaderBytesWithNonNullHeaderAddsLineSeparator() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("HEADER");
        byte[] header = encoder.headerBytes();
        String expected = "HEADER" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytesRespectsCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("漢字");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] header = encoder.headerBytes();
        String expected = "漢字" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), header);
    }

    @Test
    public void testFooterBytesWhenNullReturnsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testFooterBytesWhenEmptyStringReturnsEmptyArray() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("");
        byte[] footer = encoder.footerBytes();
        assertNotNull(footer);
        assertEquals(0, footer.length);
    }

    @Test
    public void testFooterBytesWithNonNullValue() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("FOOTER");
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("FOOTER".getBytes(), footer);
    }

    @Test
    public void testFooterBytesRespectsCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("µß");
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("µß".getBytes(StandardCharsets.ISO_8859_1), footer);
    }

    @Test
    public void testGetterSetterFileHeader() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("myHeader");
        assertEquals("myHeader", encoder.getFileHeader());
    }

    @Test
    public void testGetterSetterFileFooter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("myFooter");
        assertEquals("myFooter", encoder.getFileFooter());
    }

    @Test
    public void testGetterSetterCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        Charset cs = StandardCharsets.UTF_16;
        encoder.setCharset(cs);
        assertEquals(cs, encoder.getCharset());
    }

    /* ----------------------------------------------------------------------
     * Edge case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEncodeWithNullStringConstructorAndCharsetSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>(null);
        encoder.setCharset(StandardCharsets.UTF_8);
        // encodeString should handle null value gracefully – it will NPE if we try to call getBytes on null.
        // The class does not guard against null 'val', so this test expects a NullPointerException.
        try {
            encoder.encode(null);
            fail("Expected NullPointerException when val is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testHeaderWhenFileHeaderIsEmptyStringDoesNotAddSeparator() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        // Empty string -> builder length == 0, no separator added.
        assertEquals(0, header.length);
    }

    @Test
    public void testHeaderWhenFileHeaderIsWhitespaceOnlyAddsSeparator() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("   ");
        byte[] header = encoder.headerBytes();
        String expected = "   " + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testFooterWhenFileFooterIsWhitespaceOnlyRespectsValue() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("   ");
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("   ".getBytes(), footer);
    }

    @Test
    public void testEncodeIgnoresEventParameter() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("eventIgnored");
        Object dummyEvent = new Object() {
            @Override
            public String toString() {
                return "DifferentValue";
            }
        };
        byte[] result = encoder.encode(dummyEvent);
        assertArrayEquals("eventIgnored".getBytes(), result);
    }

    @Test
    public void testMultipleCharsetChangesAffectSubsequentCalls() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("multiCharset");
        encoder.setCharset(StandardCharsets.UTF_8);
        assertArrayEquals("multiCharset".getBytes(StandardCharsets.UTF_8), encoder.encode(null));

        encoder.setCharset(StandardCharsets.ISO_8859_1);
        assertArrayEquals("multiCharset".getBytes(StandardCharsets.ISO_8859_1), encoder.encode(null));
    }

    @Test
    public void testHeaderAndFooterWithSameCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setFileHeader("H");
        encoder.setFileFooter("F");

        byte[] header = encoder.headerBytes();
        byte[] footer = encoder.footerBytes();

        assertArrayEquals(("H" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8), header);
        assertArrayEquals("F".getBytes(StandardCharsets.UTF_8), footer);
    }
}
