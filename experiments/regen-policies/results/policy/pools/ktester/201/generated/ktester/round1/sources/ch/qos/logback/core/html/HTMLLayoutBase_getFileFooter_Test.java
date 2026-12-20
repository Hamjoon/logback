package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getFileFooter_Test {

    private HTMLLayoutBase<Object> layout;

    /**
     * Concrete subclass used only for exercising the {@code getFileFooter} method.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // No converters are needed for the footer test.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // The layout is not used for rendering events in these tests.
            // Returning an empty string satisfies the abstract contract.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh layout for each test to guarantee isolation.
        layout = new TestHTMLLayout();
        // The layout does not need to be started for the footer method.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        layout = null;
    }

    /**
     * Supplies the expectations used by the parameterized test above.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> footerExpectationProvider() {
        return Stream.of(// 1. Correct content
        org.junit.jupiter.params.provider.Arguments.of("Correct content", (java.util.function.Consumer<String>) footer -> assertEquals(CoreConstants.LINE_SEPARATOR + "</body></html>", footer, "Footer must match the exact expected string")), // 2. Idempotent behavior
        org.junit.jupiter.params.provider.Arguments.of("Idempotent call", (java.util.function.Consumer<String>) footer -> {
            HTMLLayoutBase_getFileFooter_Test testInstance = new HTMLLayoutBase_getFileFooter_Test();
            testInstance.layout = new TestHTMLLayout();
            String secondCall = testInstance.layout.getFileFooter();
            assertEquals(footer, secondCall, "Subsequent calls must return the same footer");
        }), // 3. Length verification
        org.junit.jupiter.params.provider.Arguments.of("Length verification", (java.util.function.Consumer<String>) footer -> assertEquals(CoreConstants.LINE_SEPARATOR.length() + "</body></html>".length(), footer.length(), "Footer length should be exact")), // 4. No extra characters
        org.junit.jupiter.params.provider.Arguments.of("No extra characters", (java.util.function.Consumer<String>) footer -> {
            String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
            assertEquals(expected, footer, "Footer must contain only the expected characters");
        }), // 5. Immutability check
        org.junit.jupiter.params.provider.Arguments.of("Immutability", (java.util.function.Consumer<String>) footer -> {
            String mutated = footer + "X";
            HTMLLayoutBase_getFileFooter_Test testInstance = new HTMLLayoutBase_getFileFooter_Test();
            testInstance.layout = new TestHTMLLayout();
            String fresh = testInstance.layout.getFileFooter();
            assertEquals(footer, fresh, "Original footer must remain unchanged after external mutation attempt");
            assertNotEquals(mutated, fresh, "Mutated string should differ from the genuine footer");
        }));
    }

    @Test
    void getFileFooter_returnsCorrectHtmlFooter() {
        // GIVEN
        String expectedFooter = CoreConstants.LINE_SEPARATOR + "</body></html>";
        // WHEN
        String actualFooter = layout.getFileFooter();
        // THEN
        assertEquals(expectedFooter, actualFooter, "The file footer should consist of a line separator followed by </body></html>");
    }

    @Test
    void getFileFooter_isIdempotent() {
        // GIVEN
        String firstCall = layout.getFileFooter();
        // WHEN
        String secondCall = layout.getFileFooter();
        // THEN
        assertEquals(firstCall, secondCall, "Multiple invocations of getFileFooter should return the same string");
    }

    /**
     * Verify that the length of the returned footer matches the expected sum.
     */
    @Test
    void getFileFooter_hasExpectedLength() {
        // GIVEN
        int expectedLength = CoreConstants.LINE_SEPARATOR.length() + "</body></html>".length();
        // WHEN
        String footer = layout.getFileFooter();
        // THEN
        assertEquals(expectedLength, footer.length(), "Footer length should equal line separator length plus closing tags length");
    }

    /**
     * Assert that the footer contains no characters other than the line separator and the exact sequence.
     */
    @Test
    void getFileFooter_containsNoExtraCharacters() {
        // GIVEN
        String footer = layout.getFileFooter();
        String expectedContent = CoreConstants.LINE_SEPARATOR + "</body></html>";
        // THEN
        assertEquals(expectedContent, footer, "Footer should contain exactly the line separator followed by </body></html> with no extra characters");
    }

    /**
     * Demonstrate immutability: modifying a previously obtained string does not affect subsequent calls.
     */
    @Test
    void getFileFooter_isImmutable() {
        // GIVEN
        String original = layout.getFileFooter();
        // Simulate an external modification (strings are immutable, so we create a new one)
        String altered = original + " extra";
        // WHEN
        String afterAlterationCall = layout.getFileFooter();
        // THEN
        assertEquals(original, afterAlterationCall, "A later call to getFileFooter must return the original unchanged footer, proving immutability");
        assertNotEquals(altered, afterAlterationCall, "The artificially altered string must not equal the genuine footer");
    }

    /**
     * Parameterized test that re‑uses the same expectations for clarity and future extensibility.
     */
    @ParameterizedTest
    @MethodSource("footerExpectationProvider")
    void getFileFooter_parameterized(String description, java.util.function.Consumer<String> assertion) {
        // GIVEN
        String footer = layout.getFileFooter();
        // WHEN / THEN
        assertion.accept(footer);
    }
}
