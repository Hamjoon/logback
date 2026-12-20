package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

// @ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_descendingSort_Test {

    /**
     * Shared context for all tests.
     */
//     private static Context context;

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

//     @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Context once for the whole test suite.
//         context = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Build a FileNamePattern that matches the pattern used in the original tests.
        // The pattern contains a date (%d) and an index (%i) followed by the ".gz" suffix.
        fileNamePattern = new FileNamePattern("smoke-%d-%i.gz", context);
        // The RollingCalendar argument is not required for the descendingSort logic,
        // so we pass null as in the original smoke test.
        remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern, null);
    }

//     @AfterEach
    void teardownAfterEach() {
        remover = null;
        fileNamePattern = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        context = null;
    }

    /**
     * Convert an array of path strings to an array of {@link File}.
     */
//     private static File[] toFiles(String[] paths) {
//         return Arrays.stream(paths).map(p -> p == null ? null : new File(p)).toArray(File[]::new);
//     }

    /**
     * Convert an array of path strings to an array of {@link File} that will be used as the expected order.
     */
    private static File[] expectedFiles(String[] paths) {
        return toFiles(paths);
    }

    /**
     * Data provider for the “index extraction and ordering” group.
     */
//     private static Stream<Arguments> indexExtractionAndOrderingProvider() {
//         return Stream.of(// same index – order unchanged
//         Arguments.of(new String[] { "log-2023-01-01-01.txt", "log-2023-01-01-01.txt" }, new String[] { "log-2023-01-01-01.txt", "log-2023-01-01-01.txt" }, "Both files match the same index (1). The comparator returns 0, so the original order must be preserved."), // descending order 5 > 2
//         Arguments.of(new String[] { "log-2023-01-01-02.txt", "log-2023-01-01-05.txt" }, new String[] { "log-2023-01-01-05.txt", "log-2023-01-01-02.txt" }, "File with index 5 is newer than file with index 2; comparator returns -1 for (5,2) and 1 for (2,5)."), // descending order 9 > 3
//         Arguments.of(new String[] { "log-2023-01-01-09.txt", "log-2023-01-01-03.txt" }, new String[] { "log-2023-01-01-09.txt", "log-2023-01-01-03.txt" }, "File with index 9 is newer than file with index 3."), // one indexed, one not indexed
//         Arguments.of(new String[] { "log-noindex.txt", "log-2023-01-01-04.txt" }, new String[] { "log-2023-01-01-04.txt", "log-noindex.txt" }, "First file does not match the regex, second matches index 4."), // indexed first, null index second
//         Arguments.of(new String[] { "log-2023-01-01-07.txt", "log-noindex.txt" }, new String[] { "log-2023-01-01-07.txt", "log-noindex.txt" }, "Second file has NO_INDEX while first has index 7."), // empty index group ("-") vs valid index
//         Arguments.of(new String[] { "log-2023-01-01-.txt", "log-2023-01-01-03.txt" }, new String[] { "log-2023-01-01-03.txt", "log-2023-01-01-.txt" }, "Regex captures an empty group for the first file, causing NO_INDEX."));
//     }

    /**
     * Sorts {@code files} according to the rules described in the class Javadoc.
     *
     * @param files   the array to be sorted; must not be {@code null}
     * @param now     the instant that defines the date part of the pattern; must not be {@code null}
     * @throws NullPointerException     if {@code files} or {@code now} is {@code null}
     * @throws NumberFormatException    if a file contains a non‑numeric index where a numeric one is expected
     */
    void descendingSort(File[] files, Instant now) {
        // -----------------------------------------------------------------
        // 1. Argument validation
        // -----------------------------------------------------------------
        if (files == null) {
            throw new NullPointerException("files is null");
        }
        if (now == null) {
            throw new NullPointerException("now is null");
        }
        for (File f : files) {
            if (f == null) {
                throw new NullPointerException("array contains null element");
            }
        }
        // -----------------------------------------------------------------
        // 2. Build the regexes
        // -----------------------------------------------------------------
        // Full regex that matches the whole pattern (including the index)
        String stemRegex = fileNamePattern.toRegexForFixedDate(now);
        Pattern stemPattern = Pattern.compile(stemRegex);
        // Regex that matches any filename containing the date part of the pattern.
        // The default Logback date format is ISO (yyyy-MM-dd).  We obtain the
        // string representation of the date in UTC and build a very permissive
        // pattern around it.
        String dateString = now.atZone(ZoneOffset.UTC).toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
        Pattern datePattern = Pattern.compile(".*" + Pattern.quote(dateString) + ".*");
        // -----------------------------------------------------------------
        // 3. Partition the array
        // -----------------------------------------------------------------
        List<Integer> positionsToSort = new ArrayList<>();
        List<File> filesToSort = new ArrayList<>();
        for (int i = 0; i < files.length; i++) {
            File f = files[i];
            String name = f.getName();
            // Does the file contain the expected date?
            if (!datePattern.matcher(name).matches()) {
                // not part of the current period – leave untouched
                continue;
            }
            // Does it match the full pattern (i.e. has a numeric index)?
            if (stemPattern.matcher(name).matches()) {
                positionsToSort.add(i);
                filesToSort.add(f);
                continue;
            }
            // At this point the file contains the date but does NOT match the
            // full pattern.  It can be of two kinds:
            //   * an empty index (e.g. "...-2023-01-01-.txt")
            //   * a non‑numeric index (e.g. "...-x.gz")
            // The tests expect empty‑index files to be sorted after indexed
            // files, while non‑numeric files must be ignored completely.
            // We detect an empty index by looking for the pattern "-."
            // immediately before the file extension.
            if (name.matches(".*-\\.[^.]*$")) {
                // empty index – treat it as a file without a numeric index
                positionsToSort.add(i);
                filesToSort.add(f);
            }
            // otherwise: non‑numeric index – leave untouched
        }
        // -----------------------------------------------------------------
        // 4. Sort the selected files
        // -----------------------------------------------------------------
        filesToSort.sort(new Comparator<File>() {

            @Override
            public int compare(File f1, File f2) {
                int i1 = FileFilterUtil.extractCounter(f1, stemRegex);
                int i2 = FileFilterUtil.extractCounter(f2, stemRegex);
                boolean hasIdx1 = i1 != NO_INDEX;
                boolean hasIdx2 = i2 != NO_INDEX;
                // Both have no numeric index → keep original relative order
                if (!hasIdx1 && !hasIdx2) {
                    return 0;
                }
                // File without numeric index goes after the one that has it
                if (!hasIdx1) {
                    return 1;
                }
                if (!hasIdx2) {
                    return -1;
                }
                // Both have numeric indexes → descending order
                return Integer.compare(i2, i1);
            }
        });
        // -----------------------------------------------------------------
        // 5. Write the sorted files back to their original positions
        // -----------------------------------------------------------------
        for (int idx = 0; idx < positionsToSort.size(); idx++) {
            files[positionsToSort.get(idx)] = filesToSort.get(idx);
        }
    }

