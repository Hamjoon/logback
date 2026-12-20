package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class LayoutBase_getPresentationHeader_Test {

    /**
     * Concrete instance of {@link LayoutBase} used in the tests.
     */
    private LayoutBase<String> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of LayoutBase.
        layout = new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                // Not relevant for the current tests.
                return null;
            }

            @Override
            public String getContentType() {
                // Return a dummy content type.
                return "text/plain";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference for GC; not strictly necessary but keeps the pattern clear.
        layout = null;
    }

    private static Stream<Arguments> headerValuesProvider() {
        return Stream.of(arguments("My Header", "My Header"), // empty string
        arguments("", ""), // whitespace‑only
        arguments("   ", "   "), arguments("Header\nWith\nNewlines", "Header\nWith\nNewlines"), arguments("Header\tWith\tTabs", "Header\tWith\tTabs"), arguments("Header\\With\\Backslashes", "Header\\With\\Backslashes"), arguments("Header\"Quoted\"", "Header\"Quoted\""), // Chinese characters
        arguments("标题含有中文字符", "标题含有中文字符"), // emojis
        arguments("😀🚀✨", "😀🚀✨"));
    }

    @Test
    void getPresentationHeader_returnsNullWhenNotSet() {
        // Given: a fresh LayoutBase instance with no header configured.
        // When:
        String header = layout.getPresentationHeader();
        // Then:
        assertNull(header, "Presentation header should be null when not set");
    }

    @Test
    void getPresentationHeader_returnsValueSetViaSetter() {
        // Given:
        String expectedHeader = "My Presentation Header";
        layout.setPresentationHeader(expectedHeader);
        // When:
        String actualHeader = layout.getPresentationHeader();
        // Then:
        assertEquals(expectedHeader, actualHeader, "Presentation header should return the value set by setPresentationHeader");
    }

    @Test
    void getPresentationHeader_canBeResetToNull() {
        // Given:
        layout.setPresentationHeader("Initial Header");
        // When we reset it to null:
        layout.setPresentationHeader(null);
        // Then:
        assertNull(layout.getPresentationHeader(), "Presentation header should be null after being reset to null");
    }

    @ParameterizedTest(name = "[{index}] header=\"{0}\"")
    @MethodSource("headerValuesProvider")
    void getPresentationHeader_variousValues(String setValue, String expected) {
        // Given:
        layout.setPresentationHeader(setValue);
        // When:
        String actual = layout.getPresentationHeader();
        // Then:
        assertEquals(expected, actual, "Getter should return exactly the value that was set (including empty/whitespace).");
    }

    @Test
    void getPresentationHeader_multipleModifications_latestValueReturned() {
        // Set first value
        layout.setPresentationHeader("First Header");
        // Change to second value
        layout.setPresentationHeader("Second Header");
        assertEquals("Second Header", layout.getPresentationHeader(), "Getter should return the most recent header after multiple modifications.");
    }

    @Test
    void getPresentationHeader_setToTempThenNull_returnsNull() {
        layout.setPresentationHeader("Temp");
        layout.setPresentationHeader(null);
        assertNull(layout.getPresentationHeader(), "Getter should return null after header is reset to null.");
    }

    @Test
    void getPresentationHeader_setNonEmptyThenEmpty_returnsEmpty() {
        layout.setPresentationHeader("Non‑empty");
        layout.setPresentationHeader("");
        assertEquals("", layout.getPresentationHeader(), "Getter should return empty string after header is set to empty.");
    }

    @Test
    void getPresentationHeader_beforeStart_isPreservedAfterStart() {
        layout.setPresentationHeader("Header Before Start");
        // lifecycle method – should not alter the header
        layout.start();
        assertEquals("Header Before Start", layout.getPresentationHeader(), "Header set before start() must remain unchanged after start().");
    }

    @Test
    void getPresentationHeader_afterStop_isUnchanged() {
        layout.setPresentationHeader("Header After Stop");
        // lifecycle method – should not alter the header
        layout.stop();
        assertEquals("Header After Stop", layout.getPresentationHeader(), "Header should remain unchanged after stop().");
    }

    @Test
    void getPresentationHeader_veryLongString_isReturnedFully() {
        // Build a string >10,000 characters (e.g., 12,000 'a's)
        StringBuilder sb = new StringBuilder(12000);
        for (int i = 0; i < 12000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        layout.setPresentationHeader(longString);
        assertEquals(longString, layout.getPresentationHeader(), "Getter should return the full long string without truncation.");
    }

    @Test
    void getPresentationHeader_nullResetAfterNonNull_returnsNull() {
        layout.setPresentationHeader("Some Value");
        layout.setPresentationHeader(null);
        assertNull(layout.getPresentationHeader(), "Setting header to null after a non‑null value must result in null.");
    }
}
