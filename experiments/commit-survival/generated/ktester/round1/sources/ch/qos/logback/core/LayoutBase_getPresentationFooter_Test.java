package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getPresentationFooter_Test {

    private LayoutBase<String> layout;

    /**
     * A minimal concrete implementation of the abstract LayoutBase class.
     */
    private static class TestLayout extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            // Simple pass‑through implementation – not relevant for the test.
            return event;
        }
        // The remaining abstract methods from Layout<E> (if any) are already
        // provided by LayoutBase, so no further overrides are required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; helps the garbage collector in long test suites.
        layout = null;
    }

    private static Stream<Arguments> provideNormalFooterValues() {
        return Stream.of(// regular non‑empty string
        Arguments.of("Simple footer text", "Simple footer text"), // empty string
        Arguments.of("", ""), // whitespace‑only string
        Arguments.of("   ", "   "), // long string (exceeds typical line length)
        Arguments.of("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.", "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua."));
    }

    private static Stream<Arguments> provideSpecialCharacterFooters() {
        return Stream.of(// newline characters
        Arguments.of("\nLine1\nLine2", "\nLine1\nLine2"), // tab characters
        Arguments.of("\tTabbed\t", "\tTabbed\t"), // Unicode emoji and non‑ASCII characters
        Arguments.of("😀 Unicode test 🚀", "😀 Unicode test 🚀"));
    }

    @Test
    void presentationFooterIsNullByDefault() {
        // GIVEN – a freshly created LayoutBase instance (handled in @BeforeEach)
        // WHEN
        String footer = layout.getPresentationFooter();
        // THEN
        assertNull(footer, "Presentation footer should be null before it is set");
    }

    @Test
    void setPresentationFooter_returnsSameValue() {
        // GIVEN
        String expectedFooter = "My Footer";
        // WHEN
        layout.setPresentationFooter(expectedFooter);
        String actualFooter = layout.getPresentationFooter();
        // THEN
        assertEquals(expectedFooter, actualFooter, "getPresentationFooter should return the value set via setPresentationFooter");
    }

    @Test
    void setPresentationFooter_toNullResetsValue() {
        // GIVEN
        layout.setPresentationFooter("Initial Footer");
        // WHEN
        layout.setPresentationFooter(null);
        String actualFooter = layout.getPresentationFooter();
        // THEN
        assertNull(actualFooter, "Setting presentation footer to null should reset the stored value to null");
    }

    /**
     * Covers normal, empty, whitespace‑only and long‑string scenarios.
     */
    @ParameterizedTest(name = "[{index}] setPresentationFooter(''{0}'') → expect ''{1}''")
    @MethodSource("provideNormalFooterValues")
    void getPresentationFooter_variousInputs(String inputFooter, String expectedFooter) {
        // WHEN
        layout.setPresentationFooter(inputFooter);
        String actualFooter = layout.getPresentationFooter();
        // THEN
        assertEquals(expectedFooter, actualFooter, () -> "Expected footer to be exactly as set. Input: [" + inputFooter + "]");
    }

    /**
     * Covers special‑character footers: newlines, tabs, Unicode emojis, etc.
     */
    @ParameterizedTest(name = "[{index}] setPresentationFooter(''{0}'') → expect ''{1}''")
    @MethodSource("provideSpecialCharacterFooters")
    void getPresentationFooter_specialCharacters(String inputFooter, String expectedFooter) {
        // WHEN
        layout.setPresentationFooter(inputFooter);
        String actualFooter = layout.getPresentationFooter();
        // THEN
        assertEquals(expectedFooter, actualFooter, () -> "Footer with special characters should be preserved. Input: [" + inputFooter + "]");
    }

    /**
     * Explicit null handling – the setter accepts null and the getter returns null.
     */
    @Test
    void getPresentationFooter_nullExplicit() {
        // GIVEN
        layout.setPresentationFooter(null);
        // WHEN
        String actual = layout.getPresentationFooter();
        // THEN
        assertNull(actual, "Explicitly setting the presentation footer to null should result in a null return value");
    }

    /**
     * Verifies that multiple invocations of the setter overwrite the previous value.
     */
    @Test
    void getPresentationFooter_multipleSets() {
        // GIVEN
        layout.setPresentationFooter("initial footer");
        layout.setPresentationFooter("updated footer");
        // WHEN
        String actual = layout.getPresentationFooter();
        // THEN
        assertEquals("updated footer", actual, "The last call to setPresentationFooter should overwrite any previous value");
    }
}