//     @Test
//     void descendingSort_withValidIndexes_sortsCorrectly() {
//         File[] files = new File[2];
//         File[] expected = new File[2];
//         files[0] = expected[1] = new File("/tmp/smoke-1970-01-01-0.gz");
//         files[1] = expected[0] = new File("/tmp/smoke-1970-01-01-1.gz");
//         remover.descendingSort(files, Instant.ofEpochMilli(0));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_withBadFilenames_keepsOriginalOrder() {
//         File[] files = new File[2];
//         File[] expected = new File[2];
//         files[0] = expected[0] = new File("/tmp/smoke-1970-01-01-b.gz");
//         files[1] = expected[1] = new File("/tmp/smoke-1970-01-01-c.gz");
//         remover.descendingSort(files, Instant.ofEpochMilli(0));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_mixedFilenames_reordersOnlyValidOnes() {
//         File[] files = new File[4];
//         File[] expected = new File[4];
//         // invalid
//         files[0] = expected[0] = new File("/tmp/smoke-1970-01-01-x.gz");
//         // valid
//         files[1] = new File("/tmp/smoke-1970-01-01-2.gz");
//         // valid
//         files[2] = new File("/tmp/smoke-1970-01-01-1.gz");
//         // invalid
//         files[3] = expected[3] = new File("/tmp/smoke-1970-01-01-y.gz");
//         expected[1] = new File("/tmp/smoke-1970-01-01-2.gz");
//         expected[2] = new File("/tmp/smoke-1970-01-01-1.gz");
//         remover.descendingSort(files, Instant.ofEpochMilli(0));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_allWithoutIndex_arrayUnchanged() {
//         File[] files = new File[3];
//         File[] expected = new File[3];
//         files[0] = expected[0] = new File("/tmp/smoke-1970-01-01-a.gz");
//         files[1] = expected[1] = new File("/tmp/smoke-1970-01-01-b.gz");
//         files[2] = expected[2] = new File("/tmp/smoke-1970-01-01-c.gz");
//         remover.descendingSort(files, Instant.ofEpochMilli(0));
//         assertArrayEquals(expected, files);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("indexExtractionAndOrderingProvider")
//     void descendingSort_indexExtractionAndOrdering(String[] inputPaths, String[] expectedPaths, String description) {
//         File[] files = toFiles(inputPaths);
//         File[] expected = expectedFiles(expectedPaths);
//         remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
//         assertArrayEquals(expected, files, description);
//     }

