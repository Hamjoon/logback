package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.List;
import java.util.Arrays;

class LayoutBase_setPresentationFooter_Test {

    private TestLayout layout;

    /**
     * Concrete implementation of the abstract {@link LayoutBase} for testing purposes.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String getContentType() {
            // Minimal implementation required by LayoutBase
            return "text/plain";
        }

        @Override
        public String doLayout(Object event) {
            // Not needed for these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC in long test suites.
        layout = null;
    }

    /**
     * Supplies all test cases described in the JSON document.
     *
     * Each {@link Arguments} instance contains:
     *   1. A {@link List} of {@link String} values that will be fed to the setter
     *      (the list may contain a single element or multiple elements for “call twice” cases).
     *   2. The expected final value returned by {@code getPresentationFooter}.
     */
    static Stream<Arguments> presentationFooterProvider() {
        // Helper to create a list from varargs for readability.
        java.util.function.BiFunction<String[], String, Arguments> arg = (arr, exp) -> Arguments.of(Arrays.asList(arr), exp);
        // 1. Regular non‑null string
        Arguments case1 = arg.apply(new String[] { "Simple Footer" }, "Simple Footer");
        // 2. Empty string
        Arguments case2 = arg.apply(new String[] { "" }, "");
        // 3. Null value
        Arguments case3 = arg.apply(new String[] { null }, null);
        // 4. Two different values – second overwrites first
        Arguments case4 = arg.apply(new String[] { "First Footer", "Second Footer" }, "Second Footer");
        // 5. String consisting only of spaces
        Arguments case5 = arg.apply(new String[] { "   " }, "   ");
        // 6. String with leading/trailing newlines
        Arguments case6 = arg.apply(new String[] { "\nFooter\n" }, "\nFooter\n");
        // 7. Unicode characters (snowman emoji)
        Arguments case7 = arg.apply(new String[] { "\u2603 Snowman ☃" }, "\u2603 Snowman ☃");
        // 8. Long string (100 'a' characters)
        String longA = "a".repeat(100);
        Arguments case8 = arg.apply(new String[] { longA }, longA);
        // 9. Non‑null followed by null – null overwrites
        Arguments case9 = arg.apply(new String[] { "NonNull Footer", null }, null);
        // 10. Null followed by non‑null – last non‑null wins
        Arguments case10 = arg.apply(new String[] { null, "AfterNull Footer" }, "AfterNull Footer");
        // 11. Same value twice – result unchanged
        Arguments case11 = arg.apply(new String[] { "SameValue", "SameValue" }, "SameValue");
        // 12. Escaped quotes and backslashes
        Arguments case12 = arg.apply(new String[] { "\"Quote\" and \\Backslash\\" }, "\"Quote\" and \\Backslash\\");
        return Stream.of(case1, case2, case3, case4, case5, case6, case7, case8, case9, case10, case11, case12);
    }

    @Test
    void setPresentationFooter_assignsValueCorrectly() {
        // given
        String expectedFooter = "My Footer";
        // when
        layout.setPresentationFooter(expectedFooter);
        // then
        assertEquals(expectedFooter, layout.getPresentationFooter(), "The presentation footer should be stored exactly as provided.");
    }

    @Test
    void setPresentationFooter_allowsNull() {
        // given
        String expectedFooter = null;
        // when
        layout.setPresentationFooter(expectedFooter);
        // then
        assertNull(layout.getPresentationFooter(), "The presentation footer should be null when set to null.");
    }

    /**
     * Executes a series of {@code setPresentationFooter} calls (in the order supplied)
     * and asserts that the final value returned by {@code getPresentationFooter}
     * matches the expected result.
     *
     * @param footers   a list of values to pass to {@code setPresentationFooter} sequentially
     * @param expected  the value that should be returned by the getter after the last call
     */
    @ParameterizedTest(name = "{index}: setPresentationFooter sequence {0} => expected \"{1}\"")
    @MethodSource("presentationFooterProvider")
    void setPresentationFooter_variousScenarios(List<String> footers, String expected) {
        // Apply each footer value in the order they appear in the test case.
        for (String footer : footers) {
            layout.setPresentationFooter(footer);
        }
        // Verify the final stored value.
        assertEquals(expected, layout.getPresentationFooter(), () -> "After setting sequence " + footers + " the getter should return " + expected);
    }
}
