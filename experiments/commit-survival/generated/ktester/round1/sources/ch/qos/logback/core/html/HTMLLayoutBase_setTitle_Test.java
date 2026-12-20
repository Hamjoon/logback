package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class HTMLLayoutBase_setTitle_Test {

    /**
     * Instance of a concrete subclass used in the tests.
     */
    private HTMLLayoutBase<Object> layout;

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase}.
     * Only the abstract methods are implemented with trivial behaviour
     * because the tests focus solely on the title handling logic.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // The default converter map is not relevant for the setTitle tests.
            return new HashMap<>();
        }

        @Override
        public String doLayout(Object event) {
            // A dummy implementation sufficient for the abstract contract.
            // The tests never invoke this method, so returning an empty string is fine.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestHTMLLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse.
        layout = null;
    }

    /**
     * Provides a stream of arguments for the regular title tests.
     * Each argument consists of the value passed to {@code setTitle}
     * and the expected result from {@code getTitle()}.
     */
    private static Stream<Arguments> regularTitleProvider() {
        return Stream.of(// regular non‑empty title
        Arguments.of("My Log Report", "My Log Report"), // empty string title
        Arguments.of("", ""), // null title
        Arguments.of(null, null), // very long title (stress‑test for string handling)
        Arguments.of("A very long title that exceeds typical lengths and contains many characters to test memory handling and string storage in the layout class", "A very long title that exceeds typical lengths and contains many characters to test memory handling and string storage in the layout class"));
    }

    private static Stream<Arguments> specialTitleProvider() {
        return Stream.of(// title consisting only of spaces
        Arguments.of("   ", "   "), // title beginning with a tab character
        Arguments.of("\tTabbed Title", "\tTabbed Title"), // title with leading and trailing spaces
        Arguments.of("  Title with leading and trailing spaces  ", "  Title with leading and trailing spaces  "), // title containing HTML markup
        Arguments.of("<h1>Report</h1>", "<h1>Report</h1>"), // title containing a line‑separator character
        Arguments.of("Line1\nLine2", "Line1\nLine2"), // title with Unicode emoji
        Arguments.of("Unicode 🚀 Test", "Unicode 🚀 Test"));
    }

    @Test
    void defaultTitleShouldBeLogbackLogMessages() {
        // Given – a freshly created layout (handled by @BeforeEach)
        // When – we retrieve the title without having called setTitle
        String title = layout.getTitle();
        // Then – it should be the default value defined in HTMLLayoutBase
        assertEquals("Logback Log Messages", title, "The default title should match the constant defined in HTMLLayoutBase");
    }

    @Test
    void setTitleShouldReplaceExistingTitle() {
        // Given – a layout with the default title
        assertEquals("Logback Log Messages", layout.getTitle(), "Pre‑condition: default title must be present");
        // When – we set a new title
        String newTitle = "My Custom Log Title";
        layout.setTitle(newTitle);
        // Then – the title should reflect the new value
        assertEquals(newTitle, layout.getTitle(), "setTitle should update the internal title field");
    }

    @Test
    void setTitleWithNullShouldAllowNullTitle() {
        // Given – a layout instance
        assertNotNull(layout.getTitle());
        // When – we set the title to null
        layout.setTitle(null);
        // Then – the getter should return null (the method does not guard against null)
        assertNull(layout.getTitle(), "setTitle should allow null values and the getter should return null");
    }

    @ParameterizedTest(name = "[{index}] setTitle(''{0}'') → expected ''{1}''")
    @MethodSource("regularTitleProvider")
    void setTitleShouldStoreProvidedValue(String inputTitle, String expectedTitle) {
        // When – set the title
        layout.setTitle(inputTitle);
        // Then – the getter must return exactly what was set
        assertEquals(expectedTitle, layout.getTitle(), () -> "After setTitle('" + inputTitle + "'), getTitle() should return '" + expectedTitle + "'");
    }

    @Test
    void setTitleMultipleCallsShouldKeepLastValue() {
        // This case corresponds to the JSON entry where setTitle is called twice.
        layout.setTitle("First Title");
        layout.setTitle("Second Title");
        assertEquals("Second Title", layout.getTitle(), "The second call to setTitle must overwrite the first value");
    }

    @ParameterizedTest(name = "[{index}] setTitle special ''{0}'' → expected ''{1}''")
    @MethodSource("specialTitleProvider")
    void setTitleShouldPreserveSpecialCharacters(String inputTitle, String expectedTitle) {
        // When – set the title containing special or whitespace characters
        layout.setTitle(inputTitle);
        // Then – the exact string must be stored without any trimming or sanitisation
        assertEquals(expectedTitle, layout.getTitle(), () -> "setTitle should preserve the exact content of '" + inputTitle + "'");
    }
}
