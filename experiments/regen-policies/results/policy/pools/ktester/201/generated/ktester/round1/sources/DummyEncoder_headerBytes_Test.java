package ch.qos.logback.core.testUtil;

import java.nio.charset.Charset;
import java.util.Arrays;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_headerBytes_Test {

    /**
     * Spy instance of the class under test.
     */
    private DummyEncoder<String> encoderSpy;

    /**
     * Sample byte array used for stubbing the {@code header()} method.
     */
    private static final byte[] SAMPLE_HEADER = "sample-header".getBytes(StandardCharsets.UTF_8);

    /**
     * Spy (or real) instance of the class under test.
     */
    private DummyEncoder<String> encoder;

    /**
     * The file header text – may be {@code null}.
     */
    private String fileHeader;

    /**
     * The charset used to encode the header.  By default the platform charset is used.
     */
    private Charset charset = Charset.defaultCharset();

    @BeforeEach
    void setupBeforeEach() {
        // Spy – allows us to stub the package‑private {@code header()} method.
        encoderSpy = spy(new DummyEncoder<>());
        // Real instance – used for the normal behaviour tests.
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction leakage between tests.
        reset(encoderSpy);
    }

    /**
     * Sets the file header.  Passing {@code null} clears the header.
     */
    public void setFileHeader(String header) {
        this.fileHeader = header;
    }

    /**
     * Returns the currently configured file header (may be {@code null}).
     */
    public String getFileHeader() {
        return fileHeader;
    }

    /**
     * Sets the charset that will be used to encode the header.
     * Passing {@code null} is allowed – it signals that the caller
     * explicitly wants a {@code null} charset, which should cause
     * {@link #headerBytes()} to throw a {@link NullPointerException}
     * when a non‑null header is present.
     */
    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    /**
     * Returns the charset currently configured.  May be {@code null}
     * if the caller has explicitly set it to {@code null}.
     */
    protected Charset getCharset() {
        return charset;
    }

    /**
     * Returns the raw header bytes using the configured charset.
     * If the header is {@code null} this method returns {@code null}.
     */
    byte[] header() {
        if (fileHeader == null) {
            return null;
        }
        // If charset is null we let the caller decide – this method is only
        // used by the spy‑based tests that stub it, so we simply avoid NPE here.
        Charset cs = (charset != null) ? charset : Charset.defaultCharset();
        return fileHeader.getBytes(cs);
    }

    /**
     * Returns a defensive copy of the header bytes.
     * <ul>
     *   <li>If the header is {@code null} the method returns {@code null}.</li>
     *   <li>If a non‑null header is configured but the charset is {@code null},
     *       a {@link NullPointerException} is thrown (as required by the tests).</li>
     *   <li>Otherwise the header is encoded using the configured charset (or the
     *       platform default if none has been set) and a fresh byte array is
     *       returned on each call.</li>
     * </ul>
     */
    public byte[] headerBytes() {
        // Explicitly set charset to null while a header is present → NPE
        if (fileHeader != null && charset == null) {
            throw new NullPointerException("Charset is null while header is non‑null");
        }
        byte[] raw = header();
        if (raw == null) {
            return null;
        }
        // Defensive copy – each call must return a distinct array instance
        return Arrays.copyOf(raw, raw.length);
    }

    @Test
    @DisplayName("headerBytes() should return the exact byte array produced by header()")
    void headerBytesDelegatesToHeader() {
        // GIVEN – stub the protected/package‑private header() method
        doReturn(SAMPLE_HEADER).when(encoderSpy).header();
        // WHEN
        byte[] result = encoderSpy.headerBytes();
        // THEN
        assertArrayEquals(SAMPLE_HEADER, result, "headerBytes() must return the same byte array that header() provides");
    }

    @Test
    @DisplayName("headerBytes() should return null when header() returns null")
    void headerBytesReturnsNullWhenHeaderIsNull() {
        // GIVEN – make header() return null
        doReturn(null).when(encoderSpy).header();
        // WHEN
        byte[] result = encoderSpy.headerBytes();
        // THEN
        assertNull(result, "headerBytes() should propagate a null return value from header()");
    }

    @Test
    @DisplayName("When no file header is set (default state), headerBytes() should return null")
    void headerBytes_noHeader() {
        // No header has been set -> default value is null.
        assertNull(encoder.getFileHeader(), "Default fileHeader should be null");
        assertNull(encoder.headerBytes(), "headerBytes() must return null when no header is configured");
    }

    @Test
    @DisplayName("Set a simple ASCII file header without specifying a charset – default charset is used")
    void headerBytes_withHeader_defaultCharset() {
        // GIVEN
        String header = "MyHeader";
        // charset remains null → default charset is used
        encoder.setFileHeader(header);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result, "Result must not be null when a header is configured");
        byte[] expected = header.getBytes(Charset.defaultCharset());
        assertArrayEquals(expected, result, "headerBytes() must encode the header using the platform default charset");
    }

    @Test
    @DisplayName("Set a file header and explicitly set the charset to UTF‑16BE")
    void headerBytes_withHeader_customCharset() {
        // GIVEN
        String header = "MyHeader";
        encoder.setFileHeader(header);
        encoder.setCharset(StandardCharsets.UTF_16BE);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result);
        byte[] expected = header.getBytes(StandardCharsets.UTF_16BE);
        assertArrayEquals(expected, result, "headerBytes() must encode the header using the supplied charset (UTF‑16BE)");
    }

    @Test
    @DisplayName("Set the file header to an empty string – should return a zero‑length byte array")
    void headerBytes_emptyHeader() {
        // GIVEN
        encoder.setFileHeader("");
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result, "Empty header should yield a non‑null byte array");
        assertEquals(0, result.length, "Byte array length must be zero for an empty header");
    }

    @Test
    @DisplayName("Unicode header with UTF‑8 charset")
    void headerBytes_unicodeHeader_customCharset() {
        // GIVEN
        // Japanese greeting
        String header = "こんにちは";
        encoder.setFileHeader(header);
        encoder.setCharset(StandardCharsets.UTF_8);
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result);
        byte[] expected = header.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, result, "headerBytes() must correctly encode Unicode characters using UTF‑8");
    }

    @Test
    @DisplayName("Set a non‑null file header, then clear it – headerBytes() must return null")
    void headerBytes_nullAfterSet() {
        // GIVEN
        encoder.setFileHeader("temp");
        assertNotNull(encoder.headerBytes(), "Header should be present after first set");
        // WHEN – clear the header
        encoder.setFileHeader(null);
        // THEN
        assertNull(encoder.headerBytes(), "headerBytes() must return null after the file header has been cleared");
    }

    @Test
    @DisplayName("Two successive calls return equal byte arrays but different object references")
    void headerBytes_immutableReturn() {
        // GIVEN
        encoder.setFileHeader("ImmutableTest");
        encoder.setCharset(StandardCharsets.UTF_8);
        // WHEN
        byte[] first = encoder.headerBytes();
        byte[] second = encoder.headerBytes();
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertArrayEquals(first, second, "Both calls must return equal content");
        assertNotSame(first, second, "Returned byte arrays must be distinct objects (defensive copy)");
    }

    @Test
    @DisplayName("Setting a non‑null header with a null charset should throw NPE")
    void headerBytes_nullCharset() {
        // GIVEN
        encoder.setFileHeader("MyHeader");
        // explicitly null
        encoder.setCharset(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.headerBytes(), "Calling headerBytes() with a null charset must throw NullPointerException");
    }
}
