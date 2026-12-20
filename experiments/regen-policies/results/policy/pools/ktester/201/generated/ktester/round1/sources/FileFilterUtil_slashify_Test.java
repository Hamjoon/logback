package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_slashify_Test {

    /**
     * Supplies the cases from the JSON group {@code slashify}.
     *
     * @return a stream of {@link Arguments} (input, expected)
     */
    static Stream<Arguments> slashifyTestCases() {
        return Stream.of(// Typical Windows path
        arguments("C:\\temp\\file.txt", "C:/temp/file.txt"), // Mixed separators – only backslashes are replaced
        arguments("C:/temp\\file.txt", "C:/temp/file.txt"), // No backslashes – unchanged
        arguments("C:/temp/file.txt", "C:/temp/file.txt"), // Empty string
        arguments("", ""), // String composed solely of backslashes (three of them)
        arguments("\\\\\\", "///"), // Backslashes at the beginning and end
        arguments("\\path\\to\\dir\\", "/path/to/dir/"), // Backslash followed by a regular character
        arguments("line\\nbreak", "line/nbreak"));
    }

    /**
     * Supplies the cases from the JSON group {@code slashify_additional}.
     *
     * @return a stream of {@link Arguments} (input, expected)
     */
    static Stream<Arguments> slashifyAdditionalTestCases() {
        return Stream.of(// Single trailing backslash
        arguments("folder\\", "folder/"), // Backslashes preceding forward slashes – results in double forward slash at start
        arguments("\\/path\\to\\file", "//path/to/file"), // Unicode emoji followed by a backslash
        arguments("😀\\test", "😀/test"), // Consecutive backslashes (including a double backslash)
        arguments("C:\\temp\\\\folder", "C:/temp///folder"), // Already using only forward slashes
        arguments("path/with/forward/slash", "path/with/forward/slash"), // Literal Unicode escape sequence – backslash is replaced
        arguments("\\u005C", "/u005C"));
    }

    @Test
    @DisplayName("Slashify replaces backslashes with forward slashes")
    void shouldReplaceBackslashesWithForwardSlashes() {
        // given
        String input = "C:\\temp\\folder\\file.txt";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals("C:/temp/folder/file.txt", result);
    }

    @Test
    @DisplayName("Slashify leaves a string without backslashes unchanged")
    void shouldLeaveStringWithoutBackslashesUnchanged() {
        // given
        String input = "/already/forward/slash/path";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals(input, result);
    }

    @Test
    @DisplayName("Slashify works with an empty string")
    void shouldHandleEmptyString() {
        // given
        String input = "";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals("", result);
    }

    @Test
    @DisplayName("Slashify handles a string that contains both slash types")
    void shouldHandleMixedSlashTypes() {
        // given
        String input = "C:\\temp/dir\\subdir/file.txt";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals("C:/temp/dir/subdir/file.txt", result);
    }

    @Test
    @DisplayName("Slashify returns a new string instance")
    void shouldReturnNewStringInstance() {
        // given
        String input = "C:\\path";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertNotSame(input, result);
        assertEquals("C:/path", result);
    }

    @Test
    @DisplayName("Slashify throws NullPointerException when input is null")
    void shouldThrowNPEWhenInputIsNull() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileFilterUtil.slashify(input));
    }

    /**
     * Parameterised test for the main {@code slashify} group.
     *
     * @param input    the raw input string (may contain backslashes)
     * @param expected the expected output after conversion
     */
    @ParameterizedTest(name = "[{index}] slashify(''{0}'') => ''{1}''")
    @MethodSource("slashifyTestCases")
    void slashify_mainGroup(String input, String expected) {
        // when
        String actual = FileFilterUtil.slashify(input);
        // then
        assertEquals(expected, actual);
    }

    /**
     * Parameterised test for the additional {@code slashify_additional} group.
     *
     * @param input    the raw input string
     * @param expected the expected output after conversion
     */
    @ParameterizedTest(name = "[{index}] slashify_additional(''{0}'') => ''{1}''")
    @MethodSource("slashifyAdditionalTestCases")
    void slashify_additionalGroup(String input, String expected) {
        // when
        String actual = FileFilterUtil.slashify(input);
        // then
        assertEquals(expected, actual);
    }

    /**
     * Test that a {@code null} argument results in a {@link NullPointerException}.
     */
    @Test
    @DisplayName("slashify(null) throws NullPointerException")
    void slashify_nullArgument() {
        assertThrows(NullPointerException.class, () -> FileFilterUtil.slashify(null));
    }
}
