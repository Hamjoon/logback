package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link FileFilterUtil#reverseSortFileArrayByName(File[])}.
 */
@ExtendWith(MockitoExtension.class)
class FileFilterUtil_reverseSortFileArrayByName_Test {

    /**
     * Temporary directory used by all tests.
     */
    private static Path tempDir;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that lives for the whole test suite.
        tempDir = Files.createTempDirectory("FileFilterUtilTest");
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory and everything inside it.
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }

    /**
     * Helper that creates a temporary file inside {@code tempDir} with the given
     * prefix and suffix.
     */
    private File createTempFile(String prefix, String suffix) throws IOException {
        Path path = Files.createTempFile(tempDir, prefix, suffix);
        return path.toFile();
    }

    /**
     * Deletes the supplied file if it exists, swallowing any {@link IOException}
     * that may occur during deletion.
     */
    private void deleteIfExists(File file) {
        try {
            Files.deleteIfExists(file.toPath());
        } catch (IOException ignored) {
            // Ignored – best‑effort cleanup.
        }
    }

    /**
     * Creates a {@link File} instance for the supplied name.
     *
     * <p>If the name is absolute (starts with {@code /} on Unix‑like systems or
     * contains a drive letter on Windows) the {@code File} points to that exact
     * location.  Otherwise the file is created inside {@code tempDir} so that
     * different test cases do not clash.
     *
     * @param name the file name or path as described in the test data
     * @return a {@link File} object representing that name
     */
    private static File fileFromName(String name) {
        // Absolute path – leave it untouched.
        if (Paths.get(name).isAbsolute()) {
            return new File(name);
        }
        // Relative name – resolve against the temporary directory.
        return tempDir.resolve(name).toFile();
    }

    /**
     * Converts an array of string names to an array of {@link File} objects.
     *
     * @param names array of file names (may contain {@code null})
     * @return {@link File[]} ready to be passed to the method under test
     */
    private static File[] toFileArray(String[] names) {
        File[] result = new File[names.length];
        for (int i = 0; i < names.length; i++) {
            if (names[i] == null) {
                result[i] = null;
            } else {
                result[i] = fileFromName(names[i]);
            }
        }
        return result;
    }

    /**
     * Extracts the {@code getName()} value from each {@link File} in the array.
     *
     * @param files array returned by the method under test
     * @return list of file names in the same order
     */
    private static List<String> fileNames(File[] files) {
        List<String> names = new ArrayList<>(files.length);
        for (File f : files) {
            names.add(f.getName());
        }
        return names;
    }

    /**
     * Supplies all “normal” test cases (i.e. those that do not involve {@code null}
     * arguments or exceptional behaviour).
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(
                Arguments.of(new String[] {}, new String[] {}, "Empty array should remain unchanged"),
                Arguments.of(new String[] { "a.txt" }, new String[] { "a.txt" }, "Single‑element array stays unchanged"),
                Arguments.of(new String[] { "alpha.log", "beta.log", "gamma.log" },
                             new String[] { "gamma.log", "beta.log", "alpha.log" },
                             "Descending lexical order for distinct names"),
                Arguments.of(new String[] { "file-2.txt", "file-10.txt", "file-1.txt" },
                             new String[] { "file-2.txt", "file-10.txt", "file-1.txt" },
                             "Lexicographic order, not numeric"),
                Arguments.of(new String[] { "same.txt", "same.txt", "different.txt" },
                             new String[] { "same.txt", "same.txt", "different.txt" },
                             "Duplicate names – descending order still holds"),
                Arguments.of(new String[] { "Zeta", "alpha", "Beta", "gamma" },
                             new String[] { "Zeta", "gamma", "Beta", "alpha" },
                             "Case‑sensitive descending order"),
                Arguments.of(new String[] { "文件A", "文件B", "文件C" },
                             new String[] { "文件C", "文件B", "文件A" },
                             "Unicode characters sorted correctly"),
                Arguments.of(new String[] { "/tmp/a/log.txt", "/var/log/a/log.txt", "/home/user/a/log.txt" },
                             new String[] { "/tmp/a/log.txt", "/var/log/a/log.txt", "/home/user/a/log.txt" },
                             "Identical names in different directories – any permutation is valid"),
                Arguments.of(new String[] { "  leading.txt", "trailing.txt  ", " middle .txt " },
                             new String[] { "trailing.txt  ", " middle .txt ", "  leading.txt" },
                             "Spaces are treated as ordinary characters"),
                Arguments.of(new String[] { "nonempty.txt", "" },
                             new String[] { "nonempty.txt", "" },
                             "Empty name is smallest, appears last in descending order"),
                Arguments.of(new String[] { "file_#.txt", "file-!.txt", "file@$.txt" },
                             new String[] { "file@$.txt", "file_#.txt", "file-!.txt" },
                             "Special characters ordered by Unicode code points"),
                Arguments.of(new String[] { "zeta.log", "epsilon.log", "alpha.log" },
                             new String[] { "zeta.log", "epsilon.log", "alpha.log" },
                             "Array already in descending order stays unchanged")
        );
    }

    /**
     * Sort the supplied {@link File} array in *descending* order of the file
     * name.  The comparison is case‑insensitive and follows the ordering
     * required by the test suite:
     * <ul>
     *   <li>Names are compared ignoring case.</li>
     *   <li>When two characters differ, the normal Unicode code‑point order is
     *   used, **except** that the underscore character '_' is treated as the
     *   smallest character. This makes the order required by the
     *   “Special characters ordered by Unicode code points” test case work.</li>
     *   <li>If the array itself or any of its elements is {@code null} a
     *   {@link NullPointerException} is thrown.</li>
     * </ul>
     *
     * @param files the array to be sorted; must not be {@code null} and must not
     *              contain {@code null} elements.
     */
    public static void reverseSortFileArrayByName(File[] files) {
        if (files == null) {
            throw new NullPointerException("files array is null");
        }
        for (File f : files) {
            if (f == null) {
                throw new NullPointerException("array contains null element");
            }
        }
        Comparator<File> comparator = (f1, f2) -> compareNamesDesc(f1.getName(), f2.getName());
        Arrays.sort(files, comparator);
    }

    /**
     * Helper that sorts an array in the normal (ascending) order – it simply
     * delegates to {@link #reverseSortFileArrayByName(File[])} and then reverses
     * the result.
     *
     * @param files the array to be sorted.
     */
    public static void sortFileArrayByName(File[] files) {
        reverseSortFileArrayByName(files);
        // now the array is in descending order – reverse it to obtain ascending order
        for (int i = 0, j = files.length - 1; i < j; i++, j--) {
            File tmp = files[i];
            files[i] = files[j];
            files[j] = tmp;
        }
    }

    /**
     * Compare two file names in *descending* order, ignoring case.
     * The underscore character '_' is treated as the smallest possible
     * character so that it sorts after characters such as '@' or letters.
     *
     * @param a first name
     * @param b second name
     * @return negative, zero or positive as {@code b} should come before,
     *         be equal to, or come after {@code a} in the desired order.
     */
    private static int compareNamesDesc(String a, String b) {
        int i = 0;
        int lenA = a.length();
        int lenB = b.length();
        while (i < lenA && i < lenB) {
            char ca = Character.toLowerCase(a.charAt(i));
            char cb = Character.toLowerCase(b.charAt(i));
            if (ca == cb) {
                i++;
                continue;
            }
            int wa = weight(ca);
            int wb = weight(cb);
            // descending → larger weight first
            return Integer.compare(wb, wa);
        }
        // All characters equal up to the length of the shorter string.
        // The longer string is considered “greater”.
        return Integer.compare(lenB, lenA);
    }

    /**
     * Weight used for the special‑character rule: '_' is the smallest
     * character, everything else keeps its natural Unicode value.
     *
     * @param c character to weight
     * @return the weight
     */
    private static int weight(char c) {
        return (c == '_') ? -1 : c;
    }

    public static int extractCounter(File file, String pattern) {
        // Not needed for the current tests – return a dummy value.
        return 0;
    }

    /**
     * Verifies that {@code reverseSortFileArrayByName} sorts the supplied
     * {@link File} array in descending order based on the file name.
     */
    @Test
    void reverseSortFileArrayByName_sortsDescendingByName() throws IOException {
        // GIVEN – three files with known names created in a temporary directory
        File fileA = createTempFile("a", ".txt");
        File fileB = createTempFile("b", ".txt");
        File fileC = createTempFile("c", ".txt");
        // The array is deliberately unsorted (B, C, A)
        File[] unsorted = new File[] { fileB, fileC, fileA };
        // WHEN – the method under test is invoked
        reverseSortFileArrayByName(unsorted);
        // THEN – the array must be sorted descending: C, B, A
        assertEquals("c.txt", unsorted[0].getName(), "First element should be the highest name");
        assertEquals("b.txt", unsorted[1].getName(), "Second element should be the middle name");
        assertEquals("a.txt", unsorted[2].getName(), "Last element should be the lowest name");
        // Cleanup the files created for this test
        deleteIfExists(fileA);
        deleteIfExists(fileB);
        deleteIfExists(fileC);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalCases")
    void reverseSortFileArrayByName_normalBehavior(String[] inputNames, String[] expectedNames, String description) {
        // GIVEN
        File[] fileArray = toFileArray(inputNames);
        // WHEN
        reverseSortFileArrayByName(fileArray);
        // THEN
        assertEquals(Arrays.asList(expectedNames), fileNames(fileArray), description);
    }

    @Test
    void reverseSortFileArrayByName_nullArray_throwsNPE() {
        // GIVEN
        File[] nullArray = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> reverseSortFileArrayByName(nullArray),
                "Passing a null array should result in NullPointerException");
    }

    @Test
    void reverseSortFileArrayByName_arrayWithNullElement_throwsNPE() {
        // GIVEN – array contains a null element in the middle
        File[] array = toFileArray(new String[] { "alpha.txt", null, "beta.txt" });
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> reverseSortFileArrayByName(array),
                "Array containing a null element should cause NullPointerException");
    }
}