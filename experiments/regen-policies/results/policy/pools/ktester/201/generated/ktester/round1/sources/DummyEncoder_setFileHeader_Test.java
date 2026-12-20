package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_setFileHeader_Test {

    private DummyEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in larger test suites
        encoder = null;
    }

    /**
     * Provides a stream of header strings together with the description
     * of the expected behaviour.  For all entries the expectation is that
     * {@code getFileHeader()} returns exactly the same string that was
     * passed to {@code setFileHeader()} (including empty, whitespace,
     * Unicode, control chars, etc.).
     */
    private static Stream<Arguments> headerProvider() {
        return Stream.of(// regular non‑empty string
        Arguments.of("Simple header", "Simple header", "Verify that a regular non‑empty string is stored correctly."), // empty string
        Arguments.of("", "", "Check that an empty string is accepted and stored unchanged."), // whitespace only
        Arguments.of("   ", "   ", "Verify that a string consisting only of whitespace is stored unchanged."), // very long string (10 000 'a')
        Arguments.of(String.join("", Collections.nCopies(10_000, "a")), String.join("", Collections.nCopies(10_000, "a")), "Test handling of a very long header (10 000 characters)."), // Unicode Japanese characters
        Arguments.of("こんにちは世界", "こんにちは世界", "Confirm that Unicode characters are stored and retrieved correctly."), // Mixed line separators (LF and CRLF)
        Arguments.of("Line1\nLine2\r\nLine3", "Line1\nLine2\r\nLine3", "Validate that mixed line‑separator sequences are preserved exactly."), // Control characters (tab and carriage return)
        Arguments.of("Header\t\r", "Header\t\r", "Check that control characters such as tab and carriage return are stored without alteration."), // String containing a line separator constant from CoreConstants
        Arguments.of("Header with line separator" + CoreConstants.LINE_SEPARATOR, "Header with line separator" + CoreConstants.LINE_SEPARATOR, "Validate that strings containing CoreConstants.LINE_SEPARATOR are stored exactly."), // String containing an embedded null character
        Arguments.of("\0nullChar", "\0nullChar", "Verify that an embedded null character is accepted and preserved."));
    }

    /**
     * Returns a readable representation of a string, making invisible
     * characters (like newlines or null chars) visible in assertion
     * messages.
     */
    private static String describeString(String s) {
        if (s == null) {
            return "null";
        }
        // Replace common invisible characters with escape sequences
        return s.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t").replace("\0", "\\0");
    }

    @Test
    void setFileHeader_shouldStoreProvidedHeader() {
        // given
        String expectedHeader = "My custom header";
        // when
        encoder.setFileHeader(expectedHeader);
        // then
        assertEquals(expectedHeader, encoder.getFileHeader(), "The file header returned by getFileHeader() should match the value set via setFileHeader()");
    }

    @Test
    void setFileHeader_nullValue_shouldStoreNull() {
        // given
        String expectedHeader = null;
        // when
        encoder.setFileHeader(expectedHeader);
        // then
        assertNull(encoder.getFileHeader(), "When null is passed to setFileHeader(), getFileHeader() should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("headerProvider")
    void setFileHeader_variousInputs_shouldBeReturnedUnchanged(String input, String expected, String _description) {
        // when
        encoder.setFileHeader(input);
        // then
        assertEquals(expected, encoder.getFileHeader(), () -> "Expected getFileHeader() to return the exact string that was set. Input: " + describeString(input));
    }

    @Test
    void setFileHeader_overwritesPreviousValue() {
        // given: first header
        String firstHeader = "First Header";
        encoder.setFileHeader(firstHeader);
        assertEquals(firstHeader, encoder.getFileHeader(), "Pre‑condition failed: the first header should be stored correctly.");
        // when: second header overwrites the first
        String secondHeader = "Second Header";
        encoder.setFileHeader(secondHeader);
        // then: the new value is returned
        assertEquals(secondHeader, encoder.getFileHeader(), "After a second call to setFileHeader, getFileHeader() should return the most recent value.");
    }
}