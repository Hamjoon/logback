package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class HTMLLayoutBase_getTitle_Test {

    private HTMLLayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        // Only the abstract methods need to be implemented; the tests focus on
        // title handling, so the layout logic can be a no‑op.
        layout = new HTMLLayoutBase<Object>() {

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The default map is not relevant for the getTitle tests.
                return new java.util.HashMap<>();
            }

            @Override
            public String doLayout(Object event) {
                // No‑op implementation sufficient for compilation; layout content
                // is irrelevant for the title‑related tests.
                return "";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the instance for GC; not strictly required but keeps the pattern clear.
        layout = null;
    }

    /**
     * Provides non‑null title values together with the expected result.
     */
    private static Stream<Arguments> nonNullTitleProvider() {
        return Stream.of(Arguments.of("My Custom Log Title", "My Custom Log Title"), // empty string case
        Arguments.of("", ""), Arguments.of("Logback Log Messages", "Logback Log Messages"));
    }

    @Test
    void defaultTitleShouldBeLogbackLogMessages() {
        // The class defines the default title as "Logback Log Messages".
        assertEquals("Logback Log Messages", layout.getTitle(), "The default title should match the constant defined in HTMLLayoutBase");
    }

    @Test
    void setTitleShouldChangeReturnedValue() {
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle(), "After calling setTitle the getter should return the new value");
    }

    /**
     * Parameterized test covering typical, custom and empty‑string titles.
     */
    @ParameterizedTest(name = "[{index}] setTitle(''{0}'') → getTitle() = ''{1}''")
    @MethodSource("nonNullTitleProvider")
    void setTitleWithVariousValues(String inputTitle, String expectedTitle) {
        layout.setTitle(inputTitle);
        assertEquals(expectedTitle, layout.getTitle(), () -> "setTitle('" + inputTitle + "') should result in getTitle() returning '" + expectedTitle + "'");
    }

    /**
     * Verifies that passing {@code null} to {@code setTitle} results in a
     * {@code null} value being returned by {@code getTitle()}.
     */
    @Test
    void setTitleWithNullResultsInNullTitle() {
        layout.setTitle(null);
        assertNull(layout.getTitle(), "When setTitle(null) is called, getTitle() should return null (no defensive check in the base class).");
    }
}
