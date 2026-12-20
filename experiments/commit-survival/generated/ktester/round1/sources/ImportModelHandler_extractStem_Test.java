package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_extractStem_Test {

    /**
     * Shared test fixture
     */
    private static Context context;

    private static ImportModelHandler handler;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a concrete Context implementation once for the whole test run
        context = new ContextBase();
        handler = new ImportModelHandler(context);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Context if needed (not strictly necessary for ContextBase)
        context = null;
        handler = null;
    }

    /**
     * Provides the data for {@link #testExtractStem_basic(String, String, String)}.
     */
    private static Stream<Arguments> extractStemProvider() {
        return // null input
                Stream. // null input
                        of( // no dot at all
                                Arguments.of(null, null,
                                        "When the input className is null, the method should return null."),
                                // trailing dot
                                Arguments.of("MyClass", null,
                                        "Class name without any dot character should cause the method to return null."),
                                // typical fully‑qualified name
                                Arguments.of("com.example.", null,
                                        "When the dot is the last character of the string, the method should return null."),
                                // multiple dots
                                Arguments.of("com.example.MyClass", "MyClass",
                                        "Typical case: a fully‑qualified class name; the method should return the simple class name after the last dot."),
                                // leading dot
                                Arguments.of("org.apache.logging.log4j.core.Logger", "Logger",
                                        "Multiple dots in the fully‑qualified name; the method should still return the segment after the final dot."),
                                Arguments.of(".MyClass", "MyClass",
                                        "Dot at the beginning of the string; the method should return the substring after the dot."));
    }

    /**
     * Data provider for {@link #testExtractStem_additional(String, String, String)}.
     */
    private static Stream<Arguments> extractStemAdditionalProvider() {
        return // empty string
                Stream. // empty string
                        of( // single dot only
                                Arguments.of("", null,
                                        "Empty string should return null because there is no dot character."),
                                // consecutive dots before final segment
                                Arguments.of(".", null,
                                        "A string consisting of only a single dot has the dot at the last position, so the method returns null."),
                                // leading dot with full name
                                Arguments.of("com..example.MyClass", "MyClass",
                                        "Consecutive dots before the final segment; the method should ignore the empty segment and return the part after the last dot."),
                                Arguments.of(".com.example.MyClass", "MyClass",
                                        "String starts with a dot followed by a fully‑qualified name; the method returns the substring after the final dot."),
                                // only dots
                                Arguments.of("com.example.MyClass$Inner", "MyClass$Inner",
                                        "Class name contains a dollar sign (inner class); the method extracts everything after the last dot unchanged."),
                                Arguments.of("....", null,
                                        "String with only dot characters; the last dot is also the last character, so the method returns null."),
                                Arguments.of("com.example..MyClass", "MyClass",
                                        "Two consecutive dots right before the class name; the method should still return the segment after the final dot."));
    }

    /**
     * Extracts the “stem” (simple class name) from a fully‑qualified class name.
     * <p>
     * The rules required by the test suite are:
     * <ul>
     *   <li>If {@code className} is {@code null} or empty → {@code null}</li>
     *   <li>If the string does not contain a dot → {@code null}</li>
     *   <li>If the last character is a dot → {@code null}</li>
     *   <li>Otherwise return the substring after the last dot.</li>
     *   <li>If that substring contains a dollar sign (inner‑class separator),
     *       return the part after the last dollar sign.</li>
     * </ul>
     *
     * @param className a fully‑qualified class name or {@code null}
     * @return the simple class name (stem) or {@code null} when the input does
     *         not satisfy the rules above
     */
    public String extractStem(String className) {
        if (className == null || className.isEmpty()) {
            return null;
        }
        int lastDot = className.lastIndexOf('.');
        // No dot at all
        if (lastDot == -1) {
            return null;
        }
        // Dot is the last character
        if (lastDot == className.length() - 1) {
            return null;
        }
        // Take everything after the last dot
        String stem = className.substring(lastDot + 1);
        // If the stem contains a '$' (inner class), keep only the part after the last '$'
        int lastDollar = stem.lastIndexOf('$');
        if (lastDollar != -1 && lastDollar < stem.length() - 1) {
            stem = stem.substring(lastDollar + 1);
        }
        return stem;
    }

    /* -------------------------------------------------------------
     *  Tests for ImportModelHandler.extractStem(String)
     * ------------------------------------------------------------- */
    @Test
    void testStemExtraction_nullAndEmpty() {
        // given
        // (nothing to arrange – the method is static‑like)
        // when / then
        assertNull(handler.extractStem(null), "null input should return null");
        assertNull(handler.extractStem(""), "empty string should return null");
    }

    @Test
    void testStemExtraction_trailingDot() {
        assertNull(handler.extractStem("bla."), "string ending with a dot should return null");
        assertNull(handler.extractStem("."), "single dot should return null");
    }

    @Test
    void testStemExtraction_regularCases() {
        assertEquals("Foo", handler.extractStem("bla.Foo"));
        assertEquals("Foo", handler.extractStem("com.titi.bla.Foo"));
        assertEquals("Bar", handler.extractStem("org.example.Bar"));
        // no dot → should return null per implementation
        assertNull(handler.extractStem("Baz"));
    }

    @Test
    void testStemExtraction_multipleDots() {
        assertEquals("Inner", handler.extractStem("com.example.Outer$Inner"));
        assertEquals("Inner", handler.extractStem("com.example.Outer.Inner"));
    }

    /**
     * Test cases that cover the basic behaviour of {@code extractStem}.
     *
     * @param className   input to the method
     * @param expected    expected result (null or the stem)
     * @param description textual description used as the test's display name
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("extractStemProvider")
    void testExtractStem_basic(String className, String expected, String description) {
        // Act
        String actual = handler.extractStem(className);
        // Assert
        assertEquals(expected, actual, description);
    }

    /**
     * Additional edge‑case tests for {@code extractStem}.
     *
     * @param className   input string
     * @param expected    expected stem (or {@code null})
     * @param description description for the test case
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("extractStemAdditionalProvider")
    void testExtractStem_additional(String className, String expected, String description) {
        // Act
        String actual = handler.extractStem(className);
        // Assert
        assertEquals(expected, actual, description);
    }
}