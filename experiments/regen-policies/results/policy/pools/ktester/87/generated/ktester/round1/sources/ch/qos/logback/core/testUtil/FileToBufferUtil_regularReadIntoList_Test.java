package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class FileToBufferUtil_regularReadIntoList_Test {

    /**
     * Temporary directory provided by JUnit5
     */
    @TempDir
    static Path tempDir;

    /**
     * The file that will be used in each test
     */
    private Path testFile;

    /**
     * Fresh list for each test
     */
    private List<String> resultList;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a new temporary file for each test case.
        testFile = Files.createTempFile(tempDir, "regularRead", ".txt");
        // Initialise a fresh list that will receive the lines read from the file.
        resultList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete the temporary file after each test to keep the temp directory clean.
        Files.deleteIfExists(testFile);
    }

    /**
     * Verifies that {@code regularReadIntoList} reads every line from a plain text file
     * and adds them to the supplied list in the correct order.
     */
    @Test
    void regularReadIntoList_readsAllLines() throws IOException {
        // GIVEN: a file containing several lines of text
        List<String> expectedLines = List.of("first line", "second line", "third line");
        Files.write(testFile, expectedLines, StandardOpenOption.WRITE);
        // WHEN: the method under test is invoked
        FileToBufferUtil.regularReadIntoList(testFile.toFile(), resultList);
        // THEN: the list contains exactly the same lines in the same order
        assertEquals(expectedLines, resultList);
    }

    /**
     * Ensures that an empty file results in an empty list and does not throw.
     */
    @Test
    void regularReadIntoList_emptyFile_returnsEmptyList() throws IOException {
        // GIVEN: an empty file (already created in @BeforeEach)
        // No content written – file size is zero.
        // WHEN
        FileToBufferUtil.regularReadIntoList(testFile.toFile(), resultList);
        // THEN
        assertTrue(resultList.isEmpty(), "Result list should be empty for an empty file");
    }

    /**
     * Checks that the method propagates an {@link IOException} when the file cannot be read.
     */
    @Test
    void regularReadIntoList_unreadableFile_throwsIOException() throws IOException {
        // GIVEN: a file that we make unreadable
        Files.write(testFile, List.of("content"));
        // Remove read permission (POSIX only; on Windows the test may behave differently)
        testFile.toFile().setReadable(false);
        // WHEN / THEN
        assertThrows(IOException.class, () -> FileToBufferUtil.regularReadIntoList(testFile.toFile(), resultList));
        // Restore permission for cleanup (in case the test fails before @AfterEach)
        testFile.toFile().setReadable(true);
    }

    /**
     * Verifies that files with mixed line endings (\n, \r\n, \r) are parsed correctly.
     */
    @Test
    void regularReadIntoList_mixedLineEndings() throws IOException {
        // GIVEN: a file with three lines using different terminators
        byte[] mixed = ("lineA\nlineB\r\nlineC\r").getBytes();
        Files.write(testFile, mixed, StandardOpenOption.WRITE);
        // WHEN
        FileToBufferUtil.regularReadIntoList(testFile.toFile(), resultList);
        // THEN
        List<String> expected = List.of("lineA", "lineB", "lineC");
        assertEquals(expected, resultList);
    }

    /**
     * A non‑existent file must cause a {@link FileNotFoundException}.
     */
    @Test
    void regularReadIntoList_nonExistentFile_throwsFileNotFoundException() {
        // GIVEN: a path that does not exist
        Path nonExistent = tempDir.resolve("doesNotExist.txt");
        File file = nonExistent.toFile();
        // WHEN / THEN
        assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.regularReadIntoList(file, resultList));
    }

    /**
     * Passing a directory instead of a regular file should also result in {@link FileNotFoundException}
     * because {@link FileInputStream} cannot open a directory.
     */
    @Test
    void regularReadIntoList_directoryInput_throwsFileNotFoundException() throws IOException {
        // GIVEN: a directory
        Path dir = Files.createDirectory(tempDir.resolve("someDir"));
        File dirFile = dir.toFile();
        // WHEN / THEN
        assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.regularReadIntoList(dirFile, resultList));
    }

    /**
     * Supplying {@code null} as the file argument must result in a {@link NullPointerException}.
     */
    @Test
    void regularReadIntoList_nullFile_throwsNullPointerException() {
        // GIVEN: null file
        File nullFile = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.regularReadIntoList(nullFile, resultList));
    }

    /**
     * Supplying {@code null} as the list argument must result in a {@link NullPointerException}.
     */
    @Test
    void regularReadIntoList_nullList_throwsNullPointerException() throws IOException {
        // GIVEN: a normal file but a null list
        Files.write(testFile, List.of("line"), StandardOpenOption.WRITE);
        List<String> nullList = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.regularReadIntoList(testFile.toFile(), nullList));
    }

    /**
     * The method should append to an already populated list without clearing it.
     */
    @Test
    void regularReadIntoList_listPrepopulated() throws IOException {
        // GIVEN: a file with three lines and a list already containing one element
        List<String> expected = List.of("existing", "first line", "second line", "third line");
        resultList.add("existing");
        Files.write(testFile, List.of("first line", "second line", "third line"), StandardOpenOption.WRITE);
        // WHEN
        FileToBufferUtil.regularReadIntoList(testFile.toFile(), resultList);
        // THEN
        assertEquals(expected, resultList);
    }

    /**
     * A large file (10 000 lines) must be read completely without truncation.
     */
    @Test
    void regularReadIntoList_largeFile() throws IOException {
        // GIVEN: generate 10 000 lines
        int lines = 10_000;
        List<String> linesToWrite = new ArrayList<>(lines);
        for (int i = 0; i < lines; i++) {
            linesToWrite.add("line" + i);
        }
        Files.write(testFile, linesToWrite, StandardOpenOption.WRITE);
        // WHEN
        FileToBufferUtil.regularReadIntoList(testFile.toFile(), resultList);
        // THEN
        assertEquals(lines, resultList.size(), "List size should equal number of lines");
        assertEquals("line0", resultList.get(0), "First element mismatch");
        assertEquals("line9999", resultList.get(lines - 1), "Last element mismatch");
    }

    /**
     * Passing an unmodifiable list should cause an {@link UnsupportedOperationException}
     * when the method attempts to add elements.
     */
    @Test
    void regularReadIntoList_unmodifiableList_throwsUnsupportedOperationException() throws IOException {
        // GIVEN: a normal file and an unmodifiable list
        Files.write(testFile, List.of("a", "b"), StandardOpenOption.WRITE);
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> FileToBufferUtil.regularReadIntoList(testFile.toFile(), unmodifiable));
    }
}
