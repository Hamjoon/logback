package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getFileHeader_Test {

    private TestLayout layout;

    /**
     * Simple concrete implementation of the abstract {@link LayoutBase}.
     */
    private static class TestLayout extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            // Minimal implementation – not used by the tests for getFileHeader().
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        layout = null;
    }

    private static Stream<Arguments> provideHeaderSequences() {
        return Stream.of(// ["FirstHeader", "SecondHeader", "ThirdHeader"] → "ThirdHeader"
        Arguments.of(new String[] { "FirstHeader", "SecondHeader", "ThirdHeader" }, "ThirdHeader"), // ["Alpha", null, "Beta"] → "Beta"
        Arguments.of(new String[] { "Alpha", null, "Beta" }, "Beta"));
    }

    private static Stream<Arguments> provideInteractionCases() {
        return Stream.of(// Setting fileHeader together with other unrelated fields
        Arguments.of("Setting fileHeader together with fileFooter and presentationHeader", "HeaderOnly", "Footer", "PresHeader", null, null, "HeaderOnly"), // start() after header set
        Arguments.of("Calling start() after a header has been set", "BeforeStart", null, null, true, null, "BeforeStart"), // stop() after header set
        Arguments.of("Calling stop() after a header has been set", "BeforeStop", null, null, null, true, "BeforeStop"));
    }

    private static Stream<Arguments> provideSpecialHeaders() {
        return Stream.of(Arguments.of("Header containing newline and carriage‑return characters", "Line1\nLine2\r\nLine3"), Arguments.of("Header with Unicode characters and emojis", "Unicode‑测试-🚀"), Arguments.of("Header containing leading and trailing whitespace", "   leading and trailing spaces   "));
    }

    @Test
    void fileHeaderIsNullByDefault() {
        // Given – a newly created LayoutBase (no header set)
        // When – we query the file header
        String header = layout.getFileHeader();
        // Then – it should be null
        assertNull(header, "File header should be null before being set");
    }

    @Test
    void fileHeaderReturnsSetValue() {
        // Given – a specific header value
        String expectedHeader = "MyFileHeader";
        layout.setFileHeader(expectedHeader);
        // When – we retrieve the header
        String actualHeader = layout.getFileHeader();
        // Then – it should match the value we set
        assertEquals(expectedHeader, actualHeader, "File header returned by getFileHeader() should match the value set via setFileHeader()");
    }

    @Test
    void fileHeaderCanBeResetToNull() {
        // Given – a header has been set and then cleared
        layout.setFileHeader("tempHeader");
        layout.setFileHeader(null);
        // When – we retrieve the header
        String header = layout.getFileHeader();
        // Then – it should be null again
        assertNull(header, "File header should be null after being reset to null");
    }

    @Test
    void fileHeaderEmptyStringIsReturnedAsIs() {
        // Empty string should be stored and returned unchanged (not converted to null).
        layout.setFileHeader("");
        assertEquals("", layout.getFileHeader(), "Empty string header must be returned exactly as set");
    }

    @ParameterizedTest(name = "{index}: set sequence {0} → expected ''{1}''")
    @MethodSource("provideHeaderSequences")
    void fileHeaderMultipleUpdates(String[] sequence, String expected) {
        // Apply each value in the sequence using setFileHeader()
        for (String value : sequence) {
            layout.setFileHeader(value);
        }
        // Verify that the last value wins
        assertEquals(expected, layout.getFileHeader(), "After multiple updates the header should be the last non‑null value set");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideInteractionCases")
    void fileHeaderInteractionWithOtherSetters(String description, String fileHeader, String fileFooter, String presentationHeader, Boolean start, Boolean stop, String expected) {
        // Set the various fields according to the parameters (null values are ignored)
        if (fileHeader != null)
            layout.setFileHeader(fileHeader);
        if (fileFooter != null)
            layout.setFileFooter(fileFooter);
        if (presentationHeader != null)
            layout.setPresentationHeader(presentationHeader);
        if (Boolean.TRUE.equals(start))
            layout.start();
        if (Boolean.TRUE.equals(stop))
            layout.stop();
        assertEquals(expected, layout.getFileHeader(), "Header should remain unchanged after other operations");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSpecialHeaders")
    void fileHeaderSpecialStrings(String description, String headerValue) {
        layout.setFileHeader(headerValue);
        assertEquals(headerValue, layout.getFileHeader(), "Special header should be preserved exactly");
    }

    @Test
    void fileHeaderVeryLargeStringIsReturnedUnchanged() {
        // Build a string with >10,000 characters (e.g., 10,001 'a's)
        int length = 10_001;
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append('a');
        }
        String largeHeader = sb.toString();
        layout.setFileHeader(largeHeader);
        assertEquals(largeHeader, layout.getFileHeader(), "A very long string (10,000+ characters) should be returned exactly as set");
        assertEquals(length, layout.getFileHeader().length(), "Length of the returned header must match the length of the input");
    }
}