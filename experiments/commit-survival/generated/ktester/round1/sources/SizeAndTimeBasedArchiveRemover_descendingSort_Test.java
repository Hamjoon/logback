package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_descendingSort_Test {

    private static Context context;

    private FileNamePattern fileNamePattern;

    private SizeAndTimeBasedArchiveRemover remover;

    @BeforeAll
    static void setupBeforeAll() {
        // Global test context – shared by all tests.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh remover instance.
        fileNamePattern = new FileNamePattern("smoke-%d-%i.gz", context);
        // The RollingCalendar argument is not needed for these particular tests,
        // so we pass null (as the original test does).
        remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern, null);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static context reference.
        context = null;
    }

    /* --------------------------------------------------------------------- */
    private SizeAndTimeBasedArchiveRemover buildRemover(String pattern) {
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        // The second argument (RollingCalendar) is not needed for these tests.
        return new SizeAndTimeBasedArchiveRemover(fnp, null);
    }

    @Test
    void smoke() {
        // Arrange
        File[] fileArray = new File[2];
        File[] expected = new File[2];
        // The expected order is descending by the extracted index.
        fileArray[0] = expected[1] = new File("/tmp/smoke-1970-01-01-0.gz");
        fileArray[1] = expected[0] = new File("/tmp/smoke-1970-01-01-1.gz");
        // Act
        remover.descendingSort(fileArray, Instant.ofEpochMilli(0));
        // Assert
        assertArrayEquals(expected, fileArray);
    }

    @Test
    void badFilenames() {
        // Arrange
        File[] fileArray = new File[2];
        File[] expected = new File[2];
        // Files that do not contain a numeric index should retain their original order.
        fileArray[0] = expected[0] = new File("/tmp/smoke-1970-01-01-b.gz");
        fileArray[1] = expected[1] = new File("/tmp/smoke-1970-01-01-c.gz");
        // Act
        remover.descendingSort(fileArray, Instant.ofEpochMilli(0));
        // Assert
        assertArrayEquals(expected, fileArray);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWithDistinctIndices() {
        // pattern "log-%i.txt" captures the integer after "log-"
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = { new File("log-5.txt"), new File("log-2.txt"), new File("log-9.txt"), new File("log-1.txt") };
        File[] expected = { new File("log-9.txt"), new File("log-5.txt"), new File("log-2.txt"), new File("log-1.txt") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWhenIndicesAreEqual() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = { new File("log-3.txt"), new File("log-3.txt") };
        File[] expected = { new File("log-3.txt"), new File("log-3.txt") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWhenNoFileMatchesPattern() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = { new File("randomA.log"), new File("randomB.log") };
        File[] expected = { new File("randomA.log"), new File("randomB.log") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWhenOneFileHasIndexOtherDoesNot() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = { new File("log-7.txt"), new File("unrelated.log") };
        File[] expected = { new File("log-7.txt"), new File("unrelated.log") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWhenCapturedIndexIsEmpty() {
        // The pattern allows an optional digit group – the Logback implementation
        // uses "(\\d*)" for %i when the index may be missing.
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = { // empty index
        new File("log-.txt"), // valid index
        new File("log-4.txt") };
        File[] expected = { new File("log-4.txt"), new File("log-.txt") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWithEmptyArray() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = new File[0];
        File[] expected = new File[0];
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWithNullArrayThrowsNPE() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        assertThrows(NullPointerException.class, () -> remover.descendingSort(null, Instant.parse("2023-01-01T00:00:00Z")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWithLargeIntegerIndices() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = { new File("log-2147483647.txt"), new File("log-100.txt"), new File("log-0.txt") };
        File[] expected = { new File("log-2147483647.txt"), new File("log-100.txt"), new File("log-0.txt") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWithLeadingZeroIndices() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = { new File("log-001.txt"), new File("log-010.txt"), new File("log-002.txt") };
        File[] expected = { new File("log-010.txt"), new File("log-002.txt"), new File("log-001.txt") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWithSameDatePrefixMixedMatches() {
        // Pattern that includes a date placeholder and an index placeholder.
        SizeAndTimeBasedArchiveRemover remover = buildRemover("app-%d{yyyy-MM-dd}-%i.log");
        File[] input = { new File("app-2023-01-01-3.log"), new File("app-2023-01-01-1.log"), new File("app-2023-01-02-9.log"), new File("app-2023-01-02-2.log") };
        File[] expected = { new File("app-2023-01-01-3.log"), new File("app-2023-01-01-1.log"), new File("app-2023-01-02-9.log"), new File("app-2023-01-02-2.log") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWithDuplicateIndicesPreservesOrder() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = { new File("log-4.txt"), new File("log-4.txt"), new File("log-2.txt"), new File("log-4.txt") };
        File[] expected = { new File("log-4.txt"), new File("log-4.txt"), new File("log-2.txt"), new File("log-4.txt") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWithMultipleDigitGroups() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("app-%d{yyyy-MM-dd}-%i.log");
        File[] input = { new File("app-2023-01-01-5.log"), new File("app-2023-01-01-2.log"), new File("app-2023-01-02-9.log") };
        File[] expected = { new File("app-2023-01-01-5.log"), new File("app-2023-01-01-2.log"), new File("app-2023-01-02-9.log") };
        remover.descendingSort(input, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, input);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sortingWithNullInstantThrowsNPE() {
        SizeAndTimeBasedArchiveRemover remover = buildRemover("log-%i.txt");
        File[] input = { new File("log-1.txt"), new File("log-2.txt") };
        assertThrows(NullPointerException.class, () -> remover.descendingSort(input, null));
    }
}
