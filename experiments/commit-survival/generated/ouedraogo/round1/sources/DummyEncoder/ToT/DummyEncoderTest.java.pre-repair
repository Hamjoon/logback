package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoderTest {

    /*** 1.  Constructor & basic encode behaviour ***/

    @Test
    public void defaultConstructor_encodesDefaultDummyString() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        // default val is "dummy" + line separator
        byte[] bytes = encoder.encode(null);
        assertArrayEquals(("dummy" + CoreConstants.LINE_SEPARATOR).getBytes(), bytes);
    }

    @Test
    public void constructorWithCustomVal_encodesProvidedString() {
        String custom = "my‑custom‑value";
        DummyEncoder<String> encoder = new DummyEncoder<>(custom);
        assertArrayEquals(custom.getBytes(), encoder.encode(null));
    }

    /*** 2.  Charset handling for encodeString (used by encode, header, footer) ***/

    @Test
    public void encodeString_usesDefaultCharsetWhenCharsetIsNull() {
        DummyEncoder<String> encoder = new DummyEncoder<>("abc");
        // charset is null by default
        byte[] expected = "abc".getBytes(); // platform default charset
        assertArrayEquals(expected, encoder.encode(null));
    }

    @Test
    public void encodeString_respectsExplicitCharset() {
        DummyEncoder<String> encoder = new DummyEncoder<>("π");
        encoder.setCharset(StandardCharsets.UTF_16);
        byte[] expected = "π".getBytes(StandardCharsets.UTF_16);
        assertArrayEquals(expected, encoder.encode(null));
    }

    @Test
    public void getSetCharset_roundTrip() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset());
    }

    /*** 3.  Header handling ***/

    @Test
    public void headerBytes_returnsEmptyWhenFileHeaderIsNull() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setFileHeader(null);
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void headerBytes_includesLineSeparatorWhenHeaderIsNonNull() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setFileHeader("myHeader");
        byte[] header = encoder.headerBytes();
        String expected = "myHeader" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void headerBytes_doesNotAddSeparatorWhenHeaderIsEmptyString() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        // Empty string leads to sb length 0, therefore no separator is appended
        assertEquals(0, header.length);
    }

    @Test
    public void headerBytes_respectsCharset() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setFileHeader("ヘッダー"); // Japanese characters
        encoder.setCharset(StandardCharsets.UTF_16);
        byte[] header = encoder.headerBytes();
        String expected = "ヘッダー" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_16), header);
    }

    /*** 4.  Footer handling ***/

    @Test
    public void footerBytes_returnsNullWhenFileFooterIsNull() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setFileFooter(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void footerBytes_returnsEncodedFooterWhenSet() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setFileFooter("myFooter");
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("myFooter".getBytes(), footer);
    }

    @Test
    public void footerBytes_respectsCharset() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setFileFooter("フッター"); // Japanese characters
        encoder.setCharset(StandardCharsets.UTF_16);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("フッター".getBytes(StandardCharsets.UTF_16), footer);
    }

    /*** 5.  Getters & Setters for fileHeader / fileFooter ***/

    @Test
    public void setGetFileHeader_roundTrip() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setFileHeader("headerValue");
        assertEquals("headerValue", encoder.getFileHeader());
    }

    @Test
    public void setGetFileFooter_roundTrip() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.setFileFooter("footerValue");
        assertEquals("footerValue", encoder.getFileFooter());
    }

    /*** 6.  Interaction between header/footer and charset after start/stop lifecycle (no‑op but exercised) ***/

    @Test
    public void lifecycleMethodsDoNotAffectEncoding() {
        DummyEncoder<String> encoder = new DummyEncoder<>();
        // EncoderBase implements LifeCycle; start/stop are no‑op for DummyEncoder
        encoder.start();
        encoder.setFileHeader("h");
        encoder.setFileFooter("f");
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.stop();

        // Verify header and footer still correctly encoded
        assertArrayEquals(("h" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8), encoder.headerBytes());
        assertArrayEquals("f".getBytes(StandardCharsets.UTF_8), encoder.footerBytes());
    }
}
