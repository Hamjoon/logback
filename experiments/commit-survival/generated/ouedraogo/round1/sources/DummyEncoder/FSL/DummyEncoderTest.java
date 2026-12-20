package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoderTest {

    // -----------------------------------------------------------------
    //  Constructor and basic encode() behaviour
    // -----------------------------------------------------------------
    @Test
    public void defaultConstructorUsesDummyValue() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // default charset = null -> platform default charset is used
        byte[] encoded = encoder.encode(new Object());
        String result = new String(encoded, Charset.defaultCharset());
        assertEquals(DummyEncoder.DUMMY, result);
    }

    @Test
    public void customValueConstructorIsHonoured() {
        String custom = "custom-value";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] encoded = encoder.encode(null);
        String result = new String(encoded, Charset.defaultCharset());
        assertEquals(custom, result);
    }

    // -----------------------------------------------------------------
    //  Charset handling
    // -----------------------------------------------------------------
    @Test
    public void encodeRespectsExplicitCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("charset-test");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] encoded = encoder.encode(null);
        // verify that bytes are UTF‑8 encoded
        assertArrayEquals("charset-test".getBytes(StandardCharsets.UTF_8), encoded);
    }

    @Test
    public void encodeFallsBackToDefaultWhenCharsetIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("default-charset");
        // explicitly ensure charset is null
        encoder.setCharset(null);
        byte[] encoded = encoder.encode(null);
        assertArrayEquals("default-charset".getBytes(Charset.defaultCharset()), encoded);
    }

    @Test
    public void getAndSetCharsetRoundTrip() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.getCharset());

        encoder.setCharset(StandardCharsets.ISO_8859_1);
        assertEquals(StandardCharsets.ISO_8859_1, encoder.getCharset());
    }

    // -----------------------------------------------------------------
    //  Header handling
    // -----------------------------------------------------------------
    @Test
    public void headerIsEmptyWhenFileHeaderIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader(null);
        byte[] header = encoder.headerBytes();
        assertEquals(0, header.length);
    }

    @Test
    public void headerContainsHeaderAndLineSeparatorWhenFileHeaderIsSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("myHeader");
        byte[] headerBytes = encoder.headerBytes();

        String expected = "myHeader" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, new String(headerBytes, Charset.defaultCharset()));
    }

    @Test
    public void headerDoesNotAddSeparatorWhenFileHeaderIsEmptyString() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] headerBytes = encoder.headerBytes();

        // empty string should produce zero‑length array
        assertEquals(0, headerBytes.length);
    }

    @Test
    public void headerUsesSpecifiedCharsetWhenSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("header-utf8");
        encoder.setCharset(StandardCharsets.UTF_8);

        byte[] headerBytes = encoder.headerBytes();
        String expected = "header-utf8" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), headerBytes);
    }

    // -----------------------------------------------------------------
    //  Footer handling
    // -----------------------------------------------------------------
    @Test
    public void footerIsNullWhenFileFooterIsNotSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void footerContainsFooterWhenFileFooterIsSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("myFooter");
        byte[] footer = encoder.footerBytes();

        assertEquals("myFooter", new String(footer, Charset.defaultCharset()));
    }

    @Test
    public void footerRespectsCharsetWhenProvided() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("footer-utf8");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] footer = encoder.footerBytes();

        assertArrayEquals("footer-utf8".getBytes(StandardCharsets.UTF_8), footer);
    }

    // -----------------------------------------------------------------
    //  Accessors for fileHeader and fileFooter
    // -----------------------------------------------------------------
    @Test
    public void getAndSetFileHeaderRoundTrip() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("header-value");
        assertEquals("header-value", encoder.getFileHeader());
    }

    @Test
    public void getAndSetFileFooterRoundTrip() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("footer-value");
        assertEquals("footer-value", encoder.getFileFooter());
    }

    // -----------------------------------------------------------------
    //  encodeString is exercised indirectly via encode(), header() and footer()
    // -----------------------------------------------------------------
    @Test
    public void encodeStringProducesSameResultAsEncodeWhenCharsetIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("direct-test");
        encoder.setCharset(null);
        byte[] viaEncode = encoder.encode(null);
        // invoke the private encodeString through reflection to double‑check
        try {
            java.lang.reflect.Method m = DummyEncoder.class.getDeclaredMethod("encodeString", String.class);
            m.setAccessible(true);
            byte[] viaReflect = (byte[]) m.invoke(encoder, "direct-test");
            assertArrayEquals(viaReflect, viaEncode);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
