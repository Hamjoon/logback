package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoderTest {

    /* --------------------------------------------------------------------- */
    /* 1. Constructor & basic encode                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void defaultConstructor_encodesDefaultDummy() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        byte[] result = encoder.encode(null);
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), result);
    }

    @Test
    public void constructorWithValue_encodesProvidedString() {
        String custom = "custom-value";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] result = encoder.encode(null);
        assertArrayEquals(custom.getBytes(), result);
    }

    /* --------------------------------------------------------------------- */
    /* 2. Charset handling                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void charsetCanBeSetAndRetrieved() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset());
    }

    @Test
    public void encodeUsesProvidedCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
        // use a value that contains a non‑ASCII character to prove charset usage
        encoder = new DummyEncoder<>("çå®");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] expected = "çå®".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, encoder.encode(null));
    }

    @Test
    public void encodeFallsBackToPlatformCharsetWhenCharsetIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("plain");
        // ensure charset field is null (default)
        assertNull(encoder.getCharset());
        byte[] expected = "plain".getBytes(); // platform default charset
        assertArrayEquals(expected, encoder.encode(null));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Header handling (null, empty, non‑empty)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void headerBytesReturnsEmptyArrayWhenFileHeaderIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader(null);
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void headerBytesReturnsEmptyArrayWhenFileHeaderIsEmptyString() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void headerBytesContainsHeaderAndLineSeparatorWhenNonEmpty() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String hdr = "my-header";
        encoder.setFileHeader(hdr);
        byte[] headerBytes = encoder.headerBytes();

        String expectedString = hdr + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedString.getBytes(), headerBytes);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Footer handling (null vs non‑null)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void footerBytesReturnsNullWhenFileFooterIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void footerBytesReturnsExactFooterWhenNonNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String foot = "my-footer";
        encoder.setFileFooter(foot);
        byte[] footerBytes = encoder.footerBytes();
        assertArrayEquals(foot.getBytes(), footerBytes);
    }

    /* --------------------------------------------------------------------- */
    /* 5. Getter / Setter round‑trip for header & footer                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void setAndGetFileHeaderWorks() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String hdr = "header‑value";
        encoder.setFileHeader(hdr);
        assertEquals(hdr, encoder.getFileHeader());
    }

    @Test
    public void setAndGetFileFooterWorks() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String ftr = "footer‑value";
        encoder.setFileFooter(ftr);
        assertEquals(ftr, encoder.getFileFooter());
    }

    /* --------------------------------------------------------------------- */
    /* 6. Encode with a value that already contains a line separator        */
    /* --------------------------------------------------------------------- */

    @Test
    public void encodePreservesLineSeparatorsInValue() {
        String lineSep = CoreConstants.LINE_SEPARATOR;
        String value = "first" + lineSep + "second";
        DummyEncoder<Object> encoder = new DummyEncoder<>(value);
        assertArrayEquals(value.getBytes(), encoder.encode(null));
    }

    /* --------------------------------------------------------------------- */
    /* 7. Verify that inherited lifecycle methods are usable (basic sanity) */
    /* --------------------------------------------------------------------- */

    @Test
    public void lifecycleMethodsCanBeInvokedWithoutException() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // start/stop are defined in EncoderBase (via ContextAwareBase)
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse(encoder.isStarted());
    }
}
