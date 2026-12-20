package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Files;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_reverseSortFileArrayByName_Test {

    /**
     * Helper that creates an empty file in the supplied temporary directory.
     */
    private static File createFile(Path dir, String name) throws IOException {
        Path filePath = dir.resolve(name);
        // create the file on disk so that File#getName() works as expected
        Files.createFile(filePath);
        return filePath.toFile();
    }

    /**
     * Provides the data for {@link #shouldReverseSortFileArrayByName(Path, String[], String[])}.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>String[] inputNames – the file names that should be placed in the array
     *   <li>String[] expectedOrder – the expected order after reverse sorting
     * </ul>
     */
    private static Stream<Arguments> fileArrayProvider() {
        return Stream.of(// typical case – three distinct names
        Arguments.of(new String[] { "log-2023-01-01.txt", "log-2023-01-03.txt", "log-2023-01-02.txt" }, new String[] { "log-2023-01-03.txt", "log-2023-01-02.txt", "log-2023-01-01.txt" }), // empty array
        Arguments.of(new String[] {}, new String[] {}), // single element
        Arguments.of(new String[] { "log-2023-04-01.txt" }, new String[] { "log-2023-04-01.txt" }), // duplicate names – same File instance appears twice
        Arguments.of(new String[] { "log-2023-05-01.txt", "log-2023-05-01.txt", "log-2023-04-30.txt" }, new String[] { "log-2023-05-01.txt", "log-2023-05-01.txt", "log-2023-04-30.txt" }), // case sensitivity – lower‑case letters have higher Unicode values,
        // therefore appear first in reverse order
        Arguments.of(new String[] { "Log-2023-06-01.txt", "log-2023-06-01.txt", "ALog-2023-06-01.txt" }, new String[] { "log-2023-06-01.txt", "Log-2023-06-01.txt", "ALog-2023-06-01.txt" }), // already reverse‑sorted input
        Arguments.of(new String[] { "zeta.log", "beta.log", "alpha.log" }, new String[] { "zeta.log", "beta.log", "alpha.log" }), // ascending order input – should become descending
        Arguments.of(new String[] { "a.txt", "b.txt", "c.txt" }, new String[] { "c.txt", "b.txt", "a.txt" }));
    }

    /**
     * Helper that creates {@code File} objects for the supplied names.
     * <p>
     * For {@code null} entries the array will contain a {@code null} element.
     * For duplicate names the same {@code File} instance is reused – this mimics
     * two array slots referencing the same underlying file, which is sufficient
     * to test how the comparator handles equal keys.
     * </p>
     */
    private static File[] buildFileArray(Path dir, String[] names) throws IOException {
        File[] array = new File[names.length];
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            if (name == null) {
                array[i] = null;
                continue;
            }
            // If we already created a file with this name, reuse the same instance.
            // This supports the "duplicate names" test case.
            File existing = findExistingFile(array, name);
            if (existing != null) {
                array[i] = existing;
                continue;
            }
            Path filePath = dir.resolve(name);
            Files.createFile(filePath);
            array[i] = filePath.toFile();
        }
        return array;
    }

    private static File findExistingFile(File[] array, String name) {
        for (File f : array) {
            if (f != null && f.getName().equals(name)) {
                return f;
            }
        }
        return null;
    }

    /**
     * Verify that the array of files is sorted in reverse alphabetical order
     * based on the file name.
     */
//     @Test
//     void shouldReverseSortFileArrayByName(@TempDir Path tempDir) throws IOException {
//         // given – build the File[] according to the supplied name array.
//         // For duplicate‑name scenarios the same File instance is inserted
//         // twice (Java's TimSort is stable, so the relative order of equal
//         // keys is preserved).
//         File[] fileArray = buildFileArray(tempDir, inputNames);
//         // when – invoke the method under test
//         FileFilterUtil.reverseSortFileArrayByName(fileArray);
//         // then – verify that the resulting order of file names matches expectation
//         String[] actualOrder = Arrays.stream(fileArray).map(File::getName).toArray(String[]::new);
//         assertArrayEquals(expectedOrder, actualOrder, () -> "Expected order: " + Arrays.toString(expectedOrder) + " but got: " + Arrays.toString(actualOrder));
//     }

    /**
     * An empty array should remain empty after the call.
     */
    @Test
    void shouldHandleEmptyArrayGracefully() {
        // given
        File[] emptyArray = new File[0];
        // when
        FileFilterUtil.reverseSortFileArrayByName(emptyArray);
        // then
        assertEquals(0, emptyArray.length, "Empty array must stay empty");
    }

    /**
     * Passing a null reference should result in a NullPointerException,
     * because Arrays.sort does not accept a null array.
     */
    @Test
    void shouldThrowNPEWhenArrayIsNull() {
        // given
        File[] nullArray = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileFilterUtil.reverseSortFileArrayByName(nullArray), "Method should throw NPE for null argument");
    }

    @Test
    void shouldThrowNPEWhenArrayContainsNullElement(@TempDir Path tempDir) throws IOException {
        // given – create two real files and insert a null in the middle
        File file1 = createFile(tempDir, "log-2023-07-01.txt");
        File file2 = createFile(tempDir, "log-2023-07-02.txt");
        File[] arrayWithNull = new File[] { file1, null, file2 };
        // when / then – the comparator will dereference the null element
        assertThrows(NullPointerException.class, () -> FileFilterUtil.reverseSortFileArrayByName(arrayWithNull), "Comparator should throw NPE when encountering a null element");
    }
}