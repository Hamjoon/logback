package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class LayoutBase_getPresentationFooter_Test {

    /**
     * Concrete instance used in the tests.
     */
    private LayoutBase<Object> layout;

    /**
     * Simple concrete implementation of {@link LayoutBase}.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not relevant for the getter test – return a dummy value.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the garbage collector in long test suites.
        layout = null;
    }

    @Test
    void getPresentationFooter_returnsNullWhenNotSet() {
        // GIVEN – a freshly created LayoutBase instance (no footer set).
        // WHEN
        String footer = layout.getPresentationFooter();
        // THEN
        assertNull(footer, "Presentation footer should be null when not explicitly set");
    }

    @Test
    void getPresentationFooter_returnsValueThatWasSet() {
        // GIVEN
        String expectedFooter = "My Footer";
        layout.setPresentationFooter(expectedFooter);
        // WHEN
        String actualFooter = layout.getPresentationFooter();
        // THEN
        assertEquals(expectedFooter, actualFooter, "Presentation footer should return the value that was set via setPresentationFooter");
    }

    /**
     * Verify that the getter correctly reflects a {@code null} value set via the
     * corresponding setter. This is a corner‑case that the simple “not set”
     * test does not cover because the field may have been explicitly cleared.
     */
    @Test
    void getPresentationFooter_returnsNullWhenExplicitlySetToNull() {
        // GIVEN
        layout.setPresentationFooter("temporary");
        // explicit clear
        layout.setPresentationFooter(null);
        // WHEN
        String footer = layout.getPresentationFooter();
        // THEN
        assertNull(footer, "Presentation footer should be null after being explicitly set to null");
    }

    /**
     * Parameterized test that checks the getter for a variety of non‑null strings,
     * including empty, whitespace and special characters.
     */
    @ParameterizedTest
    @ValueSource(strings = { // empty string
    "", // single space
    " ", // whitespace characters
    "\t\n", // Unicode character
    "Footer©2026", // multi‑line string
    "Line1\nLine2\r\nLine3", // non‑ASCII characters
    "特殊字符", // symbols and numbers
    "1234567890!@#$%^&*()" })
    void getPresentationFooter_returnsExactValueForVariousInputs(String expectedFooter) {
        // GIVEN
        layout.setPresentationFooter(expectedFooter);
        // WHEN
        String actualFooter = layout.getPresentationFooter();
        // THEN
        assertEquals(expectedFooter, actualFooter, () -> "Presentation footer should return the exact value that was set: [" + expectedFooter + "]");
    }

    /**
     * Parameterized test that also includes {@code null} as an input source.
     * Demonstrates that the getter behaves identically for {@code null} whether
     * it is set directly or never set at all.
     */
    @ParameterizedTest
    // provides null and "" (empty) values
    @NullAndEmptySource
    void getPresentationFooter_handlesNullAndEmptyStrings(String input) {
        // GIVEN
        layout.setPresentationFooter(input);
        // WHEN
        String result = layout.getPresentationFooter();
        // THEN
        assertEquals(input, result, "Getter should return the same value that was supplied to the setter, even if it is null or empty");
    }
}
