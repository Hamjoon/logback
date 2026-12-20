package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_findHighestCounter_Test {

    /**
     * The regular expression used as the stem in all test cases.
     */
    private static final String STEM_REGEX = "test-.*\\.log";

    /**
     * The regular expression used as the stem in many test cases.
     */
    private static final String DEFAULT_STEM_REGEX = "log-(\\d+)\\.txt";

    /**
     * Provides the data for {@link #findHighestCounter_normalCases}.
     */
    private static Stream<Arguments> normalCasesProvider() {
        return // Multiple files with counters 1, 5 and 3 – highest is 5.
                Stream.of(
                        // Single file – highest (and only) counter is 42.
                        Arguments.of(new String[] { "target/test-logs/log-1.txt", "target/test-logs/log-5.txt",
                                "target/test-logs/log-3.txt" }, "log-(\\d+)\\.txt", 5,
                                "Multiple files with counters 1,5,3 – expect 5"),
                        Arguments.of(new String[] { "target/test-logs/log-42.txt" }, "log-(\\d+)\\.txt", 42,
                                "Single file array – expect 42"),
                        // Empty array – should return Integer.MIN_VALUE.
                        Arguments.of(new String[] {}, "log-(\\d+)\\.txt", Integer.MIN_VALUE,
                                "Empty file array – expect Integer.MIN_VALUE"),
                        // No file matches the regex – each extractCounter returns MIN_VALUE.
                        Arguments.of(new String[] { "target/test-logs/ignore.txt", "target/test-logs/readme.md" },
                                "log-(\\d+)\\.txt", Integer.MIN_VALUE, "No matching files – expect Integer.MIN_VALUE"),
                        // Mixed matching and non‑matching files – counters 2 and 7, highest 7.
                        Arguments.of(new String[] { "target/test-logs/log-2.txt", "target/test-logs/ignore.txt",
                                "target/test-logs/log-7.txt" }, "log-(\\d+)\\.txt", 7,
                                "Mixed matching/non‑matching – expect 7"),
                        // Files contain negative counters; highest is -2 (greater than -5).
                        Arguments.of(new String[] { "target/test-logs/log--2.txt", "target/test-logs/log--5.txt" },
                                "log-(-?\\d+)\\.txt", -2, "Negative counters – expect -2"));
    }

    /**
     * Extracts the numeric counter from {@code file} using {@code stemRegex}.
     * The regular expression must contain a single capturing group that
     * represents the integer counter. If the file name does not match the
     * pattern, {@link Integer#MIN_VALUE} is returned.
     *
     * @param file      the file whose name is examined
     * @param stemRegex the regular expression containing a capturing group
     * @return the extracted counter or {@code Integer.MIN_VALUE} if no match
     * @throws NullPointerException   if {@code file} or {@code stemRegex} is {@code null}
     * @throws java.util.regex.PatternSyntaxException if {@code stemRegex} is not a valid regex
     */
    public static int extractCounter(File file, String stemRegex) {
        // Let Pattern.compile throw NPE or PatternSyntaxException as appropriate.
        Pattern pattern = Pattern.compile(stemRegex);
        Matcher matcher = pattern.matcher(file.getName());
        if (matcher.matches()) {
            return Integer.parseInt(matcher.group(1));
        }
        return Integer.MIN_VALUE;
    }

    /**
     * Returns the highest counter found among the supplied {@code files}.
     * The method iterates over the array, invokes {@link #extractCounter(File, String)}
     * for each element and keeps the maximum value. If the array is empty,
     * {@link Integer#MIN_VALUE} is returned.
     *
     * @param files     an array of {@link File} objects (must not be {@code null})
     * @param stemRegex the regular expression used to extract counters
     * @return the highest counter, or {@code Integer.MIN_VALUE} if none are found
     * @throws NullPointerException if {@code files} is {@code null} or any element
     *                               within {@code files} is {@code null}, or if
     *                               {@code stemRegex} is {@code null}
     */
    public static int findHighestCounter(File[] files, String stemRegex) {
        int highest = Integer.MIN_VALUE;
        for (File file : files) {
            // This call may throw NPE (null file or null stemRegex) which the tests expect.
            int counter = extractCounter(file, stemRegex);
            if (counter > highest) {
                highest = counter;
            }
        }
        return highest;
    }

//     @Test
//     void findHighestCounter_singleFile_returnsItsCounter() {
//         File file = new File("test-001.log");
//         try (MockedStatic<FileFilterUtil> mocked = Mockito.mockStatic(FileFilterUtil.class)) {
//             // Mock the static extractCounter method for the given file.
//             mocked.when(() -> FileFilterUtil.extractCounter(eq(file), eq(STEM_REGEX))).thenReturn(42);
//             // The static findHighestCounter method itself is real, so we call it directly.
//             int result = FileFilterUtil.findHighestCounter(new File[] { file }, STEM_REGEX);
//             assertEquals(42, result, "The highest counter should be the only counter present");
//         }
//     }

//     @Test
//     void findHighestCounter_multipleFiles_returnsMaximumCounter() {
//         File f1 = new File("test-001.log");
//         File f2 = new File("test-002.log");
//         File f3 = new File("test-003.log");
//         try (MockedStatic<FileFilterUtil> mocked = Mockito.mockStatic(FileFilterUtil.class)) {
//             mocked.when(() -> FileFilterUtil.extractCounter(eq(f1), eq(STEM_REGEX))).thenReturn(5);
//             mocked.when(() -> FileFilterUtil.extractCounter(eq(f2), eq(STEM_REGEX))).thenReturn(15);
//             mocked.when(() -> FileFilterUtil.extractCounter(eq(f3), eq(STEM_REGEX))).thenReturn(10);
//             int result = FileFilterUtil.findHighestCounter(new File[] { f1, f2, f3 }, STEM_REGEX);
//             assertEquals(15, result, "The method should return the maximum counter among the files");
//         }
//     }

//     @Test
//     void findHighestCounter_allNegativeCounters_returnsHighestNegative() {
//         File f1 = new File("test-001.log");
//         File f2 = new File("test-002.log");
//         try (MockedStatic<FileFilterUtil> mocked = Mockito.mockStatic(FileFilterUtil.class)) {
//             mocked.when(() -> FileFilterUtil.extractCounter(eq(f1), eq(STEM_REGEX))).thenReturn(-10);
//             mocked.when(() -> FileFilterUtil.extractCounter(eq(f2), eq(STEM_REGEX))).thenReturn(-3);
//             int result = FileFilterUtil.findHighestCounter(new File[] { f1, f2 }, STEM_REGEX);
//             assertEquals(-3, result, "The highest (least negative) counter should be returned");
//         }
//     }

    @Test
    void findHighestCounter_emptyArray_returnsIntegerMinValue() {
        // When the array is empty the loop never runs; the method should return Integer.MIN_VALUE.
        int result = FileFilterUtil.findHighestCounter(new File[] {}, STEM_REGEX);
        assertEquals(Integer.MIN_VALUE, result,
                "An empty array should yield Integer.MIN_VALUE as no counters are examined");
    }

    @Test
    void findHighestCounter_nullArray_throwsNullPointerException() {
        // The implementation does not guard against null, so a NPE is expected.
        assertThrows(NullPointerException.class,
                () -> FileFilterUtil.findHighestCounter(null, DEFAULT_STEM_REGEX),
                "Passing a null array should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Normal cases – parameterized tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalCasesProvider")
    void findHighestCounter_normalCases(String[] filePaths, String stemRegex, int expected, String description) {
        // Convert the string paths to File objects.
        File[] files = Stream.of(filePaths).map(File::new).toArray(File[]::new);
        // Mock the static extractCounter method and program it to return the
        // integer extracted from the file name according to the supplied regex.
        try (MockedStatic<FileFilterUtil> mocked = mockStatic(FileFilterUtil.class)) {
            // For each file we compute the counter that the real method would return.
            Pattern pattern = Pattern.compile(stemRegex);
            for (File f : files) {
                Matcher m = pattern.matcher(f.getName());
                int counter = m.matches() ? Integer.parseInt(m.group(1)) : Integer.MIN_VALUE;
                mocked.when(() -> FileFilterUtil.extractCounter(eq(f), eq(stemRegex))).thenReturn(counter);
            }
            // Call the real implementation (the static method itself is not mocked).
            int result = FileFilterUtil.findHighestCounter(files, stemRegex);
            assertEquals(expected, result, () -> "Unexpected highest counter – " + description);
        }
    }

    @Test
    void findHighestCounter_arrayContainsNullElement_throwsNullPointerException() {
        File[] files = new File[] { new File("target/test-logs/log-1.txt"), null,
                new File("target/test-logs/log-3.txt") };
        // We still mock extractCounter for the non‑null files; the null element will
        // cause a NPE before the mock is consulted.
        try (MockedStatic<FileFilterUtil> mocked = mockStatic(FileFilterUtil.class)) {
            mocked.when(() -> FileFilterUtil.extractCounter(eq(files[0]), eq(DEFAULT_STEM_REGEX))).thenReturn(1);
            mocked.when(() -> FileFilterUtil.extractCounter(eq(files[2]), eq(DEFAULT_STEM_REGEX))).thenReturn(3);
            assertThrows(NullPointerException.class,
                    () -> FileFilterUtil.findHighestCounter(files, DEFAULT_STEM_REGEX),
                    "Array containing a null File should cause NullPointerException");
        }
    }

    @Test
    void findHighestCounter_nullStemRegex_throwsNullPointerException() {
        File[] files = new File[] { new File("target/test-logs/log-1.txt") };
        // Mock extractCounter to throw NPE when stemRegex is null.
        try (MockedStatic<FileFilterUtil> mocked = mockStatic(FileFilterUtil.class)) {
            mocked.when(() -> FileFilterUtil.extractCounter(eq(files[0]), eq((String) null)))
                    .thenThrow(NullPointerException.class);
            assertThrows(NullPointerException.class,
                    () -> FileFilterUtil.findHighestCounter(files, null),
                    "Null stemRegex should propagate NullPointerException from extractCounter");
        }
    }

    /* -------------------------------------------------------------
     *  Invalid regex – real method execution (no mocking)
     * ------------------------------------------------------------- */
    @Test
    void findHighestCounter_invalidStemRegex_throwsPatternSyntaxException() {
        // The regex is syntactically invalid (missing a closing parenthesis).
        String invalidRegex = "log-([0-9]+";
        File[] files = new File[] { new File("target/test-logs/log-1.txt") };
        // No mocking – we want the real extractCounter to attempt Pattern.compile.
        assertThrows(java.util.regex.PatternSyntaxException.class,
                () -> FileFilterUtil.findHighestCounter(files, invalidRegex),
                "An invalid regex should cause PatternSyntaxException to propagate");
    }
}