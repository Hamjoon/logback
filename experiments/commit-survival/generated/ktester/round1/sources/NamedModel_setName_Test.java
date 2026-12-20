package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedModel_setName_Test {

    private NamedModel namedModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        namedModel = new NamedModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        namedModel = null;
    }

    /**
     * Supplies all test data defined in the JSON specification.
     *
     * <p>
     * Each {@code arguments} entry corresponds to one test case.
     * The first element is the value passed to {@code setName},
     * the second element is the expected result from {@code getName}.
     * </p>
     */
    static Stream<Arguments> nameProvider() {
        // Typical non‑empty name
        // Set a typical non‑empty name and verify that getName() returns the same value.
        Arguments case1 = arguments("Alice", "Alice");
        // Empty string
        // Set an empty string as the name; getName() should return the empty string.
        Arguments case2 = arguments("", "");
        // Null value (already covered by a dedicated test, but included for completeness)
        // Set the name to null; getName() should return null without throwing an exception.
        Arguments case3 = arguments(null, null);
        // Longer name with underscores and digits
        // Set a longer name containing underscores and digits; getName() must return the exact string.
        Arguments case4 = arguments("Bob_the_Builder_12345", "Bob_the_Builder_12345");
        // Name containing a newline character
        // Set a name containing a newline character to ensure special characters are stored unchanged.
        Arguments case5 = arguments("John\nDoe", "John\nDoe");
        // Whitespace only
        // Set a name consisting only of whitespace characters; getName() should return the exact whitespace string.
        Arguments case6 = arguments("   ", "   ");
        // Leading and trailing spaces
        // Set a name with leading and trailing spaces to verify that spaces are preserved.
        Arguments case7 = arguments("  Alice  ", "  Alice  ");
        // Very long string (10 000 'a' characters)
        // Set a very long name (10,000 characters) to test handling of large strings without truncation.
        String longString = "a".repeat(10_000);
        Arguments case8 = arguments(longString, longString);
        // Non‑Latin Unicode (Japanese)
        // Set a name containing non‑Latin Unicode characters (Japanese) to verify proper storage and retrieval.
        Arguments case9 = arguments("こんにちは", "こんにちは");
        // Emoji (surrogate pair)
        // Set a name consisting of an emoji to ensure the method handles characters outside the BMP.
        Arguments case10 = arguments("😀", "😀");
        // Tab character
        // Set a name containing a tab character to confirm that control characters are preserved.
        Arguments case11 = arguments("\t", "\t");
        // Carriage return + newline
        // Set a name with carriage return and newline sequence to test handling of multiple control characters.
        Arguments case12 = arguments("\r\n", "\r\n");
        // Null character (U+0000) inside the string
        // Set a name containing the null character to verify that it is stored correctly and does not terminate the string.
        Arguments case13 = arguments("\u0000", "\u0000");
        return Stream.of(case1, case2, case3, case4, case5, case6, case7, case8, case9, case10, case11, case12, case13);
    }

    @Test
    @DisplayName("setName should store the provided non‑null value")
    void setNameStoresProvidedValue() {
        // given
        String expected = "myModel";
        // when
        namedModel.setName(expected);
        // then
        assertEquals(expected, namedModel.getName(), "The name retrieved via getName() should match the value passed to setName()");
    }

    @Test
    @DisplayName("setName should allow null values")
    void setNameAcceptsNull() {
        // given
        String expected = null;
        // when
        namedModel.setName(expected);
        // then
        assertNull(namedModel.getName(), "The name should be null after calling setName(null)");
    }

    @ParameterizedTest(name = "{index}: setName({0}) ⇒ expected \"{1}\"")
    @MethodSource("nameProvider")
    @DisplayName("setName should correctly store various kinds of strings")
    void setNameHandlesVariousInputs(String input, String expected) {
        // when
        namedModel.setName(input);
        // then
        assertEquals(expected, namedModel.getName(), () -> "Expected getName() to return the exact value that was set");
    }
}