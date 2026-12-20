package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_afterLastSlash_Test {

    /**
     * Supplies the test data for {@link #afterLastSlash_VariousInputs(String, String)}.
     *
     * <p>All cases are derived from the supplied JSON description.</p>
     */
    static Stream<Arguments> provideAfterLastSlashCases() {
        return Stream.of(// No '/' present – original string should be returned.
        Arguments.of("filename.txt", "filename.txt"), // Single '/' – substring after the slash.
        Arguments.of("path/filename.txt", "filename.txt"), // Multiple '/' – only the part after the last slash is returned.
        Arguments.of("/var/log/app.log", "app.log"), // Leading '/' – the leading slash is ignored.
        Arguments.of("/filename", "filename"), // Trailing '/' – result should be empty string.
        Arguments.of("path/to/dir/", ""), // Empty string – returns empty string.
        Arguments.of("", ""));
    }

    @Test
    @DisplayName("When the input contains no '/' the original string is returned")
    void afterLastSlash_NoSlash_ReturnsOriginal() {
        // given
        String input = "filename.txt";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals(input, result, "The method should return the original string when no slash is present");
    }

    @Test
    @DisplayName("When the input contains a single '/' the substring after it is returned")
    void afterLastSlash_SingleSlash_ReturnsTail() {
        // given
        String input = "path/to/file.log";
        String expected = "file.log";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("When the input contains multiple '/' the substring after the last slash is returned")
    void afterLastSlash_MultipleSlashes_ReturnsTail() {
        // given
        String input = "/var/log/app/2023/09/15/logfile.txt";
        String expected = "logfile.txt";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("When the input ends with '/' the method returns an empty string")
    void afterLastSlash_TrailingSlash_ReturnsEmptyString() {
        // given
        String input = "some/directory/";
        String expected = "";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("When the input is an empty string the method returns an empty string")
    void afterLastSlash_EmptyString_ReturnsEmptyString() {
        // given
        String input = "";
        String expected = "";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("When the input is null a NullPointerException is thrown")
    void afterLastSlash_NullInput_ThrowsNPE() {
        // given
        String input = null;
        // when / then
        Assertions.assertThrows(NullPointerException.class, () -> FileFilterUtil.afterLastSlash(input), "Method should throw NullPointerException for null input");
    }

    /**
     * Parameterized test that checks the normal contract of {@code afterLastSlash}.
     *
     * <p>Each argument corresponds to one entry from the JSON test case list
     * (except the null‑input case which is handled separately).</p>
     */
    @ParameterizedTest(name = "[{index}] input=\"{0}\" → expected=\"{1}\"")
    @MethodSource("provideAfterLastSlashCases")
    @DisplayName("afterLastSlash – various inputs")
    void afterLastSlash_VariousInputs(String input, String expected) {
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        Assertions.assertEquals(expected, result, () -> "Unexpected result for input: \"" + input + "\"");
    }
}
