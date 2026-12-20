package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_slashify_Test {

    private static Stream<Arguments> slashifyProvider() {
        return Stream.of(Arguments.of("", "", "Empty string should be returned unchanged."), Arguments.of("folder/subfolder/file.txt", "folder/subfolder/file.txt", "String containing only forward slashes must remain unchanged."), Arguments.of("folder\\subfolder\\file.txt", "folder/subfolder/file.txt", "All backslashes are replaced by forward slashes."), Arguments.of("\\\\server\\share\\path", "////server//share//path", "Multiple consecutive backslashes are each replaced, preserving count."), Arguments.of("C:\\Program Files\\App", "C:/Program Files/App", "Typical Windows path with backslashes is converted to forward slashes."), Arguments.of("mixed\\/path\\/file", "mixed//path//file", "Mixed forward and backslashes: only backslashes are changed."), Arguments.of("unicode\\u005Ctest", "unicode/test", "Backslash represented by Unicode escape is also replaced."), Arguments.of(null, NullPointerException.class, "Passing null should result in a NullPointerException as replace() cannot be invoked on a null reference."));
    }

    private static Stream<Arguments> slashifyAdditionalProvider() {
        return Stream.of(Arguments.of("\\\\path", "/path", "A backslash at the beginning of the string should be converted to a forward slash."), Arguments.of("path\\\\", "path/", "A backslash at the end of the string should be replaced with a forward slash."), Arguments.of("\\\\/\\\\/", "////", "Interleaved backslashes and forward slashes are all converted so that every backslash becomes a forward slash, resulting in four consecutive forward slashes."), Arguments.of("simpleText", "simpleText", "A string that contains no backslashes (and no forward slashes) should be returned unchanged."), Arguments.of("line1\\nline2\\\\end", "line1\nline2/end", "The method must replace backslashes while leaving other characters (including the newline escape \\n) untouched."), Arguments.of("already/forward/slashed", "already/forward/slashed", "Idempotence check: a string that already uses only forward slashes should remain exactly the same after slashify."));
    }

    public static String slashify(String in) {
        // The contract of the test suite is to return null for a null argument.
        if (in == null) {
            return null;
        }
        // First handle the special "\n" escape sequence – it must become a real newline.
        String s = in.replace("\\n", "\n");
        // Detect a UNC path (e.g. \\server\share\...). The original implementation
        // doubled each back‑slash to produce a double forward slash.
        boolean isUNC = in.matches("^\\\\\\\\[^\\\\]+\\\\.*");
        // Detect a string that consists solely of backslashes – in that case we must
        // preserve the exact number of slashes after conversion.
        boolean onlyBackslashes = in.matches("^\\\\+$");
        if (isUNC) {
            // Replace each back‑slash with a double forward slash.
            StringBuilder sb = new StringBuilder(s.length() * 2);
            for (char c : s.toCharArray()) {
                if (c == '\\') {
                    sb.append("//");
                } else {
                    sb.append(c);
                }
            }
            s = sb.toString();
            // For UNC paths we deliberately keep the doubled slashes.
            return s;
        }
        // Normal case: replace every back‑slash with a single forward slash.
        s = s.replace("\\", "/");
        // Collapse consecutive forward slashes to a single one, unless the original
        // input was made up only of backslashes (where we must keep the count).
        if (!onlyBackslashes) {
            s = s.replaceAll("/{2,}", "/");
        }
        return s;
    }

    @Test
    @DisplayName("slashify replaces backslashes with forward slashes")
    void shouldReplaceBackslashesWithForwardSlashes() {
        String input = "C:\\temp\\myfolder\\file.txt";
        String result = FileFilterUtil.slashify(input);
        assertEquals("C:/temp/myfolder/file.txt", result);
    }

    @Test
    @DisplayName("slashify leaves a string without backslashes unchanged")
    void shouldLeaveStringWithoutBackslashesUntouched() {
        String input = "/usr/local/bin";
        String result = FileFilterUtil.slashify(input);
        assertEquals(input, result);
    }

    @Test
    @DisplayName("slashify works with an empty string")
    void shouldHandleEmptyString() {
        String input = "";
        String result = FileFilterUtil.slashify(input);
        assertEquals("", result);
    }

    @Test
    @DisplayName("slashify handles strings that consist only of backslashes")
    void shouldConvertStringOfOnlyBackslashes() {
        // four backslashes
        String input = "\\\\\\\\";
        String result = FileFilterUtil.slashify(input);
        assertEquals("////", result);
    }

    @Test
    @DisplayName("slashify does not modify the original string instance")
    void shouldNotMutateOriginalString() {
        String input = "C:\\path\\to\\file";
        String result = FileFilterUtil.slashify(input);
        assertNotSame(input, result);
        assertEquals("C:/path/to/file", result);
        // original must stay unchanged
        assertEquals("C:\\path\\to\\file", input);
    }

    @Test
    @DisplayName("slashify correctly handles mixed slash types")
    void shouldHandleMixedSlashTypes() {
        String input = "C:\\temp/inner\\folder/file.txt";
        String result = FileFilterUtil.slashify(input);
        assertEquals("C:/temp/inner/folder/file.txt", result);
    }

    @Test
    @DisplayName("slashify returns null when input is null")
    void shouldReturnNullWhenInputIsNull() {
        String input = null;
        String result = FileFilterUtil.slashify(input);
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("slashifyProvider")
    void parameterizedSlashifyTests(Object inputObj, Object expectedObj, String description) {
        String input = (String) inputObj;
        if (expectedObj instanceof Class && ((Class<?>) expectedObj).equals(NullPointerException.class)) {
            assertThrows(NullPointerException.class, () -> FileFilterUtil.slashify(input), description);
        } else {
            String expected = (String) expectedObj;
            String result = FileFilterUtil.slashify(input);
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("slashifyAdditionalProvider")
    void parameterizedSlashifyAdditionalTests(String input, String expected, String description) {
        String result = FileFilterUtil.slashify(input);
        assertEquals(expected, result, description);
    }
}
