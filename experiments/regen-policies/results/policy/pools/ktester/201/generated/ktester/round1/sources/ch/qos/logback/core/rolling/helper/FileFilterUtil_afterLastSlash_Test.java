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
     * Provides test data extracted from the JSON specification.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the input string (may be {@code null})</li>
     *   <li>the expected result (ignored when an exception is expected)</li>
     *   <li>the expected exception type, or {@code null} if no exception is expected</li>
     * </ul>
     */
    private static Stream<Arguments> afterLastSlashProvider() {
        return Stream.of(// 1. No slash
        Arguments.of("filename.txt", "filename.txt", null), // 2. Typical absolute path
        Arguments.of("/path/to/file.txt", "file.txt", null), // 3. Path ending with a slash
        Arguments.of("C:/folder/subfolder/", "", null), // 4. Empty input string
        Arguments.of("", "", null), // 5. Only slashes
        Arguments.of("////", "", null), // 6. Consecutive slashes inside the path
        Arguments.of("folder//file", "file", null), // 7. Leading slash only
        Arguments.of("/leadingSlash", "leadingSlash", null), // 8. Trailing slash only
        Arguments.of("trailingSlash/", "", null), // 9. Mixed separators – backslash is NOT a delimiter
        Arguments.of("mixed/sep\\backslash", "sep\\backslash", null), // 10. Null input – expect NPE
        Arguments.of(null, null, NullPointerException.class));
    }

    @Test
    @DisplayName("when string contains no slash, the original string is returned")
    void returnsOriginalIfNoSlash() {
        // given
        String input = "filename.txt";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("filename.txt", result);
    }

    @Test
    @DisplayName("when string contains a single slash, the part after the slash is returned")
    void returnsSubstringAfterSingleSlash() {
        // given
        String input = "path/to/file.log";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("file.log", result);
    }

    @Test
    @DisplayName("when string contains multiple slashes, the part after the last slash is returned")
    void returnsSubstringAfterLastSlashInMultipleSlashPath() {
        // given
        String input = "/var/log/app/2023/08/15/logfile.txt";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("logfile.txt", result);
    }

    @Test
    @DisplayName("when string ends with a slash, an empty string is returned")
    void returnsEmptyStringIfPathEndsWithSlash() {
        // given
        String input = "/some/directory/";
        // when
        String result = FileFilterUtil.afterLastSlash(input);
        // then
        assertEquals("", result);
    }

    @Test
    @DisplayName("when input is null, a NullPointerException is thrown")
    void throwsNPEWhenInputIsNull() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileFilterUtil.afterLastSlash(input));
    }

    @ParameterizedTest(name = "[{index}] afterLastSlash(''{0}'') → expected: {1}{2}")
    @MethodSource("afterLastSlashProvider")
    @DisplayName("parameterised test covering all afterLastSlash scenarios")
    void parameterisedAfterLastSlashTests(String input, String expected, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Verify that the expected exception is thrown for the given input.
            assertThrows(expectedException, () -> FileFilterUtil.afterLastSlash(input));
        } else {
            // Normal case – method should return the expected substring.
            String actual = FileFilterUtil.afterLastSlash(input);
            assertEquals(expected, actual, () -> String.format("Unexpected result for input '%s'", input));
        }
    }
}
