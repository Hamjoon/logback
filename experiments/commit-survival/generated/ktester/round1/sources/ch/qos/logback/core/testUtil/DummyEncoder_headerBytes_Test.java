package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_headerBytes_Test {

    private TestDummyEncoder encoder;

    private static final byte[] EXPECTED_HEADER = "my-header".getBytes(StandardCharsets.UTF_8);

    /**
     * Simple concrete encoder that returns a predictable header.
     */
    private static class TestDummyEncoder extends DummyEncoder<Object> {

        private final byte[] headerBytes;

        TestDummyEncoder(byte[] headerBytes) {
            this.headerBytes = headerBytes;
        }

        @Override
        byte[] header() {
            return headerBytes;
        }
    }

    /**
     * Concrete encoder that implements {@code header()} based on the current state.
     */
    private static class TestEncoder extends DummyEncoder<Object> {

        @Override
        byte[] header() {
            // Sentinel that forces a null return.
            if ("triggerNullHeader".equals(getFileHeader())) {
                return null;
            }
            // Sentinel that forces an exception.
            if ("triggerException".equals(getFileHeader())) {
                throw new IllegalArgumentException("triggered");
            }
            // Normal behaviour: use fileHeader if set, otherwise the default dummy.
            String headerStr = getFileHeader() != null ? getFileHeader() : DUMMY;
            // May be null – let getBytes handle it (NPE expected)
            Charset cs = getCharset();
            return headerStr.getBytes(cs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // For the majority of tests we need the behaviour of TestEncoder.
//         encoder = new TestEncoder();
        // Ensure a default charset is present; individual tests may override it.
        encoder.setCharset(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        encoder = null;
    }

    @Test
    void headerBytes_returnsSameBytesAsHeaderMethod() {
        // Use a deterministic encoder for this specific test.
        encoder = new TestDummyEncoder(EXPECTED_HEADER);
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setFileHeader("ignored-header");
        encoder.setFileFooter("ignored-footer");
        // WHEN
        byte[] actual = encoder.headerBytes();
        // THEN
        assertArrayEquals(EXPECTED_HEADER, actual, "headerBytes() should return exactly the byte array produced by header()");
    }

    @Test
    void headerBytes_isIndependentFromFileHeaderOrFooter() {
        // Use a deterministic encoder for this specific test.
        encoder = new TestDummyEncoder(EXPECTED_HEADER);
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setFileHeader("ignored-header");
        encoder.setFileFooter("ignored-footer");
        // Change fileHeader/footer after construction
        encoder.setFileHeader("new-header");
        encoder.setFileFooter("new-footer");
        // WHEN
        byte[] actual = encoder.headerBytes();
        // THEN
        assertArrayEquals(EXPECTED_HEADER, actual, "Changing fileHeader/fileFooter must not affect the result of headerBytes()");
    }

    /* --------------------------------------------------------------
     *  1. Default header (no custom fileHeader or charset)
     * -------------------------------------------------------------- */
    @Test
    void defaultHeader_NoCustomFileHeader_NoCharset() {
        // No fileHeader, no charset set → use DummyEncoder.DUMMY with platform default charset.
        encoder.start();
        byte[] actual = encoder.headerBytes();
        byte[] expected = DummyEncoder.DUMMY.getBytes(Charset.defaultCharset());
        assertArrayEquals(expected, actual, "headerBytes() should return the default dummy header encoded with the default charset");
    }

    /* --------------------------------------------------------------
     *  2. Custom fileHeader with default charset
     * -------------------------------------------------------------- */
    @Test
    void customFileHeader_DefaultCharset() {
        encoder.setFileHeader("CUSTOM_HEADER");
        encoder.start();
        byte[] actual = encoder.headerBytes();
        byte[] expected = "CUSTOM_HEADER".getBytes(Charset.defaultCharset());
        assertArrayEquals(expected, actual, "Custom fileHeader should be encoded with the platform default charset");
    }

    /* --------------------------------------------------------------
     *  3. Custom fileHeader with explicit UTF‑8 charset
     * -------------------------------------------------------------- */
    @Test
    void customFileHeader_ExplicitUtf8Charset() {
        encoder.setFileHeader("UTF8_HEADER");
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.start();
        byte[] actual = encoder.headerBytes();
        byte[] expected = "UTF8_HEADER".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, actual, "Custom fileHeader must be encoded using the explicitly set UTF‑8 charset");
    }

    /* --------------------------------------------------------------
     *  4. Custom fileHeader with non‑ASCII charset (ISO‑8859‑1)
     * -------------------------------------------------------------- */
    @Test
    void customFileHeader_NonAsciiIso88591Charset() {
        Charset iso = Charset.forName("ISO-8859-1");
        encoder.setFileHeader("ñáéíóú");
        encoder.setCharset(iso);
        encoder.start();
        byte[] actual = encoder.headerBytes();
        byte[] expected = "ñáéíóú".getBytes(iso);
        assertArrayEquals(expected, actual, "Header containing non‑ASCII characters must respect the supplied ISO‑8859‑1 charset");
    }

    /* --------------------------------------------------------------
     *  5. Null fileHeader with explicit charset
     * -------------------------------------------------------------- */
    @Test
    void nullFileHeader_WithExplicitCharset() {
        encoder.setFileHeader(null);
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.start();
        byte[] actual = encoder.headerBytes();
        byte[] expected = DummyEncoder.DUMMY.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, actual, "When fileHeader is null, the default dummy header should be encoded with the supplied charset");
    }

    /* --------------------------------------------------------------
     *  6. Header method returns null (defensive test)
     * -------------------------------------------------------------- */
    @Test
    void headerMethodReturnsNull_PropagatesNull() {
        // sentinel for null return
        encoder.setFileHeader("triggerNullHeader");
        encoder.start();
        byte[] actual = encoder.headerBytes();
        assertNull(actual, "headerBytes() should propagate a null result from header()");
    }

    /* --------------------------------------------------------------
     *  7. Empty fileHeader with default charset
     * -------------------------------------------------------------- */
    @Test
    void emptyFileHeader_DefaultCharset() {
        // empty string
        encoder.setFileHeader("");
        encoder.start();
        byte[] actual = encoder.headerBytes();
        byte[] expected = "".getBytes(Charset.defaultCharset());
        assertArrayEquals(expected, actual, "An empty fileHeader should result in an empty byte array");
    }

    /* --------------------------------------------------------------
     *  8. headerBytes() without starting encoder
     * -------------------------------------------------------------- */
    @Test
    void headerBytes_WithoutStart_ThrowsIllegalStateException() {
        // Do NOT call encoder.start()
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> encoder.headerBytes(), "Calling headerBytes() before start() must raise IllegalStateException");
        // Optional: verify the exception message contains a hint about the encoder not being started.
        assertTrue(ex.getMessage().toLowerCase().contains("started"), "Exception message should indicate that the encoder has not been started");
    }

    /* --------------------------------------------------------------
     *  9. Explicit null charset leads to NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void explicitNullCharset_ResultsInNullPointerException() {
        encoder.setFileHeader("ANY_HEADER");
        // explicitly set to null
        encoder.setCharset(null);
        encoder.start();
        // The overridden header() will call getBytes(null) which throws NPE.
        assertThrows(NullPointerException.class, () -> encoder.headerBytes(), "A null charset must cause a NullPointerException when converting the header to bytes");
    }

    /* --------------------------------------------------------------
     * 10. Header method propagates internal exception
     * -------------------------------------------------------------- */
    @Test
    void headerMethodThrowsException_Propagates() {
        // sentinel that makes header() throw
        encoder.setFileHeader("triggerException");
        encoder.start();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> encoder.headerBytes(), "headerBytes() must propagate exceptions thrown by header()");
        assertEquals("triggered", ex.getMessage(), "The propagated exception should retain the original message");
    }
}