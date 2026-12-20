package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// No mocks are needed for this test, but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class FileFilterUtil_slashify_Test {

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(Arguments.of("Typical Windows path with backslashes should be converted to forward slashes.", "C:\\temp\\file.txt", "C:/temp/file.txt"), Arguments.of("String that already contains only forward slashes should remain unchanged.", "/usr/local/bin", "/usr/local/bin"), Arguments.of("String without any slash characters should be returned unchanged.", "noSlash", "noSlash"), Arguments.of("String containing a mix of backslashes and forward slashes should have only backslashes replaced.", "mixed\\path/with\\both", "mixed/path/with/both"), Arguments.of("Empty string should be returned unchanged.", "", ""));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(Arguments.of("A single backslash character should be replaced by a single forward slash.", "\\", "/"), Arguments.of("Consecutive backslashes should each be replaced, resulting in consecutive forward slashes.", "C:\\\\double\\\\backslashes", "C://double//backslashes"), Arguments.of("Multiple trailing backslashes should all be converted to forward slashes.", "C:\\\\\\\\", "C:////"), Arguments.of("Unicode characters should be preserved while backslashes are replaced.", "😀\\test", "😀/test"), Arguments.of("Path ending with a backslash should have the trailing slash converted to a forward slash.", "C:\\temp\\folder\\subfolder\\", "C:/temp/folder/subfolder/"));
    }

    @Test
    void slashify_replacesBackslashesWithForwardSlashes() {
        // given
        String input = "C:\\temp\\my\\file.txt";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals("C:/temp/my/file.txt", result);
    }

    @Test
    void slashify_multipleBackslashesAreAllReplaced() {
        // given
        String input = "\\\\server\\share\\folder\\subfolder";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals("//server/share/folder/subfolder", result);
    }

    @Test
    void slashify_stringWithoutBackslashesIsUnchanged() {
        // given
        String input = "/already/forward/slash/path";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals("/already/forward/slash/path", result);
    }

    @Test
    void slashify_emptyStringReturnsEmptyString() {
        // given
        String input = "";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals("", result);
    }

    @Test
    void slashify_nullInputThrowsNullPointerException() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileFilterUtil.slashify(input));
    }

    @Test
    void slashify_mixedSeparatorsAreHandledCorrectly() {
        // given
        String input = "C:/mixed\\path/with\\both";
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        // forward slashes stay, backslashes become forward slashes
        assertEquals("C:/mixed/path/with/both", result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    void slashify_normal_cases(String description, String input, String expected) {
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCasesProvider")
    void slashify_edge_cases(String description, String input, String expected) {
        // when
        String result = FileFilterUtil.slashify(input);
        // then
        assertEquals(expected, result, description);
    }

    @Test
    void slashify_error_nullInput_throwsNullPointerException() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileFilterUtil.slashify(input), "Passing null should result in a NullPointerException because the method invokes replace on a null reference.");
    }
}
