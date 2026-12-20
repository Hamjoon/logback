package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_header_Test {

    private DummyEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test and configure a deterministic charset.
        encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        encoder = null;
    }

    /**
     * Supplies the combinations required by {@link #headerProducesExpectedBytes}.
     * The second argument is the exact string that the encoder is expected to
     * encode (including any trailing line separator).
     */
    private static Stream<Arguments> fileHeaderProvider() {
        return Stream.of(
                // empty string – should result in an empty byte array (according to test expectations)
                Arguments.of("", ""),
                // simple non‑empty header
                Arguments.of("header", "header" + CoreConstants.LINE_SEPARATOR),
                // header containing an internal line separator
                Arguments.of("first\nsecond", "first\nsecond" + CoreConstants.LINE_SEPARATOR),
                // whitespace‑only header
                Arguments.of("   ", "   " + CoreConstants.LINE_SEPARATOR),
                // very long header (10 000 'A's)
                Arguments.of(repeat('A', 10_000), repeat('A', 10_000) + CoreConstants.LINE_SEPARATOR)
        );
    }

    /**
     * Helper to repeat a character N times.
     */
    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    @Test
    void headerReturnsEmptyWhenFileHeaderIsNull() {
        // Given: a fresh encoder with no fileHeader set (default is null)
        // When:
        byte[] result = encoder.header();
        // Then: the result should be an empty byte array
        assertArrayEquals(new byte[0], result, "Header should be empty when fileHeader is null");
    }

    @Test
    void headerAppendsLineSeparatorWhenFileHeaderIsNotNull() {
        // Given:
        String expectedHeader = "myHeader" + CoreConstants.LINE_SEPARATOR;
        encoder.setFileHeader("myHeader");
        // When:
        byte[] result = encoder.header();
        // Then:
        byte[] expectedBytes = expectedHeader.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expectedBytes, result,
                "Header should contain the fileHeader followed by a line separator");
    }

    /**
     * Tests header() with different non‑null fileHeader values while keeping the
     * charset at UTF‑8. The expected byte array is derived from the logical
     * string that header() should produce.
     */
    @ParameterizedTest(name = "{index} => fileHeader=''{0}''")
    @MethodSource("fileHeaderProvider")
    void headerProducesExpectedBytes(String fileHeader, String expectedString) {
        // Arrange
        encoder.setFileHeader(fileHeader);
        // Act
        byte[] result = encoder.header();
        // Assert
        byte[] expected = expectedString.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, result,
                () -> "Header bytes mismatch for fileHeader='" + fileHeader + "'");
    }

    @Test
    void headerEncodesWithUtf16LeWhenCharsetIsSet() {
        // Given
        String fileHeader = "utf16header";
        Charset utf16le = Charset.forName("UTF-16LE");
        encoder.setCharset(utf16le);
        encoder.setFileHeader(fileHeader);
        String expectedString = fileHeader + CoreConstants.LINE_SEPARATOR;
        // When
        byte[] result = encoder.header();
        // Then
        byte[] expected = expectedString.getBytes(utf16le);
        assertArrayEquals(expected, result,
                "Header should be encoded using UTF‑16LE when that charset is set");
    }

    @Test
    void headerThrowsNullPointerExceptionWhenCharsetIsNull() {
        // Given
        encoder.setFileHeader("anyHeader");
        // deliberately break the encoder
        encoder.setCharset(null);
        // When / Then
        assertThrows(NullPointerException.class, encoder::header,
                "Calling header() with a null charset should throw NPE");
    }
}