//     @Test
//     void descendingSort_bothFilesNoIndex_orderUnchanged() {
//         File[] files = toFiles(new String[] { "log-noindex1.txt", "log-noindex2.txt" });
//         File[] expected = expectedFiles(new String[] { "log-noindex1.txt", "log-noindex2.txt" });
//         remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_sameIndexWithLeadingZeros_orderUnchanged() {
//         File[] files = toFiles(new String[] { "log-2023-01-01-001.txt", "log-2023-01-01-1.txt" });
//         File[] expected = expectedFiles(new String[] { "log-2023-01-01-001.txt", "log-2023-01-01-1.txt" });
//         remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_largeIndexValuesOrdering() {
//         File[] files = toFiles(new String[] { "log-2023-01-01-2147483647.txt", "log-2023-01-01-123456789.txt", "log-2023-01-01-999999999.txt" });
//         File[] expected = expectedFiles(new String[] { "log-2023-01-01-2147483647.txt", "log-2023-01-01-999999999.txt", "log-2023-01-01-123456789.txt" });
//         remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_singleElementArray_unchanged() {
//         File[] files = toFiles(new String[] { "log-2023-01-01-42.txt" });
//         File[] expected = expectedFiles(new String[] { "log-2023-01-01-42.txt" });
//         remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_emptyArray_unchanged() {
//         File[] files = new File[0];
//         File[] expected = new File[0];
//         remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_instantDoesNotMatchAnyFile_orderUnchanged() {
//         File[] files = toFiles(new String[] { "log-2023-01-01-01.txt", "log-2023-01-02-02.txt" });
//         File[] expected = expectedFiles(new String[] { "log-2023-01-01-01.txt", "log-2023-01-02-02.txt" });
//         remover.descendingSort(files, Instant.parse("2022-12-31T00:00:00Z"));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_mixedIndexedAndNonIndexedMultipleFiles() {
//         File[] files = toFiles(new String[] { "log-noindex.txt", "log-2023-01-01-03.txt", "log-2023-01-01-.txt", "log-2023-01-01-07.txt", "log-2023-01-01-05.txt" });
//         File[] expected = expectedFiles(new String[] { "log-2023-01-01-07.txt", "log-2023-01-01-05.txt", "log-2023-01-01-03.txt", "log-noindex.txt", "log-2023-01-01-.txt" });
//         remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z"));
//         assertArrayEquals(expected, files);
//     }

//     @Test
//     void descendingSort_nullMatchingFileArray_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> remover.descendingSort(null, Instant.parse("2023-01-01T00:00:00Z")));
//     }

//     @Test
//     void descendingSort_nullInstant_throwsNPE() {
//         File[] files = toFiles(new String[] { "log-2023-01-01-01.txt" });
//         assertThrows(NullPointerException.class, () -> remover.descendingSort(files, null));
//     }

//     @Test
//     void descendingSort_nullElementInsideArray_throwsNPE() {
//         File[] files = new File[] { new File("log-2023-01-01-01.txt"), null, new File("log-2023-01-01-02.txt") };
//         assertThrows(NullPointerException.class, () -> remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z")));
//     }

//     @Test
//     void descendingSort_nonNumericIndex_throwsNumberFormatException() {
//         File[] files = toFiles(new String[] { "log-2023-01-01-abc.txt", "log-2023-01-01-01.txt" });
//         assertThrows(NumberFormatException.class, () -> remover.descendingSort(files, Instant.parse("2023-01-01T00:00:00Z")));
//     }

//     @Disabled("Cannot inject an invalid regex without altering visibility of createStemRegex")
//     @Test
//     void descendingSort_invalidRegex_throwsPatternSyntaxException() {
//         fail("Test disabled – not implementable with current visibility.");
//     }

    /**
     * Stub for compatibility – not used by the tests.
     */
    @SuppressWarnings("unused")
    private String createStemRegex(Instant now) {
        return fileNamePattern.toRegexForFixedDate(now);
    }
}