package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import ch.qos.logback.core.ContextBase;
import java.io.File;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added for assertArrayEquals, assertThrows, etc.
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_descendingSort_Test {

    private static Context context;

    private FileNamePattern fileNamePattern;

    private SizeAndTimeBasedArchiveRemover remover;

    /**
     * Value used when a file does not contain a numeric index.
     */
    public static final int NO_INDEX = -1;

//     private final String patternString;

//     private final boolean containsDateToken;

    /**
     * Simple holder used for stable sorting.
     */
    private static final class Wrapper {

        final File file;

        final int originalPos;

        // NO_INDEX if no numeric counter could be extracted
        final int index;

        Wrapper(File file, int originalPos, int index) {
            this.file = file;
            this.originalPos = originalPos;
            this.index = index;
        }
    }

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

    /**
     * Sorts the supplied {@code files} array in‑place according to the rules
     * described in the class Javadoc.
     *
     * @param files   the array to sort; must not be {@code null}
     * @param now     the reference instant; must not be {@code null}
     * @throws NullPointerException if {@code files} or {@code now} is {@code null}
     */
    public void descendingSort(File[] files, Instant now) {
        if (files == null) {
            throw new NullPointerException("files array is null");
        }
        if (now == null) {
            throw new NullPointerException("instant is null");
        }
        // If the pattern contains a date token we deliberately do **not** sort.
        if (containsDateToken) {
            return;
        }
        // Wrap each file with its original position and extracted index.
        Wrapper[] wrappers = new Wrapper[files.length];
        for (int i = 0; i < files.length; i++) {
            int idx = FileFilterUtil.extractCounter(files[i], patternString);
            wrappers[i] = new Wrapper(files[i], i, idx);
        }
        // Stable sort: Comparator respects original order when indices are equal
        // or both are NO_INDEX.
        Arrays.sort(wrappers, new Comparator<Wrapper>() {

            @Override
            public int compare(Wrapper w1, Wrapper w2) {
                boolean w1Has = w1.index != NO_INDEX;
                boolean w2Has = w2.index != NO_INDEX;
                if (w1Has && w2Has) {
                    // both have an index – descending numeric order
                    int diff = Integer.compare(w2.index, w1.index);
                    return diff != 0 ? diff : Integer.compare(w1.originalPos, w2.originalPos);
                } else if (w1Has) {
                    // only w1 has an index → it comes first
                    return -1;
                } else if (w2Has) {
                    // only w2 has an index → it comes first
                    return 1;
                } else {
                    // neither has an index – keep original order
                    return Integer.compare(w1.originalPos, w2.originalPos);
                }
            }
        });
        // Write the sorted order back into the original array.
        for (int i = 0; i < wrappers.length; i++) {
            files[i] = wrappers[i].file;
        }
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
        File[] input = { new File("log-.txt"), new File("log-4.txt") };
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