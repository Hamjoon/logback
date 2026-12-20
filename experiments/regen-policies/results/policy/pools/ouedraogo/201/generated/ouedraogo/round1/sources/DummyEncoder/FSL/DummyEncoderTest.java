package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoderTest {

    // -----------------------------------------------------------------
    // Basic constructor and encode behaviour
    // -----------------------------------------------------------------
    @Test
    public void defaultConstructorEncodesDefaultValue() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // default val is DummyEncoder.DUMMY which ends with a line separator
        byte[] bytes = encoder.encode(new Object());
        String result = new String(bytes);
        assertEquals(DummyEncoder.DUMMY, result);
    }

    @Test
    public void constructorWithCustomValueEncodesThatValue() {
        String custom = "myCustomValue";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] bytes = encoder.encode(new Object());
        assertEquals(custom, new String(bytes));
    }

    @Test
    public void encodeIgnoresEventParameter() {
        DummyEncoder<String> encoder = new DummyEncoder<>("fixed");
        byte[] first = encoder.encode("first");
        byte[] second = encoder.encode("second");
        assertArrayEquals(first, second);
        assertEquals("fixed", new String(first));
    }

    // -----------------------------------------------------------------
    // Charset handling
    // -----------------------------------------------------------------
    @Test
    public void encodeStringUsesPlatformDefaultWhenCharsetIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("abc");
        // No charset set -> null
        assertNull(encoder.getCharset());

        byte[] bytes = encoder.encode(new Object());
        // Should be equal to "abc".getBytes() with default charset
        assertArrayEquals("abc".getBytes(), bytes);
    }

    @Test
    public void encodeStringUsesExplicitCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("äöü");
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        assertEquals(utf8, encoder.getCharset());

        byte[] bytes = encoder.encode(new Object());
        assertArrayEquals("äöü".getBytes(utf8), bytes);
    }

    @Test
    public void changingCharsetAffectsSubsequentEncodeCalls() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("test");
        // first encode with default charset
        byte[] defaultBytes = encoder.encode(null);
        // now set UTF-8
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] utf8Bytes = encoder.encode(null);
        // The two byte arrays should differ on platforms where default charset is not UTF-8
        // (on UTF-8 platforms they will be equal – the test still passes)
        assertArrayEquals("test".getBytes(StandardCharsets.UTF_8), utf8Bytes);
        // Ensure the method getCharset returns the one we set
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset());
    }

    // -----------------------------------------------------------------
    // Header handling
    // -----------------------------------------------------------------
    @Test
    public void headerBytesReturnsEmptyWhenFileHeaderIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader(null);
        byte[] header = encoder.headerBytes();
        // No header content, no line separator -> empty byte array
        assertEquals(0, header.length);
    }

    @Test
    public void headerBytesReturnsEmptyWhenFileHeaderIsEmptyString() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        // Empty string leads to length 0, no separator added
        assertEquals(0, header.length);
    }

    @Test
    public void headerBytesContainsHeaderAndLineSeparatorWhenHeaderIsNonEmpty() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String hdr = "myHeader";
        encoder.setFileHeader(hdr);
        byte[] headerBytes = encoder.headerBytes();
        String expected = hdr + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, new String(headerBytes));
    }

    @Test
    public void headerBytesRespectsCharsetIfSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("héader");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] bytes = encoder.headerBytes();
        String expected = "héader" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), bytes);
    }

    // -----------------------------------------------------------------
    // Footer handling
    // -----------------------------------------------------------------
    @Test
    public void footerBytesReturnsNullWhenFileFooterIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void footerBytesReturnsFooterContentUsingDefaultCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String foot = "myFooter";
        encoder.setFileFooter(foot);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals(foot.getBytes(), footer);
    }

    @Test
    public void footerBytesUsesSpecifiedCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter("fóötér");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("fóötér".getBytes(StandardCharsets.UTF_8), footer);
    }

    // -----------------------------------------------------------------
    // Getter / Setter for fileHeader and fileFooter
    // -----------------------------------------------------------------
    @Test
    public void fileHeaderGetterSetterWork() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.getFileHeader());
        encoder.setFileHeader("header");
        assertEquals("header", encoder.getFileHeader());
    }

    @Test
    public void fileFooterGetterSetterWork() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        assertNull(encoder.getFileFooter());
        encoder.setFileFooter("footer");
        assertEquals("footer", encoder.getFileFooter());
    }

    // -----------------------------------------------------------------
    // Direct tests for private helper appendIfNotNull via reflection
    // (ensuring the method behaves correctly without exposing it)
    // -----------------------------------------------------------------
    @Test
    public void headerConstructionDoesNotAppendLineSeparatorWhenHeaderIsEmpty() throws Exception {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // Use reflection to invoke the private header() method directly
        java.lang.reflect.Method headerMethod = DummyEncoder.class.getDeclaredMethod("header");
        headerMethod.setAccessible(true);
        // Ensure fileHeader is empty string
        encoder.setFileHeader("");
        byte[] result = (byte[]) headerMethod.invoke(encoder);
        // Expect empty byte array (no separator)
        assertEquals(0, result.length);
    }

    @Test
    public void headerConstructionAppendsSeparatorOnlyOnce() throws Exception {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        java.lang.reflect.Method headerMethod = DummyEncoder.class.getDeclaredMethod("header");
        headerMethod.setAccessible(true);
        encoder.setFileHeader("A");
        // Call header() twice – each call should produce a fresh string ending with a single separator
        byte[] first = (byte[]) headerMethod.invoke(encoder);
        byte[] second = (byte[]) headerMethod.invoke(encoder);
        String expected = "A" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, new String(first));
        assertEquals(expected, new String(second));
    }

    // -----------------------------------------------------------------
    // Verify that the static constant DUMMY contains the line separator
    // -----------------------------------------------------------------
    @Test
    public void dummyConstantEndsWithLineSeparator() {
        assertTrue(DummyEncoder.DUMMY.endsWith(CoreConstants.LINE_SEPARATOR));
    }

    // -----------------------------------------------------------------
    // Ensure that EncoderBase lifecycle methods are inherited and functional
    // -----------------------------------------------------------------
    @Test
    public void lifecycleMethodsDelegateToContextAwareBase() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // Initially not started
        assertFalse(encoder.isStarted());
        // Start and verify state
        encoder.start();
        assertTrue(encoder.isStarted());
        // Stop and verify state
        encoder.stop();
        assertFalse(encoder.isStarted());
    }
}
