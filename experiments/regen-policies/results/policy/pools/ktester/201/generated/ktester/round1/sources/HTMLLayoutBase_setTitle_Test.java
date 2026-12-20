package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_setTitle_Test {

    private TestHTMLLayoutBase layout;

    /**
     * Concrete subclass used only for testing the base class behaviour.
     * The {@code doLayout} method is not needed for the title‑related tests,
     * therefore a minimal stub implementation is provided.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // No default converters needed for the title tests.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // Stub implementation – the layout is never asked to format an event in these tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        layout = new TestHTMLLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        layout = null;
    }

    /**
     * Provides basic title values together with the expected result after
     * {@code setTitle} is invoked.
     */
    private static Stream<Arguments> basicTitleProvider() {
        return Stream.of(Arguments.of("My Application Log", "My Application Log", "Verify that a normal non‑empty string updates the title field and can be retrieved via getTitle()."), Arguments.of("", "", "Check that an empty string is accepted and stored as the title."), Arguments.of(null, null, "Ensure that passing null does not cause an exception and the internal title becomes null."));
    }

    @Test
    @DisplayName("Default title should be the constant defined by HTMLLayoutBase")
    void defaultTitle_isCorrect() {
        // The default title is defined in the source as "Logback Log Messages".
        assertEquals("Logback Log Messages", layout.getTitle(), "The default title should match the constant value.");
    }

    @Test
    @DisplayName("setTitle should replace the existing title")
    void setTitle_updatesTitle() {
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle(), "After calling setTitle the title should be updated to the supplied value.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicTitleProvider")
    @DisplayName("SetTitleBasic – various simple inputs")
    void setTitle_basicScenarios(String input, String expected, String description) {
        // Act
        layout.setTitle(input);
        // Assert
        assertEquals(expected, layout.getTitle(), "After setTitle the title should be exactly as expected.");
    }

    @Test
    @DisplayName("SetTitleWhitespace – title consisting only of spaces and tabs")
    void setTitle_whitespaceOnly() {
        String wsTitle = "   \t   ";
        layout.setTitle(wsTitle);
        assertEquals(wsTitle, layout.getTitle(), "Whitespace‑only titles must be stored verbatim.");
    }

    @Test
    @DisplayName("SetTitleLongString – extremely long title")
    void setTitle_veryLongString() {
        // Build a string > 2000 characters (the exact length is not critical).
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2500; i++) {
            sb.append('a');
        }
        String longTitle = sb.toString();
        layout.setTitle(longTitle);
        assertEquals(longTitle, layout.getTitle(), "The title should preserve a very long string without truncation.");
    }

    @Test
    @DisplayName("SetTitleSpecialCharacters – HTML tags and special symbols")
    void setTitle_specialCharacters() {
        String special = "<title>Log & \"Report\"</title>";
        layout.setTitle(special);
        assertEquals(special, layout.getTitle(), "Special characters must be stored exactly as supplied (no escaping).");
    }

    @Test
    @DisplayName("SetTitleUnicodeAndLineSeparators – Unicode + CRLF")
    void setTitle_unicodeAndLineSeparators() {
        String unicode = "日志记录 – 測試\r\n新行";
        layout.setTitle(unicode);
        assertEquals(unicode, layout.getTitle(), "Unicode characters and CRLF sequences must be preserved.");
    }

    @Test
    @DisplayName("SetTitleMultipleInvocations – successive calls overwrite")
    void setTitle_multipleInvocations() {
        layout.setTitle("First Title");
        // Verify intermediate state (optional but helpful for debugging)
        assertEquals("First Title", layout.getTitle(), "After first setTitle call the title should match the first value.");
        layout.setTitle("Second Title");
        assertEquals("Second Title", layout.getTitle(), "The second setTitle call must overwrite the previous title.");
    }
}
