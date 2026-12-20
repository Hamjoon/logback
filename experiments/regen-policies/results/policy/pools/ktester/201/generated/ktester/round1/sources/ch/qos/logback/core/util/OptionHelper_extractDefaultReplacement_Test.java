package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OptionHelper_extractDefaultReplacement_Test {

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(arguments(null, null, null));
    }

    static Stream<Arguments> noDelimiterProvider() {
        return Stream.of(arguments("myKey", "myKey", null));
    }

    static Stream<Arguments> delimiterAtStartProvider() {
        return Stream.of(// Expected first element is empty string, second is "default"
        arguments(":-default", "", "default"));
    }

    static Stream<Arguments> delimiterAtEndProvider() {
        return Stream.of(// Expected second element is empty string
        arguments("key:-", "key", ""));
    }

    static Stream<Arguments> multipleDelimitersProvider() {
        return Stream.of(arguments("key1:-def1:-def2", "key1", "def1:-def2"));
    }

    static Stream<Arguments> spacesAroundDelimiterProvider() {
        return Stream.of(// Preserve the spaces exactly as they appear in the input
        arguments(" key :- default ", " key ", " default "));
    }

    static Stream<Arguments> onlyDelimiterProvider() {
        return Stream.of(arguments(":-", "", ""));
    }

    @Test
    void shouldReturnArrayWithNullElementsWhenKeyIsNull() {
        // given
        String key = null;
        // when
        String[] result = OptionHelper.extractDefaultReplacement(key);
        // then
        assertNotNull(result, "Result array must not be null");
        assertEquals(2, result.length, "Result array must have length 2");
        assertNull(result[0], "First element should be null for null input");
        assertNull(result[1], "Second element should be null for null input");
    }

    @Test
    void shouldReturnOriginalKeyAndNullSecondElementWhenNoDefaultDelimiterPresent() {
        // given
        String key = "simpleKey";
        // when
        String[] result = OptionHelper.extractDefaultReplacement(key);
        // then
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals("simpleKey", result[0], "First element should be the original key");
        assertNull(result[1], "Second element should be null when no default delimiter is present");
    }

    @Test
    void shouldSplitKeyAtFirstDefaultDelimiter() {
        // given
        String key = "myKey:-defaultValue";
        // when
        String[] result = OptionHelper.extractDefaultReplacement(key);
        // then
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals("myKey", result[0], "First element should contain the part before the delimiter");
        assertEquals("defaultValue", result[1], "Second element should contain the part after the delimiter");
    }

    @Test
    void shouldSplitAtFirstOccurrenceWhenMultipleDelimitersExist() {
        // given
        String key = "first:-second:-third";
        // when
        String[] result = OptionHelper.extractDefaultReplacement(key);
        // then
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals("first", result[0], "First element should be the substring before the first delimiter");
        assertEquals("second:-third", result[1], "Second element should contain the remainder after the first delimiter");
    }

    @Test
    void shouldHandleEmptyStringKey() {
        // given
        String key = "";
        // when
        String[] result = OptionHelper.extractDefaultReplacement(key);
        // then
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals("", result[0], "First element should be the empty string");
        assertNull(result[1], "Second element should be null when delimiter is absent");
    }

    @Test
    void shouldHandleKeyThatEndsWithDelimiterWithoutReplacement() {
        // given
        String key = "keyWithDelimiter:-";
        // when
        String[] result = OptionHelper.extractDefaultReplacement(key);
        // then
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals("keyWithDelimiter", result[0], "First element should be the part before the delimiter");
        assertEquals("", result[1], "Second element should be an empty string when nothing follows the delimiter");
    }

    /**
     * Group: Null input
     */
    @ParameterizedTest(name = "{index} => key={0}")
    @MethodSource("nullInputProvider")
    void nullInput(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(expectedFirst, result[0]);
        assertEquals(expectedSecond, result[1]);
    }

    /**
     * Group: Key without default delimiter
     */
    @ParameterizedTest(name = "{index} => key={0}")
    @MethodSource("noDelimiterProvider")
    void keyWithoutDefaultDelimiter(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(expectedFirst, result[0]);
        assertEquals(expectedSecond, result[1]);
    }

    /**
     * Group: Key with default delimiter at start
     */
    @ParameterizedTest(name = "{index} => key={0}")
    @MethodSource("delimiterAtStartProvider")
    void keyWithDelimiterAtStart(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(expectedFirst, result[0]);
        assertEquals(expectedSecond, result[1]);
    }

    /**
     * Group: Key with default delimiter at end
     */
    @ParameterizedTest(name = "{index} => key={0}")
    @MethodSource("delimiterAtEndProvider")
    void keyWithDelimiterAtEnd(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(expectedFirst, result[0]);
        assertEquals(expectedSecond, result[1]);
    }

    /**
     * Group: Key with multiple delimiters
     */
    @ParameterizedTest(name = "{index} => key={0}")
    @MethodSource("multipleDelimitersProvider")
    void keyWithMultipleDelimiters(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(expectedFirst, result[0]);
        assertEquals(expectedSecond, result[1]);
    }

    /**
     * Group: Key with spaces around delimiter
     */
    @ParameterizedTest(name = "{index} => key={0}")
    @MethodSource("spacesAroundDelimiterProvider")
    void keyWithSpacesAroundDelimiter(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(expectedFirst, result[0]);
        assertEquals(expectedSecond, result[1]);
    }

    /**
     * Group: Key consisting only of delimiter
     */
    @ParameterizedTest(name = "{index} => key={0}")
    @MethodSource("onlyDelimiterProvider")
    void keyConsistingOnlyOfDelimiter(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(expectedFirst, result[0]);
        assertEquals(expectedSecond, result[1]);
    }
}