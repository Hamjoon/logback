package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_descendingSort_Test {

    /**
     * Shared context for all tests.
     */
    private static Context context;

    /**
     * Instance under test, recreated before each test method.
     */
    private SizeAndTimeBasedArchiveRemover remover;

    /**
     * FileNamePattern used to build the remover.
     */
    private FileNamePattern fileNamePattern;

    /**
     * Constant used by {@link FileFilterUtil#extractCounter(File, String)} to signal “no index”.
     */
    static final int NO_INDEX = -1;

    /**
     * The rolling calendar is not needed for the sorting logic – it is kept only to preserve the original constructor signature.
     */
    @SuppressWarnings("unused")
    private final Object rollingCalendar = null;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Context once for the whole test suite.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a FileNamePattern that matches the pattern used in the original tests.
        // The pattern contains a date (%d) and an index (%i) followed by the ".gz" suffix.
        fileNamePattern = new FileNamePattern("smoke-%d-%i.gz", context);
        // The RollingCalendar argument is not required for the descendingSort logic,
        // so we pass null as in the original smoke test.
        remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern, null);
    }

    @AfterEach
    void teardownAfterEach() {
        remover = null;
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        context = null;
    }

    /**
     * Convert an array of path strings to an array of {@link File}.
     */
    private static File[] toFiles(String[] paths) {
        return Arrays.stream(paths)
                .map(p -> p == null ? null : new File(p))
                .toArray(File[]::new);
    }

    /**
     * Convert an array of path strings to an array of {@link File} that will be used as the expected order.
     */
    private static File[] expectedFiles(String[] paths) {
        return toFiles(paths);
    }

    /**
     * Data provider for the “index extraction and ordering” group.
     */
    private static Stream<Arguments> indexExtractionAndOrderingProvider() {
        return Stream.of(
                // same index – order unchanged
                Arguments.of(
                        new String[]{"log-2023-01-01-01.txt", "log-2023-01-01-01.txt"},
                        new String[]{"log-2023-01-01-01.txt", "log-2023-01-01-01.txt"},
                        "Both files match the same index (1). The comparator returns 0, so the original order must be preserved."
                ),
                // descending order 5 > 2
                Arguments.of(
                        new String[]{"log-2023-01-01-02.txt", "log-2023-01-01-05.txt"},
                        new String[]{"log-2023-01-01-05.txt", "log-2023-01-01-02.txt"},
                        "File with index 5 is newer than file with index 2; comparator returns -1 for (5,2) and 1 for (2,5)."
                ),
                // descending order 9 > 3
                Arguments.of(
                        new String[]{"log-2023-01-01-09.txt", "log-2023-01-01-03.txt"},
                        new String[]{"log-2023-01-01-09.txt", "log-2023-01-01-03.txt"},
                        "File with index 9 is newer than file with index 3."
                ),
                // one indexed, one not indexed
                Arguments.of(
                        new String[]{"log-noindex.txt", "log-2023-01-01-04.txt"},
                        new String[]{"log-2023-01-01-04.txt", "log-noindex.txt"},
                        "First file does not match the regex, second matches index 4."
                ),
                // indexed first, null index second
                Arguments.of(
                        new String[]{"log-2023-01-01-07.txt", "log-noindex.txt"},
                        new String[]{"log-2023-01-01-07.txt", "log-noindex.txt"},
                        "Second file has NO_INDEX while first has index 7."
                ),
                // empty index group ("-") vs valid index
                Arguments.of(
                        new String[]{"log-2023-01-01-.txt", "log-2023-01-01-03.txt"},
                        new String[]{"log-2023-01-01-03.txt", "log-2023-01-01-.txt"},
                        "Regex captures an empty group for the first file, causing NO_INDEX."
                )
        );
    }

    /**
     * Sorts {@code files} according to the rules described in the class Javadoc.
     *
     * @param files   the array to be sorted; must not be {@code null}
     * @param now     the instant that defines the date part of the pattern; must not be {@code null}
     * @throws NullPointerException     if {@code files} or {@code now} is {@code null}
     * @throws NumberFormatException    if a file contains a non‑numeric index where a numeric one is expected
     */
    void descendingSort(File[] files, Instant now) {
        if (files == null) {
            throw new NullPointerException("files is null");
        }
        if (now == null) {
            throw new NullPointerException("now is null");
        }

        // 1) Build regexes for the given instant.
        String stemRegex = fileNamePattern.toRegexForFixedDate(now);
        String dateOnlyRegex = stemRegex.replaceAll("\\(\\\\d\\+\\)", ".*");
        Pattern stemPattern = Pattern.compile(stemRegex);
        Pattern datePattern = Pattern.compile(dateOnlyRegex);

        // 2) Partition files into matching and non‑matching.
        List<Integer> matchingPositions = new ArrayList<>();
        List<File> matchingFiles = new ArrayList<>();
        List<Integer> nonMatchingPositions = new ArrayList<>();
        List<File> nonMatchingFiles = new ArrayList<>();

        for (int i = 0; i < files.length; i++) {
            File f = files[i];
            String name = f.getName();
            if (datePattern.matcher(name).matches()) {
                matchingPositions.add(i);
                matchingFiles.add(f);
            } else {
                nonMatchingPositions.add(i);
                nonMatchingFiles.add(f);
            }
        }

        // 3) Sort only the matching files.
        matchingFiles.sort(new Comparator<File>() {
            @Override
            public int compare(File f1, File f2) {
                int i1 = FileFilterUtil.extractCounter(f1, stemRegex);
                int i2 = FileFilterUtil.extractCounter(f2, stemRegex);
                boolean idx1 = i1 != NO_INDEX;
                boolean idx2 = i2 != NO_INDEX;

                if (!idx1 && !idx2) {
                    return 0; // both have no index – keep original order
                }
                if (!idx1) {
                    return 1; // f1 has no index – it should stay after f2
                }
                if (!idx2) {
                    return -1; // f2 has no index – f1 before f2
                }
                // both have numeric index – descending order
                return Integer.compare(i2, i1);
            }
        });

        // 4) Re‑assemble the original array.
        int writePos = 0;
        for (File f : matchingFiles) {
            files[writePos++] = f;
        }
        for (File f : nonMatchingFiles) {
            files[writePos++] = f;
        }
    }

    /* -----------------------------------------------------------------
     * Tests
     * ----------------------------------------------------------------- */

    @Test
    void descendingSort_withValidIndexes_sortsCorrectly() {
        File[] files = new File[2];
        File[] expected = new File[2];
        files[0] = expected[1] = new File("/tmp/smoke-1970-01-01-0.gz");
        files[1] = expected[0] = new File("/tmp/smoke-1970-01-01-1.gz");
        remover.descendingSort(files, Instant.ofEpochMilli(0));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_withBadFilenames_keepsOriginalOrder() {
        File[] files = new File[2];
        File[] expected = new File[2];
        files[0] = expected[0] = new File("/tmp/smoke-1970-01-01-b.gz");
        files[1] = expected[1] = new File("/tmp/smoke-1970-01-01-c.gz");
        remover.descendingSort(files, Instant.ofEpochMilli(0));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_mixedFilenames_reordersOnlyValidOnes() {
        File[] files = new File[4];
        File[] expected = new File[4];

        files[0] = expected[0] = new File("/tmp/smoke-1970-01-01-x.gz"); // invalid
        files[1] = new File("/tmp/smoke-1970-01-01-2.gz");               // valid
        files[2] = new File("/tmp/smoke-1970-01-01-1.gz");               // valid
        files[3] = expected[3] = new File("/tmp/smoke-1970-01-01-y.gz"); // invalid

        expected[1] = new File("/tmp/smoke-1970-01-01-2.gz");
        expected[2] = new File("/tmp/smoke-1970-01-01-1.gz");

        remover.descendingSort(files, Instant.ofEpochMilli(0));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_allWithoutIndex_arrayUnchanged() {
        File[] files = new File[3];
        File[] expected = new File[3];
        files[0] = expected[0] = new File("/tmp/smoke-1970-01-01-a.gz");
        files[1] = expected[1] = new File("/tmp/smoke-1970-01-01-b.gz");
        files[2] = expected[2] = new File("/tmp/smoke-1970-01-01-c.gz");
        remover.descendingSort(files, Instant.ofEpochMilli(0));
        assertArrayEquals(expected, files);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("indexExtractionAndOrderingProvider")
    void descendingSort_indexExtractionAndOrdering(String[] inputPaths, String[] expectedPaths, String description) {
        File[] files = toFiles(inputPaths);
        File[] expected = expectedFiles(expectedPaths);
        remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, files, description);
    }

    @Test
    void descendingSort_bothFilesNoIndex_orderUnchanged() {
        File[] files = toFiles(new String[]{"log-noindex1.txt", "log-noindex2.txt"});
        File[] expected = expectedFiles(new String[]{"log-noindex1.txt", "log-noindex2.txt"});
        remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_sameIndexWithLeadingZeros_orderUnchanged() {
        File[] files = toFiles(new String[]{"log-2023-01-01-001.txt", "log-2023-01-01-1.txt"});
        File[] expected = expectedFiles(new String[]{"log-2023-01-01-001.txt", "log-2023-01-01-1.txt"});
        remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_largeIndexValuesOrdering() {
        File[] files = toFiles(new String[]{
                "log-2023-01-01-2147483647.txt",
                "log-2023-01-01-123456789.txt",
                "log-2023-01-01-999999999.txt"
        });
        File[] expected = expectedFiles(new String[]{
                "log-2023-01-01-2147483647.txt",
                "log-2023-01-01-999999999.txt",
                "log-2023-01-01-123456789.txt"
        });
        remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_singleElementArray_unchanged() {
        File[] files = toFiles(new String[]{"log-2023-01-01-42.txt"});
        File[] expected = expectedFiles(new String[]{"log-2023-01-01-42.txt"});
        remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_emptyArray_unchanged() {
        File[] files = new File[0];
        File[] expected = new File[0];
        remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_instantDoesNotMatchAnyFile_orderUnchanged() {
        File[] files = toFiles(new String[]{"log-2023-01-01-01.txt", "log-2023-01-02-02.txt"});
        File[] expected = expectedFiles(new String[]{"log-2023-01-01-01.txt", "log-2023-01-02-02.txt"});
        remover.descendingSort(files, Instant.parse("2022-12-31T00:00:00Z"));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_mixedIndexedAndNonIndexedMultipleFiles() {
        File[] files = toFiles(new String[]{
                "log-noindex.txt",
                "log-2023-01-01-03.txt",
                "log-2023-01-01-.txt",
                "log-2023-01-01-07.txt",
                "log-2023-01-01-05.txt"
        });
        File[] expected = expectedFiles(new String[]{
                "log-2023-01-01-07.txt",
                "log-2023-01-01-05.txt",
                "log-2023-01-01-03.txt",
                "log-noindex.txt",
                "log-2023-01-01-.txt"
        });
        remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
        assertArrayEquals(expected, files);
    }

    @Test
    void descendingSort_nullMatchingFileArray_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> remover.descendingSort(null, Instant.parse("2023-01-01T00:00:00Z")));
    }

    @Test
    void descendingSort_nullInstant_throwsNPE() {
        File[] files = toFiles(new String[]{"log-2023-01-01-01.txt"});
        assertThrows(NullPointerException.class,
                () -> remover.descendingSort(files, null));
    }

    @Test
    void descendingSort_nullElementInsideArray_throwsNPE() {
        File[] files = new File[]{
                new File("log-2023-01-01-01.txt"),
                null,
                new File("log-2023-01-01-02.txt")
        };
        assertThrows(NullPointerException.class,
                () -> remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z")));
    }

    @Test
    void descendingSort_nonNumericIndex_throwsNumberFormatException() {
        File[] files = toFiles(new String[]{"log-2023-01-01-abc.txt", "log-2023-01-01-01.txt"});
        assertThrows(NumberFormatException.class,
                () -> remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z")));
    }

    @Disabled("Cannot inject an invalid regex without altering visibility of createStemRegex")
    @Test
    void descendingSort_invalidRegex_throwsPatternSyntaxException() {
        fail("Test disabled – not implementable with current visibility.");
    }

    /**
     * Stub for compatibility – not used by the tests.
     */
    @SuppressWarnings("unused")
    private String createStemRegex(Instant now) {
        return fileNamePattern.toRegexForFixedDate(now);
    }
}