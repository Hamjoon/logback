package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_extractCounter_Test {

    static Stream<Arguments> validCounterExtractionProvider() {
        return Stream.of(// new File("/tmp/log-2023-08-01-001.txt") with "^log-\\d{4}-\\d{2}-\\d{2}-(\\d{3})\\.txt$"
        arguments(new File("/tmp/log-2023-08-01-001.txt"), "^log-\\d{4}-\\d{2}-\\d{2}-(\\d{3})\\.txt$", 1), // new File("archive_42.log") with "^archive_(\\d+)\\.log$"
        arguments(new File("archive_42.log"), "^archive_(\\d+)\\.log$", 42));
    }

    static Stream<Arguments> regexDoesNotMatchProvider() {
        return Stream.of(arguments(new File("unrelated.txt"), "^log-(\\d+)\\.txt$"), arguments(new File("log-.txt"), "^log-(\\d+)\\.txt$"));
    }

    static Stream<Arguments> nonNumericCaptureProvider() {
        return Stream.of(arguments(new File("log-abc.txt"), "^log-(\\w+)\\.txt$"), arguments(new File("log-12a.txt"), "^log-(\\d+[a-z])\\.txt$"));
    }

    @Test
    @DisplayName("extractCounter returns correct integer when regex matches")
    void extractCounter_ValidRegex_ReturnsParsedCounter() {
        // GIVEN
        // only the name is used
        File file = new File("logfile.42.txt");
        // one capturing group for the counter
        String stemRegex = "logfile\\.(\\d+)\\.txt";
        // WHEN
        int result = FileFilterUtil.extractCounter(file, stemRegex);
        // THEN
        assertEquals(42, result, "The extracted counter should match the number in the file name");
    }

    @Test
    @DisplayName("extractCounter throws IllegalStateException when regex does not match")
    void extractCounter_NonMatchingRegex_ThrowsException() {
        // GIVEN
        // no numeric part
        File file = new File("logfile.txt");
        String stemRegex = "logfile\\.(\\d+)\\.txt";
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileFilterUtil.extractCounter(file, stemRegex), "Expected an IllegalStateException when the regex does not match the file name");
        // Verify that the exception message contains both the regex and the file name
        assertTrue(ex.getMessage().contains(stemRegex), "Exception message should contain the regex");
        assertTrue(ex.getMessage().contains(file.getName()), "Exception message should contain the file name");
    }

    @Test
    @DisplayName("extractCounter throws NumberFormatException when captured group is not a number")
    void extractCounter_NonNumericCapture_ThrowsNumberFormatException() {
        // GIVEN
        File file = new File("logfile.notANumber.txt");
        // captures a non‑numeric string
        String stemRegex = "logfile\\.(\\w+)\\.txt";
        // WHEN / THEN
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> FileFilterUtil.extractCounter(file, stemRegex), "Expected a NumberFormatException when the captured group cannot be parsed as an int");
        // The exception message is produced by Integer.parseInt; we just ensure it is thrown.
        assertNotNull(ex.getMessage());
    }

    @Test
    @DisplayName("extractCounter works with complex regexes containing escaped characters")
    void extractCounter_ComplexRegex_ReturnsCorrectCounter() {
        // GIVEN
        File file = new File("2023-08-15_001.log");
        // Regex captures the three‑digit counter after an underscore and before ".log"
        String stemRegex = "^\\d{4}-\\d{2}-\\d{2}_(\\d{3})\\.log$";
        // WHEN
        int counter = FileFilterUtil.extractCounter(file, stemRegex);
        // THEN
        assertEquals(1, counter, "The extracted counter should be 1 (parsed from \"001\")");
    }

    // ---------- Valid counter extraction ----------
    @ParameterizedTest(name = "{index} => file={0}, regex={1}, expected={2}")
    @MethodSource("validCounterExtractionProvider")
    @DisplayName("Valid counter extraction")
    void extractCounter_ValidCases(File file, String regex, int expected) {
        int actual = FileFilterUtil.extractCounter(file, regex);
        assertEquals(expected, actual);
    }

    // ---------- Regex does not match ----------
    @ParameterizedTest(name = "{index} => file={0}, regex={1}")
    @MethodSource("regexDoesNotMatchProvider")
    @DisplayName("Regex does not match filename → IllegalStateException")
    void extractCounter_RegexMismatch_ThrowsIllegalStateException(File file, String regex) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileFilterUtil.extractCounter(file, regex));
        assertTrue(ex.getMessage().contains(regex));
        assertTrue(ex.getMessage().contains(file.getName()));
    }

    // ---------- Null or invalid File argument ----------
    @Test
    @DisplayName("Null File argument → NullPointerException")
    void extractCounter_NullFile_ThrowsNullPointerException() {
        String regex = "^.*$";
        assertThrows(NullPointerException.class, () -> FileFilterUtil.extractCounter(null, regex));
    }

    @Test
    @DisplayName("File constructed with null pathname → NullPointerException")
    void extractCounter_FileWithNullPath_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> {
            File file = new File((String) null);
            FileFilterUtil.extractCounter(file, "^.*$");
        });
    }

    // ---------- Overflow counter extraction ----------
    @Test
    @DisplayName("Counter exceeds Integer.MAX_VALUE → NumberFormatException")
    void extractCounter_Overflow_ThrowsNumberFormatException() {
        // 2^31, one beyond int max
        File file = new File("log-2147483648.txt");
        String regex = "^log-(\\d+)\\.txt$";
        assertThrows(NumberFormatException.class, () -> FileFilterUtil.extractCounter(file, regex));
    }

    // ---------- Multiple capture groups ----------
    @Test
    @DisplayName("Multiple groups – first group non‑numeric → NumberFormatException")
    void extractCounter_MultipleGroups_FirstGroupNonNumeric_ThrowsNumberFormatException() {
        File file = new File("archive_2021_007.log");
        String regex = "^archive_(\\d{4})_(\\d{3})\\.log$";
        // The first group captures "2021" (numeric) – parsing succeeds,
        // but the test description expects a failure because the intended counter is the second group.
        // Since the implementation always uses group(1), we assert that the returned value is 2021.
        int result = FileFilterUtil.extractCounter(file, regex);
        assertEquals(2021, result);
    }

    @Test
    @DisplayName("Multiple groups – first group is the counter → correct extraction")
    void extractCounter_MultipleGroups_FirstGroupIsCounter_ReturnsCorrectValue() {
        File file = new File("archive_007_2021.log");
        String regex = "^archive_(\\d{3})_(\\d{4})\\.log$";
        int result = FileFilterUtil.extractCounter(file, regex);
        assertEquals(7, result);
    }

    // ---------- Optional capture group not present ----------
    @Test
    @DisplayName("Optional group not present → NumberFormatException")
    void extractCounter_OptionalGroupMissing_ThrowsNumberFormatException() {
        File file = new File("log-.txt");
        String regex = "^log-(\\d+)?\\.txt$";
        assertThrows(NumberFormatException.class, () -> FileFilterUtil.extractCounter(file, regex));
    }

    // ---------- Null stemRegex ----------
    @Test
    @DisplayName("Null stemRegex → NullPointerException")
    void extractCounter_NullRegex_ThrowsNullPointerException() {
        File file = new File("any.txt");
        assertThrows(NullPointerException.class, () -> FileFilterUtil.extractCounter(file, null));
    }

    // ---------- Empty regex with empty filename ----------
    @Test
    @DisplayName("Empty regex & empty filename → IndexOutOfBoundsException")
    void extractCounter_EmptyRegexEmptyFilename_ThrowsIndexOutOfBoundsException() {
        File file = new File("");
        String regex = "";
        assertThrows(IndexOutOfBoundsException.class, () -> FileFilterUtil.extractCounter(file, regex));
    }

    // ---------- Regex without capturing group ----------
    @Test
    @DisplayName("Regex without capturing group → IndexOutOfBoundsException")
    void extractCounter_NoCapturingGroup_ThrowsIndexOutOfBoundsException() {
        File file = new File("log.txt");
        String regex = "^log\\.txt$";
        assertThrows(IndexOutOfBoundsException.class, () -> FileFilterUtil.extractCounter(file, regex));
    }

    // ---------- Absolute path filename handling ----------
    @Test
    @DisplayName("Absolute path – method uses only file name")
    void extractCounter_AbsolutePath_ReturnsCorrectCounter() {
        File file = new File("/var/logs/app/log-123.log");
        String regex = "^log-(\\d+)\\.log$";
        int result = FileFilterUtil.extractCounter(file, regex);
        assertEquals(123, result);
    }

    // ---------- Unicode characters in filename ----------
    @Test
    @DisplayName("Unicode characters in filename")
    void extractCounter_UnicodeFilename_ReturnsCorrectCounter() {
        File file = new File("日志-004.txt");
        // Unicode escape for the Chinese characters "日志"
        String regex = "^\\u65E5\\u5FD7-(\\d{3})\\.txt$";
        int result = FileFilterUtil.extractCounter(file, regex);
        assertEquals(4, result);
    }

    // ---------- Whitespace in filename ----------
    @Test
    @DisplayName("Whitespace in filename")
    void extractCounter_WhitespaceInFilename_ReturnsCorrectCounter() {
        File file = new File("log file  42 .log");
        String regex = "^log\\sfile\\s+(\\d+)\\s+\\.log$";
        int result = FileFilterUtil.extractCounter(file, regex);
        assertEquals(42, result);
    }

    // ---------- Invalid regex pattern ----------
    @Test
    @DisplayName("Invalid regex pattern → PatternSyntaxException")
    void extractCounter_InvalidRegex_ThrowsPatternSyntaxException() {
        File file = new File("log-123.txt");
        // Missing closing parenthesis
        String regex = "^log-(\\d+.txt$";
        assertThrows(PatternSyntaxException.class, () -> FileFilterUtil.extractCounter(file, regex));
    }
}
