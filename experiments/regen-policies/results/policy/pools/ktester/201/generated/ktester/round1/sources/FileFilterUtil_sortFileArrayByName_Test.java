package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.Files;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_sortFileArrayByName_Test {

    /**
     * Temporary directory provided by JUnit 5.
     */
    @TempDir
    Path tempDir;

    /**
     * Supplies the two cases for the {@code emptyAndSingleElement} group.
     */
    private static Stream<Arguments> emptyAndSingleElementProvider() throws IOException {
        // Empty array case
        File[] empty = new File[0];
        String[] emptyExpected = new String[0];
        // Single‑element case – we need a real file on disk.
        Path singlePath = Files.createTempFile("only", ".txt");
        File singleFile = singlePath.toFile();
        File[] singleArray = new File[] { singleFile };
        String[] singleExpected = new String[] { singleFile.getName() };
        return Stream.of(Arguments.of(empty, emptyExpected), Arguments.of(singleArray, singleExpected));
    }

    /**
     * Verifies that {@code sortFileArrayByName} orders the files
     * lexicographically by their {@link File#getName()} values.
     */
    @Test
    void sortFileArrayByName_sortsFilesAlphabetically() throws IOException {
        // GIVEN – three files with out‑of‑order names.
        File fileB = Files.createFile(tempDir.resolve("b.txt")).toFile();
        File fileA = Files.createFile(tempDir.resolve("a.txt")).toFile();
        File fileC = Files.createFile(tempDir.resolve("c.txt")).toFile();
        // The array is intentionally unsorted.
        File[] unsorted = new File[] { fileB, fileC, fileA };
        // WHEN – the method under test is invoked.
        FileFilterUtil.sortFileArrayByName(unsorted);
        // THEN – the array should be sorted by name: a.txt, b.txt, c.txt.
        String[] expectedOrder = { "a.txt", "b.txt", "c.txt" };
        String[] actualOrder = Arrays.stream(unsorted).map(File::getName).toArray(String[]::new);
        assertArrayEquals(expectedOrder, actualOrder, "Files should be sorted alphabetically by name");
    }

    /**
     * Edge case: an empty array should remain empty and not throw.
     */
    @Test
    void sortFileArrayByName_emptyArray_noException() {
        // GIVEN
        File[] empty = new File[0];
        // WHEN / THEN – should not throw and remain empty.
        assertDoesNotThrow(() -> FileFilterUtil.sortFileArrayByName(empty));
        assertEquals(0, empty.length);
    }

    /**
     * Edge case: an array containing a single element should stay unchanged.
     */
    @Test
    void sortFileArrayByName_singleElementArray_unchanged() throws IOException {
        // GIVEN
        File single = Files.createFile(tempDir.resolve("only.txt")).toFile();
        File[] singleArray = new File[] { single };
        // WHEN
        FileFilterUtil.sortFileArrayByName(singleArray);
        // THEN
        assertEquals(1, singleArray.length);
        assertSame(single, singleArray[0], "Single element array must remain unchanged");
    }

    /**
     * Parameterized test that verifies the method correctly handles an empty array
     * and a single‑element array.
     *
     * @param fileArray the input array (may be empty or contain one file)
     * @param expectedNames the expected order of file names after sorting
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptyAndSingleElementProvider")
    void sortFileArrayByName_emptyAndSingleElement(File[] fileArray, String[] expectedNames) {
        // WHEN
        assertDoesNotThrow(() -> FileFilterUtil.sortFileArrayByName(fileArray));
        // THEN – the array length must stay the same and the names must match expectations.
        assertEquals(expectedNames.length, fileArray.length, "Array length should remain unchanged");
        String[] actualNames = Arrays.stream(fileArray).map(File::getName).toArray(String[]::new);
        assertArrayEquals(expectedNames, actualNames, "File names after sorting do not match expected order");
    }

    @Test
    void sortFileArrayByName_multipleElements_sortedAlphabetically() throws IOException {
        // GIVEN – three files with unsorted names.
        File fileZ = Files.createFile(tempDir.resolve("zeta.log")).toFile();
        File fileA = Files.createFile(tempDir.resolve("alpha.log")).toFile();
        File fileM = Files.createFile(tempDir.resolve("middle.log")).toFile();
        File[] unsorted = new File[] { fileZ, fileM, fileA };
        // WHEN
        FileFilterUtil.sortFileArrayByName(unsorted);
        // THEN – expect alphabetical order.
        String[] expected = { "alpha.log", "middle.log", "zeta.log" };
        String[] actual = Arrays.stream(unsorted).map(File::getName).toArray(String[]::new);
        assertArrayEquals(expected, actual, "Files should be sorted lexicographically by name");
    }

    @Test
    void sortFileArrayByName_caseSensitivity_respectsStringCompareTo() throws IOException {
        // GIVEN – mix of upper‑case and lower‑case file names.
        File fileBeta = Files.createFile(tempDir.resolve("beta.log")).toFile();
        File fileAlphaUpper = Files.createFile(tempDir.resolve("Alpha.log")).toFile();
        File fileAlphaLower = Files.createFile(tempDir.resolve("alpha.log")).toFile();
        File[] unsorted = new File[] { fileBeta, fileAlphaUpper, fileAlphaLower };
        // WHEN
        FileFilterUtil.sortFileArrayByName(unsorted);
        // THEN – String.compareTo is case‑sensitive, so capital “A” precedes lower‑case “a”.
        String[] expected = { "Alpha.log", "alpha.log", "beta.log" };
        String[] actual = Arrays.stream(unsorted).map(File::getName).toArray(String[]::new);
        assertArrayEquals(expected, actual, "Sorting must be case‑sensitive (uppercase before lowercase)");
    }

    @Test
    void sortFileArrayByName_duplicateNames_adjacentAfterSort() throws IOException {
        // GIVEN – two files share the same name.
        File dup1 = Files.createFile(tempDir.resolve("dup.txt")).toFile();
        File unique = Files.createFile(tempDir.resolve("unique.txt")).toFile();
        // second duplicate
        File dup2 = Files.createFile(tempDir.resolve("dup.txt")).toFile();
        File[] unsorted = new File[] { dup1, unique, dup2 };
        // WHEN
        FileFilterUtil.sortFileArrayByName(unsorted);
        // THEN – the two “dup.txt” entries must be adjacent.
        String[] names = Arrays.stream(unsorted).map(File::getName).toArray(String[]::new);
        // Verify that the first two entries are both "dup.txt" (order of dup1/dup2 not important)
        assertEquals("dup.txt", names[0], "First element should be a duplicate");
        assertEquals("dup.txt", names[1], "Second element should be the other duplicate");
        // The remaining element must be the unique file.
        assertEquals("unique.txt", names[2], "Unique file should appear after duplicates");
    }

    @Test
    void sortFileArrayByName_nullArray_throwsNullPointerException() {
        // GIVEN a null reference for the array
        File[] nullArray = null;
        // WHEN / THEN – Arrays.sort will throw NPE.
        assertThrows(NullPointerException.class, () -> FileFilterUtil.sortFileArrayByName(nullArray), "Passing a null array should result in NullPointerException");
    }

    @Test
    void sortFileArrayByName_arrayContainingNullElement_throwsNullPointerException() throws IOException {
        // GIVEN – an array that contains a null element among valid files.
        File valid1 = Files.createFile(tempDir.resolve("valid.txt")).toFile();
        File valid2 = Files.createFile(tempDir.resolve("another.txt")).toFile();
        File[] arrayWithNull = new File[] { valid1, null, valid2 };
        // WHEN / THEN – comparator receives null and throws NPE.
        assertThrows(NullPointerException.class, () -> FileFilterUtil.sortFileArrayByName(arrayWithNull), "Array containing null element should cause NullPointerException");
    }
}