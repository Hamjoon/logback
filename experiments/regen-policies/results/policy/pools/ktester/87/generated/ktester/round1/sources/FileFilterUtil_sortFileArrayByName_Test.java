package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.UncheckedIOException;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_sortFileArrayByName_Test {

    /**
     * Temporary directory supplied by JUnit5.
     */
    @TempDir
    Path tempDir;

    /**
     * Helper that creates an empty file inside the temporary directory.
     *
     * @param name the file name
     * @return the created {@link File}
     * @throws IOException if file creation fails
     */
    private File createFile(String name) throws IOException {
        Path filePath = tempDir.resolve(name);
        Files.createFile(filePath);
        return filePath.toFile();
    }

    /**
     * Provides all non‑exceptional test cases defined in the JSON document.
     * The data are expressed as simple {@code List<String>} so that the
     * test method can focus on sorting logic, not on file‑system details.
     */
    private static Stream<Arguments> provideFileArraysForSorting() {
        return Stream.of(// Normal sorting – typical mixed names
        Arguments.of("Reverse alphabetical order", List.of("c.txt", "a.txt", "b.txt"), List.of("a.txt", "b.txt", "c.txt")), Arguments.of("Lexicographic (non‑numeric) sorting", List.of("file-10.log", "file-2.log", "file-1.log"), List.of("file-1.log", "file-2.log", "file-10.log")), Arguments.of("Case‑sensitive sorting", List.of("Zeta", "alpha", "Beta"), List.of("Beta", "Zeta", "alpha")), // Edge cases – empty or single‑element arrays
        Arguments.of("Empty array", List.of(), List.of()), Arguments.of("Single element array", List.of("only.txt"), List.of("only.txt")), // Already sorted array
        Arguments.of("Already sorted", List.of("a.txt", "b.txt", "c.txt"), List.of("a.txt", "b.txt", "c.txt")), // Array with duplicate names
        Arguments.of("Duplicate file names", List.of("dup.txt", "a.txt", "dup.txt"), List.of("a.txt", "dup.txt", "dup.txt")), // Same name different paths – only the base name matters
        Arguments.of("Same base name, different directories", List.of("/tmp/dup.txt", "a.txt", "/var/dup.txt"), List.of("a.txt", "dup.txt", "dup.txt")), // Special characters
        Arguments.of("Names with space, hyphen, underscore and '@'", List.of("file_1.txt", "file-2.txt", "file 3.txt", "file@4.txt"), List.of("file 3.txt", "file-2.txt", "file_1.txt", "file@4.txt")), // Unicode characters
        Arguments.of("Unicode characters ordering", List.of("éclair.txt", "apple.txt", "ßeta.txt", "Álpha.txt"), List.of("Álpha.txt", "apple.txt", "éclair.txt", "ßeta.txt")), // Very long file names
        Arguments.of("Very long file names", List.of("a" + "b".repeat(250) + ".log", "a.log", "b" + "c".repeat(250) + ".log"), List.of("a.log", "a" + "b".repeat(250) + ".log", "b" + "c".repeat(250) + ".log")), // Hidden files (dot prefix)
        Arguments.of("Hidden files (dot prefix)", List.of(".hidden", "a.txt", ".config", "b.txt"), List.of(".config", ".hidden", "a.txt", "b.txt")));
    }

    /**
     * Creates a temporary file inside {@link #tempDir} when the supplied name
     * does not contain a path separator.  If the name already looks like an
     * absolute or parent‑relative path (contains '/' or '\\'), a {@link File}
     * instance is returned without touching the file system – the sorting
     * algorithm only cares about {@link File#getName()}.
     *
     * @param name the file name or path string
     * @return a {@link File} instance representing the name
     * @throws IOException if creating a temporary file fails
     */
    private File createFileIfPossible(String name) throws IOException {
        // Detect any path separator – treat as pre‑existing path.
        if (name.contains("/") || name.contains("\\")) {
            return new File(name);
        }
        // Otherwise create a real file in the temporary directory.
        Path filePath = tempDir.resolve(name);
        Files.createFile(filePath);
        return filePath.toFile();
    }

    /**
     * Verifies that an unsorted array of {@link File} objects is sorted
     * alphabetically by file name.
     */
    @Test
    void shouldSortFileArrayByNameInAscendingOrder() throws IOException {
        // given – create three files with out‑of‑order names
        File fileB = createFile("b.txt");
        File fileA = createFile("a.txt");
        File fileC = createFile("c.txt");
        File[] unsorted = new File[] { fileB, fileA, fileC };
        // when – invoke the method under test
        FileFilterUtil.sortFileArrayByName(unsorted);
        // then – the array must be ordered alphabetically
        assertEquals("a.txt", unsorted[0].getName(), "First element should be a.txt");
        assertEquals("b.txt", unsorted[1].getName(), "Second element should be b.txt");
        assertEquals("c.txt", unsorted[2].getName(), "Third element should be c.txt");
    }

    /**
     * Verifies that calling the method with an empty array does not throw
     * and leaves the array unchanged.
     */
    @Test
    void shouldHandleEmptyArrayGracefully() {
        // given
        File[] empty = new File[0];
        // when
        FileFilterUtil.sortFileArrayByName(empty);
        // then
        assertEquals(0, empty.length, "Array should remain empty");
    }

    /* --------------------------------------------------------------
     *  Parameterised tests – normal sorting, edge cases and special
     *  characters.  Each argument supplies:
     *   – a description (used only for readability)
     *   – the input array (as a list of file‑name strings)
     *   – the expected order after sorting (list of file‑name strings)
     *  ---------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFileArraysForSorting")
    void shouldSortFileArrayByNameAccordingToSpecification(String description, List<String> inputNames, List<String> expectedOrder) throws IOException {
        // given – build the File[] from the supplied name strings
        File[] array = inputNames.stream().map(name -> {
            try {
                return createFileIfPossible(name);
            } catch (IOException e) {
                // Wrap in an unchecked exception to satisfy the Function interface
                throw new UncheckedIOException(e);
            }
        }).toArray(File[]::new);
        // when – invoke the method under test
        FileFilterUtil.sortFileArrayByName(array);
        // then – verify the order of file names matches the expected list
        List<String> actualOrder = Arrays.stream(array).map(File::getName).toList();
        assertEquals(expectedOrder, actualOrder, () -> "Sorted order does not match expectation for case: " + description);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenArrayIsNull() {
        // given
        File[] nullArray = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileFilterUtil.sortFileArrayByName(nullArray), "Passing a null array should result in NullPointerException");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenArrayContainsNullElement() throws IOException {
        // given – create a valid file and a null entry
        File valid = createFile("valid.txt");
        File another = createFile("another.txt");
        File[] array = new File[] { valid, null, another };
        // when / then
        assertThrows(NullPointerException.class, () -> FileFilterUtil.sortFileArrayByName(array), "Array containing a null element should cause NullPointerException");
    }
}
