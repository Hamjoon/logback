package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// No mocks are actually needed, but kept to match the template
@ExtendWith(MockitoExtension.class)
class FileFilterUtil_afterLastSlash_Test {

    /**
     * Provides all non‑null test cases extracted from the JSON payload.
     */
    private static Stream<Arguments> provideAfterLastSlashCases() {
        return Stream.of(// group: afterLastSlash
        Arguments.of("filename.txt", "filename.txt", "String contains no '/' character; method should return the original string."), Arguments.of("dir/file.txt", "file.txt", "String contains a single '/' separating directory and file; method should return the substring after the last slash."), Arguments.of("a/b/c/d.txt", "d.txt", "String contains multiple '/' characters; method should return the part after the final slash."), Arguments.of("/rootfile", "rootfile", "String starts with a '/' (leading slash); method should ignore the leading slash and return the remainder."), Arguments.of("path/to/dir/", "", "String ends with a '/' character; substring after the last slash is an empty string."), Arguments.of("", "", "Empty string input; lastIndexOf('/') returns -1, so the method returns the original empty string."), Arguments.of("/", "", "String consists of only a '/' character; after the last slash the substring is empty."), // group: afterLastSlashAdditional
        Arguments.of("a/b/c/", "", "String ends with a slash after multiple directory levels; method should return an empty string."), Arguments.of("a//b///c.txt", "c.txt", "String contains consecutive slashes; method should locate the last '/' and return the substring after it."), Arguments.of("///", "", "String consists solely of multiple '/' characters; substring after the final slash is empty."), Arguments.of("folder\\file.txt", "folder\\file.txt", "String uses backslashes instead of forward slashes; method should treat it as having no '/' and return the original string."), Arguments.of("目录/文件.txt", "文件.txt", "String contains Unicode characters with a '/' separator; method should correctly return the part after the last slash."), Arguments.of("a/b/c/d/e/f/g/h/i/j/k.txt", "k.txt", "Very long path with many '/' separators; method should still return the substring after the final slash."), Arguments.of("   /space.txt", "space.txt", "String has leading spaces before the slash; method should locate the slash and return the substring after it."), Arguments.of("path/with/slash/at/end//", "", "String ends with two consecutive slashes; the last slash is at the final position, resulting in an empty substring."));
    }

    @Test
    void whenStringContainsNoSlash_thenReturnOriginal() {
        // given
        String input = "filename.txt";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("filename.txt", result, "If there is no '/' character the original string should be returned");
    }

    @Test
    void whenStringEndsWithSlash_thenReturnEmptyString() {
        // given
        String input = "/path/to/directory/";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("", result, "When the last character is '/', the method should return an empty string");
    }

    @Test
    void whenStringHasSingleSlash_thenReturnSubstringAfterSlash() {
        // given
        String input = "dir/file.txt";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("file.txt", result);
    }

    @Test
    void whenStringHasMultipleSlashes_thenReturnSubstringAfterLastSlash() {
        // given
        String input = "/var/log/app/2023/09/01/logfile.log";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("logfile.log", result);
    }

    @Test
    void whenStringStartsWithSlashAndNoOtherSlash_thenReturnRestOfString() {
        // given
        String input = "/onlyfile";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("onlyfile", result);
    }

    @Test
    void whenInputIsEmptyString_thenReturnEmptyString() {
        // given
        String input = "";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("", result);
    }

    @Test
    void whenInputIsOnlySlash_thenReturnEmptyString() {
        // given
        String input = "/";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("", result);
    }

    @Test
    void whenInputContainsBackslashesOnly_thenTreatBackslashAsNormalChar() {
        // given
        String input = "C:\\temp\\file.txt";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        // The method only looks for '/', so it should return the whole string unchanged
        assertEquals("C:\\temp\\file.txt", result);
    }

    /**
     * Parameterised test that checks the normal behaviour of {@code afterLastSlash}.
     *
     * @param input       the string supplied to the method
     * @param expected    the expected result
     * @param description a short description (used only for readability)
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideAfterLastSlashCases")
    void testAfterLastSlash_normalCases(String input, String expected, String description) {
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Verifies that a {@code null} argument results in a {@link NullPointerException}.
     *
     * The original implementation calls {@code sregex.lastIndexOf('/')}, which throws NPE
     * when {@code sregex} is {@code null}.
     */
    @Test
    void whenInputIsNull_thenThrowNullPointerException() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileFilterUtil.afterLastSlash(input), "Null input should cause a NullPointerException because lastIndexOf is invoked on a null reference.");
    }
}