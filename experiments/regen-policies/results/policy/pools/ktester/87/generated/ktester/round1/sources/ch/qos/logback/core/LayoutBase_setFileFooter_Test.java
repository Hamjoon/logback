package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class LayoutBase_setFileFooter_Test {

    private TestLayout layout;

    /**
     * Concrete subclass used for testing.
     */
    private static class TestLayout extends LayoutBase<String> {

        // The Layout interface defines at least one method: doLayout(E event).
        // Providing a trivial implementation is sufficient for the test.
        @Override
        public String doLayout(String event) {
            // no real formatting needed for this test
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC; not strictly necessary.
        layout = null;
    }

    /**
     * Provides the diverse set of footer values described in the JSON test cases.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the input footer (may be {@code null})</li>
     *   <li>the expected value returned by {@code getFileFooter()}</li>
     *   <li>a short description used in assertion messages</li>
     * </ul>
     */
    private static Stream<Arguments> footerProvider() {
        return Stream.of(// regular non‑empty string
        Arguments.of("Simple Footer Text", "Simple Footer Text", "Regular non‑empty string should be stored unchanged"), // empty string
        Arguments.of("", "", "Empty string should be stored unchanged"), // null value
        Arguments.of(null, null, "Null should clear the footer (resulting in null)"), // long string (several hundred characters)
        Arguments.of("Lorem ipsum dolor sit amet, consectetur adipiscing elit. " + "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. " + "Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris " + "nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in " + "reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla " + // 271 characters
        "pariatur.", "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " + "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. " + "Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris " + "nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in " + "reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla " + "pariatur.", "Long string must be stored without truncation"), // Unicode + emoji
        Arguments.of("特殊字符 🚀 © 2026", "特殊字符 🚀 © 2026", "Unicode characters and emojis must be preserved"), // whitespace only
        Arguments.of("   ", "   ", "String consisting only of spaces must be stored unchanged"), // embedded newlines and carriage returns
        Arguments.of("Line1\nLine2\r\nLine3", "Line1\nLine2\r\nLine3", "Embedded newline and carriage‑return characters must be preserved"), // leading/trailing spaces
        Arguments.of("  padded footer  ", "  padded footer  ", "Leading and trailing spaces must not be trimmed"));
    }

    @Test
    void setFileFooter_assignsValueCorrectly() {
        // given
        String expectedFooter = "myFooter";
        // when
        layout.setFileFooter(expectedFooter);
        // then
        assertEquals(expectedFooter, layout.getFileFooter(), "The fileFooter should be set to the value passed to setFileFooter");
    }

    @Test
    void setFileFooter_overwritesPreviousValue() {
        // given
        String firstFooter = "first";
        String secondFooter = "second";
        layout.setFileFooter(firstFooter);
        assertEquals(firstFooter, layout.getFileFooter(), "Initial assignment should be reflected");
        // when
        layout.setFileFooter(secondFooter);
        // then
        assertEquals(secondFooter, layout.getFileFooter(), "A subsequent call should overwrite the previous footer");
    }

    @ParameterizedTest(name = "{index}: setFileFooter(\"{0}\")")
    @MethodSource("footerProvider")
    void setFileFooter_handlesVariousInputs(String inputFooter, String expectedFooter, String description) {
        // -----------------------------------------------------------------
        // Pre‑condition: other fields must be null before the call.
        // -----------------------------------------------------------------
        assertNull(layout.getFileHeader(), "Pre‑condition: fileHeader should be null");
        assertNull(layout.getPresentationHeader(), "Pre‑condition: presentationHeader should be null");
        assertNull(layout.getPresentationFooter(), "Pre‑condition: presentationFooter should be null");
        // -----------------------------------------------------------------
        // Exercise the method under test.
        // -----------------------------------------------------------------
        layout.setFileFooter(inputFooter);
        // -----------------------------------------------------------------
        // Verify: fileFooter reflects the supplied value (including null).
        // -----------------------------------------------------------------
        assertEquals(expectedFooter, layout.getFileFooter(), description);
        // -----------------------------------------------------------------
        // Verify: no side‑effects on the other layout fields.
        // -----------------------------------------------------------------
        assertNull(layout.getFileHeader(), "fileHeader must remain unchanged");
        assertNull(layout.getPresentationHeader(), "presentationHeader must remain unchanged");
        assertNull(layout.getPresentationFooter(), "presentationFooter must remain unchanged");
    }

    @Test
    void setFileFooter_doesNotAffectOtherFieldsWhenTheyArePreSet() {
        // given: set the other three fields to known values
        layout.setFileHeader("Header Value");
        layout.setPresentationHeader("Pres Header");
        layout.setPresentationFooter("Pres Footer");
        // sanity checks
        assertEquals("Header Value", layout.getFileHeader(), "pre‑condition");
        assertEquals("Pres Header", layout.getPresentationHeader(), "pre‑condition");
        assertEquals("Pres Footer", layout.getPresentationFooter(), "pre‑condition");
        // when: set the footer
        layout.setFileFooter("Final Footer");
        // then: fileFooter reflects the new value
        assertEquals("Final Footer", layout.getFileFooter(), "fileFooter should contain the value supplied to setFileFooter");
        // and: the other fields remain exactly as they were
        assertEquals("Header Value", layout.getFileHeader(), "fileHeader must stay unchanged after setting fileFooter");
        assertEquals("Pres Header", layout.getPresentationHeader(), "presentationHeader must stay unchanged after setting fileFooter");
        assertEquals("Pres Footer", layout.getPresentationFooter(), "presentationFooter must stay unchanged after setting fileFooter");
    }
}
