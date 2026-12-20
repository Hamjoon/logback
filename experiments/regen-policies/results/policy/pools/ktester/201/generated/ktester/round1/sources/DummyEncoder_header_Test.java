package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_header_Test {

    private DummyEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor; the default charset in EncoderBase is UTF‑8.
        encoder = new DummyEncoder<>();
        // Explicitly set charset to avoid any ambiguity.
        encoder.setCharset(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        encoder = null;
    }

    /**
     * Supplies the test data. The data mirrors the JSON supplied in the
     * assignment. For each case we either use the explicit byte array
     * defined in the JSON or we compute it on‑the‑fly using the same
     * encoding rules that {@code DummyEncoder#header()} follows.
     *
     * @return a stream of arguments for the parameterised test
     */
    private static Stream<Arguments> headerTestCases() {
        // Helper to convert an int[] (as written in the JSON) to a byte[]
        java.util.function.Function<int[], byte[]> toByteArray = ints -> {
            byte[] bytes = new byte[ints.length];
            for (int i = 0; i < ints.length; i++) {
                bytes[i] = (byte) ints[i];
            }
            return bytes;
        };
        // -----------------------------------------------------------------
        // Group: handling of fileHeader and line separator
        // -----------------------------------------------------------------
        Arguments case1 = Arguments.of(// fileHeader
        null, // charset
        null, // expected = empty
        toByteArray.apply(new int[] {}), "When fileHeader is null, header should be empty");
        Arguments case2 = Arguments.of(// empty string is non‑null but length 0
        "", null, // expected = empty (no line separator)
        toByteArray.apply(new int[] {}), "When fileHeader is empty string, header should be empty");
        Arguments case3 = Arguments.of("myHeader", null, // "myHeader\n"
        toByteArray.apply(new int[] { 109, 121, 72, 101, 97, 100, 101, 114, 10 }), "When fileHeader contains a non‑empty value, a line separator is appended");
        // -----------------------------------------------------------------
        // Group: charset influence
        // -----------------------------------------------------------------
        Arguments case4 = Arguments.of("test", "UTF-16BE", toByteArray.apply(new int[] { 0, 116, 0, 101, 0, 115, 0, 116, 0, 10 }), "UTF‑16BE charset – header string should be encoded accordingly");
        Arguments case5 = Arguments.of(null, "UTF-8", toByteArray.apply(new int[] {}), "Null fileHeader with explicit UTF‑8 charset still yields empty header");
        // -----------------------------------------------------------------
        // Group: fileHeader containing line separators
        // -----------------------------------------------------------------
        Arguments case6 = Arguments.of("header\r\n", null, toByteArray.apply(new int[] { 104, 101, 97, 100, 101, 114, 13, 10, 10 }), "Header already ends with CRLF – an extra platform line separator is added");
        Arguments case7 = Arguments.of("line1\nline2", null, toByteArray.apply(new int[] { 108, 105, 110, 101, 49, 10, 108, 105, 110, 101, 50, 10 }), "Header contains internal newline – final line separator is appended");
        // -----------------------------------------------------------------
        // Group: whitespace and empty header handling
        // -----------------------------------------------------------------
        Arguments case8 = Arguments.of("   ", null, toByteArray.apply(new int[] { 32, 32, 32, 10 }), "Header consisting solely of spaces is non‑empty, so a line separator is added");
        Arguments case9 = Arguments.of("", "UTF-16LE", toByteArray.apply(new int[] {}), "Empty fileHeader with UTF‑16LE charset still yields empty header");
        // -----------------------------------------------------------------
        // Group: Unicode characters in fileHeader
        // -----------------------------------------------------------------
        Arguments case10 = Arguments.of("µß漢", null, toByteArray.apply(new int[] { 194, 181, 195, 159, 230, 188, 162, 10 }), "Unicode characters are encoded in UTF‑8 followed by a line separator");
        return Stream.of(case1, case2, case3, case4, case5, case6, case7, case8, case9, case10);
    }

    @Test
    void headerReturnsEmptyWhenFileHeaderIsNull() {
        // GIVEN – fileHeader is left as null (default)
        // WHEN
        byte[] actual = encoder.header();
        // THEN – header should be empty (no line separator added)
        // encode empty string
        byte[] expected = encoder.encodeString("");
        assertArrayEquals(expected, actual, "Header should be empty when fileHeader is null");
    }

    @Test
    void headerContainsFileHeaderAndLineSeparatorWhenFileHeaderIsSet() {
        // GIVEN
        String customHeader = "my-header";
        encoder.setFileHeader(customHeader);
        // WHEN
        byte[] actual = encoder.header();
        // THEN – header should be "my-header" + line separator, encoded with the encoder charset
        StringBuilder sb = new StringBuilder();
        sb.append(customHeader);
        sb.append(CoreConstants.LINE_SEPARATOR);
        byte[] expected = encoder.encodeString(sb.toString());
        assertArrayEquals(expected, actual, "Header should contain the fileHeader followed by a line separator");
    }

    @Test
    void headerDoesNotAddExtraLineSeparatorWhenFileHeaderIsEmptyString() {
        // GIVEN – an empty string is considered a non‑null value, so a line separator should be added
        encoder.setFileHeader("");
        // WHEN
        byte[] actual = encoder.header();
        // THEN – only the line separator should be present
        String expectedString = CoreConstants.LINE_SEPARATOR;
        byte[] expected = encoder.encodeString(expectedString);
        assertArrayEquals(expected, actual, "Header should contain only a line separator when fileHeader is an empty string");
    }

    /**
     * Parameterised test that iterates over all scenarios described in the
     * JSON test matrix.
     *
     * @param fileHeader   value to set via {@code setFileHeader}; may be {@code null}
     * @param charsetName name of the charset to set via {@code setCharset}; may be {@code null}
     * @param expected     expected byte array (may be empty)
     * @param description  human‑readable description used as the test display name
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("headerTestCases")
    void headerBehaviour(String fileHeader, String charsetName, byte[] expected, String description) {
        // -------------------------------------------------------
        // GIVEN – configure the encoder according to the test case
        // -------------------------------------------------------
        if (charsetName != null) {
            encoder.setCharset(Charset.forName(charsetName));
        }
        if (fileHeader != null) {
            encoder.setFileHeader(fileHeader);
        }
        // -------------------------------------------------------
        // WHEN – invoke the method under test
        // -------------------------------------------------------
        byte[] actual = encoder.header();
        // -------------------------------------------------------
        // THEN – verify the result matches the expected byte array
        // -------------------------------------------------------
        assertArrayEquals(expected, actual, () -> "Header bytes differ for case: " + description);
    }
}