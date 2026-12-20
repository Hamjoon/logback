package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_findHighestCounter_Test {

    /**
     * Mocked static version of {@link FileFilterUtil}.
     */
    private MockedStatic<FileFilterUtil> fileFilterUtilMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a static mock that delegates to real methods except those we stub.
        fileFilterUtilMock = mockStatic(FileFilterUtil.class, CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (fileFilterUtilMock != null) {
            fileFilterUtilMock.close();
        }
    }

    /**
     * Generic stub for {@link FileFilterUtil#extractCounter(File, String)}.
     * It applies the supplied {@code stemRegex} to the file name; if the
     * regex matches, the first capturing group is parsed as an {@code int}.
     * When the name does not match, {@code Integer.MIN_VALUE} is returned,
     * mirroring the behaviour of the real implementation.
     */
    private void stubExtractCounter() {
        fileFilterUtilMock.when(() -> FileFilterUtil.extractCounter(any(File.class), anyString())).thenAnswer(invocation -> {
            File file = invocation.getArgument(0);
            String regex = invocation.getArgument(1);
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(file.getName());
            if (matcher.matches() && matcher.groupCount() >= 1) {
                return Integer.parseInt(matcher.group(1));
            }
            return Integer.MIN_VALUE;
        });
    }

    /**
     * Supplies all non‑exceptional test scenarios.
     */
    private static Stream<Arguments> provideScenarios() {
        return Stream.of(// Normal scenarios with mixed counters
        Arguments.of(new String[] { "/tmp/logs/app_1.log", "/tmp/logs/app_3.log", "/tmp/logs/app_2.log" }, "app_(\\d+)\\.log", 3), Arguments.of(new String[] { "/tmp/logs/app_10.log", "/tmp/logs/app_5.log", "/tmp/logs/app_8.log" }, "app_(\\d+)\\.log", 10), // Single element array
        Arguments.of(new String[] { "/var/logs/app_7.log" }, "app_(\\d+)\\.log", 7), // All counters equal
        Arguments.of(new String[] { "/tmp/app_4.log", "/tmp/app_4.log", "/tmp/app_4.log" }, "app_(\\d+)\\.log", 4), // Counters include zero
        Arguments.of(new String[] { "/logs/app_0.log", "/logs/app_3.log", "/logs/app_2.log" }, "app_(\\d+)\\.log", 3), // Stem regex with non‑capturing group and extra literals
        Arguments.of(new String[] { "/data/app-001.log", "/data/app-010.log", "/data/app-005.log" }, "app-(?:0*)(\\d{1,3})\\.log", 10), // Files not matching stemRegex
        Arguments.of(new String[] { "/tmp/ignore.txt", "/tmp/app.log", "/tmp/app_abc.log" }, "app_(\\d+)\\.log", Integer.MIN_VALUE), // Mixed matching and non‑matching files
        Arguments.of(new String[] { "/tmp/app_4.log", "/tmp/readme.md", "/tmp/app_9.log" }, "app_(\\d+)\\.log", 9));
    }

    /**
     * Verifies that {@code findHighestCounter} returns the maximum counter
     * value produced by the stubbed {@code extractCounter} implementation.
     */
    @Test
    void shouldReturnMaximumCounterFromArray() {
        // GIVEN
        File f1 = new File("alpha-1.log");
        File f2 = new File("alpha-7.log");
        File f3 = new File("alpha-3.log");
        File[] files = new File[] { f1, f2, f3 };
        String stemRegex = "alpha-(\\d+)\\.log";
        // Stub extractCounter to return the number that appears in the file name.
        fileFilterUtilMock.when(() -> FileFilterUtil.extractCounter(any(File.class), eq(stemRegex))).thenAnswer(invocation -> {
            File file = invocation.getArgument(0);
            String name = file.getName();
            // Very simple parsing – extract the digits between '-' and '.'
            int dash = name.indexOf('-');
            int dot = name.lastIndexOf('.');
            return Integer.parseInt(name.substring(dash + 1, dot));
        });
        // WHEN
        int result = FileFilterUtil.findHighestCounter(files, stemRegex);
        // THEN
        assertEquals(7, result, "The highest counter (7) should be returned");
    }

    /**
     * Verifies the behaviour when the supplied array is empty.
     * The method should return {@code Integer.MIN_VALUE} because the loop never updates the initial value.
     */
    @Test
    void shouldReturnMinValueWhenArrayIsEmpty() {
        // GIVEN
        File[] emptyArray = new File[0];
        String stemRegex = "app_(\\d+)\\.log";
        // No need to stub extractCounter – it will never be called.
        // (The generic stub would also be harmless here.)
        // WHEN
        int result = FileFilterUtil.findHighestCounter(emptyArray, stemRegex);
        // THEN
        assertEquals(Integer.MIN_VALUE, result, "An empty array should yield Integer.MIN_VALUE as no counter can be extracted");
    }

    /**
     * Optional defensive test – passing {@code null} for the array should raise a {@link NullPointerException}.
     * This mirrors the current implementation which does not guard against null.
     */
    @Test
    void shouldThrowNpeWhenArrayIsNull() {
        // GIVEN
        File[] nullArray = null;
        String stemRegex = "app_(\\d+)\\.log";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> FileFilterUtil.findHighestCounter(nullArray, stemRegex), "Passing a null array should result in NullPointerException");
    }

    /**
     * Parameterized test that covers the majority of scenarios described in the JSON.
     *
     * @param paths      absolute (or relative) file paths used to construct the {@code File[]} argument
     * @param stemRegex  the regex that {@code extractCounter} will apply
     * @param expected   the expected highest counter returned by {@code findHighestCounter}
     */
    @ParameterizedTest(name = "{index}: expected={2}")
    @MethodSource("provideScenarios")
    void shouldReturnExpectedHighestCounter(String[] paths, String stemRegex, int expected) {
        // GIVEN
        File[] files = Arrays.stream(paths).map(File::new).toArray(File[]::new);
        // install the generic stub
        stubExtractCounter();
        // WHEN
        int result = FileFilterUtil.findHighestCounter(files, stemRegex);
        // THEN
        assertEquals(expected, result, () -> String.format("For regex [%s] and files %s the expected max is %d", stemRegex, Arrays.toString(paths), expected));
    }
}
