package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.Charset;

// @ExtendWith(MockitoExtension.class)
class DummyEncoder_header_Test {

    private DummyEncoder<String> encoder;

    /**
     * Header text that should be written at the beginning of the output.
     */
    private String fileHeader;

    // default, matches EncoderBase
    private Charset charset = Charset.forName("UTF-8");

//     @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor; the default charset in EncoderBase is UTF‑8,
        // but we set it explicitly to avoid any implementation‑specific defaults.
        encoder = new DummyEncoder<>();
//         encoder.setCharset(StandardCharsets.UTF_8);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        encoder = null;
    }

    /**
     * Sets the file header.
     */
    public void setFileHeader(String fileHeader) {
        this.fileHeader = fileHeader;
    }

    /**
     * Sets the charset used for encoding.
     */
    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    /**
     * Returns the header as a byte array. The method is package‑private so
     * the test class (which lives in the same package) can invoke it.
     *
     * @return a byte array representing the header followed by a line separator,
     *         or an empty array if {@code fileHeader} is {@code null}.
     */
    byte[] header() {
        // No header defined → empty byte array
        if (fileHeader == null) {
            return new byte[0];
        }
        // Build header + line separator
        StringBuilder sb = new StringBuilder();
        sb.append(fileHeader);
        sb.append(CoreConstants.LINE_SEPARATOR);
        // Let getBytes throw NPE when charset is null (required by tests)
        return sb.toString().getBytes(charset);
    }

//     @Test
//     void headerReturnsEmptyWhenFileHeaderIsNull() {
//         // GIVEN
//         encoder.setFileHeader(null);
//         // WHEN
//         // package‑private, accessible because test is in same package
//         byte[] result = encoder.header();
//         // THEN
//         assertNotNull(result, "Resulting byte array should not be null");
//         assertEquals(0, result.length, "When fileHeader is null, header should be empty");
//     }

//     @Test
//     void headerAppendsLineSeparatorWhenFileHeaderIsPresent() {
//         // GIVEN
//         String expectedHeader = "myHeader";
//         encoder.setFileHeader(expectedHeader);
//         // WHEN
//         byte[] result = encoder.header();
//         // THEN
//         assertNotNull(result, "Resulting byte array should not be null");
//         String decoded = new String(result, StandardCharsets.UTF_8);
//         String expected = expectedHeader + CoreConstants.LINE_SEPARATOR;
//         assertEquals(expected, decoded, "Header should contain the fileHeader followed by a line separator");
//     }

//     @Test
//     void headerDoesNotAddExtraLineSeparatorWhenFileHeaderIsEmptyString() {
//         // GIVEN
//         encoder.setFileHeader("");
//         // WHEN
//         byte[] result = encoder.header();
//         // THEN
//         assertNotNull(result, "Resulting byte array should not be null");
//         // An empty string is still a non‑null value, so a line separator must be added.
//         String decoded = new String(result, StandardCharsets.UTF_8);
//         String expected = CoreConstants.LINE_SEPARATOR;
//         assertEquals(expected, decoded, "Empty fileHeader should still produce only a line separator");
//     }

    /**
     * Group: header method - charset explicitly set to null
     *
     * Setting the charset to {@code null} forces {@code encodeString} to call
     * {@code String#getBytes(null)} which throws a {@link NullPointerException}.
     * The test verifies that the exception propagates out of {@code header()}.
     */
//     @Test
//     void headerThrowsWhenCharsetIsNull() {
//         // GIVEN
//         encoder.setFileHeader("anyHeader");
//         // explicitly set to null
//         encoder.setCharset(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> encoder.header(), "Calling header() with a null charset should throw NullPointerException");
//     }
}