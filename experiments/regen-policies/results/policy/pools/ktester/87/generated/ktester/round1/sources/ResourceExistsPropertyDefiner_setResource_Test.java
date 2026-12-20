package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class ResourceExistsPropertyDefiner_setResource_Test {

    /**
     * Instance under test, created before each test method.
     */
    private ResourceExistsPropertyDefiner definer;

    /**
     * Initialise a fresh {@link ResourceExistsPropertyDefiner} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        definer = new ResourceExistsPropertyDefiner();
    }

    /**
     * Clean up after each test – currently just nullify the instance.
     */
    @AfterEach
    void teardownAfterEach() {
        definer = null;
    }

    private static Stream<Arguments> basicAssignmentsProvider() {
        return Stream.of(// typical non‑empty resource name
        Arguments.of("config.properties", "config.properties"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace only (should be stored unchanged)
        Arguments.of("   ", "   "), // very long path (no truncation)
        Arguments.of("very/long/path/to/resource/that/contains/many/segments/resource.txt", "very/long/path/to/resource/that/contains/many/segments/resource.txt"));
    }

    private static Stream<Arguments> firstSetProvider() {
        return Stream.of(Arguments.of("initial/resource.txt", "initial/resource.txt"));
    }

    private static Stream<Arguments> overwriteProvider() {
        return Stream.of(// different values, second overwrites first
        Arguments.of("first/value", "second/value", "second/value"), // same value twice, result unchanged
        Arguments.of("same/value", "same/value", "same/value"), // overwrite non‑null with null
        Arguments.of("temp/value", null, null));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("path/with space and-underscore_123.txt", "path/with space and-underscore_123.txt"), Arguments.of("path/with/special!@#$%^&*()_+{}|:<>?.txt", "path/with/special!@#$%^&*()_+{}|:<>?.txt"), // literal backslash‑t and backslash‑n (not actual tab/newline)
        Arguments.of("path/with\\tTab\\nNewLine", "path/with\\tTab\\nNewLine"), Arguments.of("classpath:/my/config.properties", "classpath:/my/config.properties"));
    }

    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("资源/文件/示例.txt", "资源/文件/示例.txt"), Arguments.of("emoji-🚀-resource.txt", "emoji-🚀-resource.txt"));
    }

    /**
     * Verify that {@code setResource} stores the provided string and that
     * {@code getResource} returns the same value.
     */
    @Test
    void setResource_storesValue_correctly() {
        // given
        String expected = "classpath:my/config.xml";
        // when
        definer.setResource(expected);
        // then
        assertEquals(expected, definer.getResource(), "The resource string set via setResource should be returned by getResource");
    }

    /**
     * Verify that setting a {@code null} resource does not cause an exception
     * and that {@code getResource} returns {@code null}.
     */
    @Test
    void setResource_withNull_returnsNull() {
        // given
        String expected = null;
        // when
        definer.setResource(expected);
        // then
        assertNull(definer.getResource(), "When a null resource is set, getResource should return null");
    }

    /**
     * Verify that setting an empty string is handled gracefully and that
     * {@code getResource} returns the empty string.
     */
    @Test
    void setResource_withEmptyString_returnsEmptyString() {
        // given
        String expected = "";
        // when
        definer.setResource(expected);
        // then
        assertEquals(expected, definer.getResource(), "An empty string set as resource should be returned unchanged");
    }

    /**
     * Basic assignment scenarios: typical value, empty, null, whitespace,
     * and a very long path. All cases are exercised via a single
     * {@link ParameterizedTest}.
     */
    @ParameterizedTest(name = "[{index}] setResource(''{0}'') → expected ''{1}''")
    @MethodSource("basicAssignmentsProvider")
    void setResource_basicAssignments(String input, String expected) {
        definer.setResource(input);
        assertEquals(expected, definer.getResource(), () -> "Expected getResource() to return " + expected + " after setResource(" + input + ")");
    }

    /**
     * Overwriting behaviour – single call verification (the first value
     * should be stored correctly).
     */
    @ParameterizedTest(name = "[{index}] first setResource(''{0}'') → expected ''{1}''")
    @MethodSource("firstSetProvider")
    void setResource_overwrite_firstSet(String first, String expected) {
        definer.setResource(first);
        assertEquals(expected, definer.getResource(), () -> "After first setResource, expected " + expected);
    }

    /**
     * Overwriting behaviour – two successive calls. The second call should
     * overwrite the value stored by the first call.
     */
    @ParameterizedTest(name = "[{index}] setResource(''{0}'') then setResource(''{1}'') → expected ''{2}''")
    @MethodSource("overwriteProvider")
    void setResource_overwrite_multipleCalls(String first, String second, String expected) {
        definer.setResource(first);
        definer.setResource(second);
        assertEquals(expected, definer.getResource(), () -> "After two setResource calls, expected " + expected);
    }

    /**
     * Special characters handling – ensure that characters such as spaces,
     * underscores, punctuation, tabs, newlines and class‑path prefixes are
     * stored unchanged.
     */
    @ParameterizedTest(name = "[{index}] setResource(''{0}'') → expected ''{1}''")
    @MethodSource("specialCharactersProvider")
    void setResource_specialCharacters(String input, String expected) {
        definer.setResource(input);
        assertEquals(expected, definer.getResource(), () -> "Special characters should be preserved for input: " + input);
    }

    /**
     * Unicode and emoji handling – verify that non‑ASCII characters are
     * stored without corruption.
     */
    @ParameterizedTest(name = "[{index}] setResource(''{0}'') → expected ''{1}''")
    @MethodSource("unicodeProvider")
    void setResource_unicodeAndEmoji(String input, String expected) {
        definer.setResource(input);
        assertEquals(expected, definer.getResource(), () -> "Unicode/emoji characters should be preserved for input: " + input);
    }

    /**
     * Extremely long input – generate a string of 5,000 'a' characters.
     * The setter should store the whole string without truncation.
     */
    @Test
    void setResource_extremelyLongInput() {
        // given: 5,000 'a' characters
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        // when
        definer.setResource(longString);
        // then
        assertEquals(longString, definer.getResource(), "The extremely long string should be stored and returned unchanged");
        assertEquals(5000, definer.getResource().length(), "The length of the stored string should be 5000 characters");
    }
}
