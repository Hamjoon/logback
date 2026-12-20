package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_sortFileArrayByName_Test {

    /**
     * Temporary directory used for creating real {@link File} objects.
     */
    private static Path tempDir;

    /**
     * Files that will be used in each test.
     */
    private File fileA;

    private File fileB;

    private File fileC;

    /**
     * Subclass of {@link File} whose {@code getName()} throws a {@link RuntimeException}.
     */
    private static class FaultyFile extends File {

        FaultyFile(String pathname) {
            super(pathname);
        }

        @Override
        public String getName() {
            throw new RuntimeException("Faulty getName()");
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Create a temporary directory that lives for the whole test suite.
        tempDir = Files.createTempDirectory("FileFilterUtilTest");
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create three files with distinct names. They do not need to contain data,
        // we only rely on the file name for sorting.
        fileA = Files.createFile(tempDir.resolve("alpha.txt")).toFile();
        fileB = Files.createFile(tempDir.resolve("beta.txt")).toFile();
        fileC = Files.createFile(tempDir.resolve("gamma.txt")).toFile();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Delete the files created for the test (ignore failures – they may have been removed already).
        if (fileA != null)
            fileA.delete();
        if (fileB != null)
            fileB.delete();
        if (fileC != null)
            fileC.delete();
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        // Recursively delete the temporary directory.
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir).sorted(// delete children before parents
            (p1, p2) -> p2.compareTo(p1)).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (Exception ignored) {
                }
            });
        }
    }

    /**
     * Helper that builds a {@code File[]} from an array of file‑name strings.
     */
    private static File[] files(String... names) {
        return Arrays.stream(names).map(File::new).toArray(File[]::new);
    }

    /**
     * Extracts the {@code getName()} values from a {@code File[]} for easy comparison.
     */
    private static List<String> names(File[] array) {
        return Arrays.stream(array).map(File::getName).toList();
    }

    private static Stream<Arguments> normalSortingProvider() {
        return Stream.of(// unsorted array
        Arguments.of(files("beta.txt", "alpha.txt", "gamma.txt"), List.of("alpha.txt", "beta.txt", "gamma.txt"), "Array with unsorted file names should be sorted lexicographically in ascending order."), // already sorted
        Arguments.of(files("alpha.txt", "beta.txt", "gamma.txt"), List.of("alpha.txt", "beta.txt", "gamma.txt"), "Array already sorted should remain unchanged after sorting."), // reverse‑ordered
        Arguments.of(files("gamma.txt", "beta.txt", "alpha.txt"), List.of("alpha.txt", "beta.txt", "gamma.txt"), "Reverse‑ordered array should be reordered to ascending lexical order."), // single element
        Arguments.of(files("alpha.txt"), List.of("alpha.txt"), "Single‑element array should stay unchanged and not cause errors."), // empty array
        Arguments.of(new File[0], List.of(), "Empty array should remain empty after sorting."), // case‑sensitive
        Arguments.of(files("Alpha.txt", "alpha.txt", "Beta.txt"), List.of("Alpha.txt", "Beta.txt", "alpha.txt"), "Lexicographic comparison is case‑sensitive; uppercase letters sort before lowercase."), // duplicate names
        Arguments.of(files("file.txt", "file.txt"), List.of("file.txt", "file.txt"), "Array containing duplicate file names should retain both entries."));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of(files(" _alpha.txt", "-beta.txt", ".gamma.txt", " space.txt"), List.of(" space.txt", "-beta.txt", ".gamma.txt", " _alpha.txt"), "Names start with space, dash, dot and underscore – sorted by Unicode code points."));
    }

    @Test
    void shouldSortFileArrayByNameInAscendingLexicographicOrder() {
        // GIVEN: an unsorted array of File objects.
        File[] unsorted = new File[] { fileC, fileA, fileB };
        // WHEN: the utility method is invoked.
        FileFilterUtil.sortFileArrayByName(unsorted);
        // THEN: the array is sorted by the file name (alpha.txt, beta.txt, gamma.txt).
        File[] expectedOrder = new File[] { fileA, fileB, fileC };
        assertArrayEquals(expectedOrder, unsorted, "The file array should be sorted alphabetically by file name");
    }

    @Test
    void shouldLeaveAlreadySortedArrayUnchanged() {
        // GIVEN: an already sorted array.
        File[] alreadySorted = new File[] { fileA, fileB, fileC };
        // Keep a copy for later comparison.
        File[] copyBefore = Arrays.copyOf(alreadySorted, alreadySorted.length);
        // WHEN: sorting is applied.
        FileFilterUtil.sortFileArrayByName(alreadySorted);
        // THEN: the array remains identical to the original ordering.
        assertArrayEquals(copyBefore, alreadySorted, "An already sorted array should remain unchanged after sorting");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenArrayIsNull() {
        // GIVEN: a null reference.
        File[] nullArray = null;
        // WHEN / THEN: Arrays.sort (used inside the method) throws NPE.
        assertThrows(NullPointerException.class, () -> FileFilterUtil.sortFileArrayByName(nullArray), "Passing a null array should result in NullPointerException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("normalSortingProvider")
    void shouldSortVariousNormalArrays(File[] input, List<String> expectedNames, String description) {
        FileFilterUtil.sortFileArrayByName(input);
        assertEquals(expectedNames, names(input), description);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenArrayContainsNullElement() {
        File[] arrayWithNull = new File[] { null, new File("alpha.txt") };
        assertThrows(NullPointerException.class, () -> FileFilterUtil.sortFileArrayByName(arrayWithNull), "Array containing a null element should cause NullPointerException");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenFileHasNullPathname() {
        // new File((String) null) throws NPE at construction, so we need to catch it earlier.
        assertThrows(NullPointerException.class, () -> {
            File bad = new File((String) null);
            File[] arr = new File[] { bad, new File("alpha.txt") };
            FileFilterUtil.sortFileArrayByName(arr);
        }, "File constructed with a null pathname should cause NullPointerException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("specialCharactersProvider")
    void shouldSortNamesWithSpecialLeadingCharacters(File[] input, List<String> expected, String description) {
        FileFilterUtil.sortFileArrayByName(input);
        assertEquals(expected, names(input), description);
    }

    @Test
    void shouldSortNumericPartsLexicographically() {
        File[] input = files("file10.txt", "file2.txt", "file1.txt");
        List<String> expected = List.of("file1.txt", "file10.txt", "file2.txt");
        FileFilterUtil.sortFileArrayByName(input);
        assertEquals(expected, names(input), "Numeric parts are compared lexicographically, not numerically");
    }

    @Test
    void shouldSortUnicodeFileNamesAccordingToCodePoints() {
        File[] input = files("éclair.txt", "apple.txt", "Ångström.txt");
        List<String> expected = List.of("apple.txt", "Ångström.txt", "éclair.txt");
        FileFilterUtil.sortFileArrayByName(input);
        assertEquals(expected, names(input), "Sorting uses Unicode code points; lower‑case 'a' (97) comes before 'Å' (197) and 'é' (233)");
    }

    @Test
    void shouldPlaceEmptyFileNameBeforeNonEmpty() {
        File[] input = new File[] { new File(""), new File("a.txt") };
        List<String> expected = List.of("", "a.txt");
        FileFilterUtil.sortFileArrayByName(input);
        assertEquals(expected, names(input), "Empty pathname yields empty name and sorts before any non‑empty name");
    }

    @Test
    void shouldSortNamesWithLeadingSpaceBeforeSameNameWithoutSpace() {
        File[] input = files(" a.txt", "a.txt");
        List<String> expected = List.of(" a.txt", "a.txt");
        FileFilterUtil.sortFileArrayByName(input);
        assertEquals(expected, names(input), "A leading space (code point 32) sorts before the same name without a space");
    }

    @Test
    void shouldSortDirectoryAndFileNamesTogether() {
        File[] input = files("dir", "file.txt");
        List<String> expected = List.of("dir", "file.txt");
        FileFilterUtil.sortFileArrayByName(input);
        assertEquals(expected, names(input), "getName() works for both directories and regular files; lexical ordering treats \"dir\" as a normal string");
    }

    @Test
    void shouldPreserveOrderForEqualNamesFromDifferentPaths() {
        File file1 = new File("/tmp/sub1/common.txt");
        File file2 = new File("/tmp/sub2/common.txt");
        File[] input = new File[] { file1, file2 };
        List<String> expected = List.of("common.txt", "common.txt");
        FileFilterUtil.sortFileArrayByName(input);
        // Both names are equal; we only check that both are present and order unchanged.
        assertArrayEquals(new File[] { file1, file2 }, input, "Stable sort should keep original order when comparator returns 0");
        assertEquals(expected, names(input));
    }

    @Test
    void shouldHandleExtremelyLongFileNames() {
        String a1000 = "a".repeat(1000);
        String b1000 = "b".repeat(1000);
        File[] input = new File[] { new File(a1000), new File(b1000) };
        List<String> expected = List.of(a1000, b1000);
        FileFilterUtil.sortFileArrayByName(input);
        assertEquals(expected, names(input), "Extremely long file names are compared character by character");
    }

    @Test
    void shouldPropagateRuntimeExceptionFromFaultyFileImplementation() {
        File normal = new File("normal.txt");
        File faulty = new FaultyFile("faulty.txt");
        File[] input = new File[] { normal, faulty };
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> FileFilterUtil.sortFileArrayByName(input), "Exception from a File subclass should propagate");
        assertEquals("Faulty getName()", thrown.getMessage());
    }
}
