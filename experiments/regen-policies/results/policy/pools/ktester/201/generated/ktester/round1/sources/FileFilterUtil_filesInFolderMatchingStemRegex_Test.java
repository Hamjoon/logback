package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.io.FilenameFilter;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
// <-- added import for @TempDir
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_filesInFolderMatchingStemRegex_Test {

    private static boolean containsFileNamed(File[] files, String name) {
        for (File f : files) {
            if (f.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    @Test
    void whenFileIsNull_thenReturnsEmptyArray() {
        // given
        File nullFile = null;
        String regex = ".*\\.log";
        // when
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(nullFile, regex);
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Null input must yield an empty array");
    }

    @Test
    void whenFileDoesNotExist_thenReturnsEmptyArray(@TempDir Path tempDir) throws IOException {
        // given
        // not created
        File nonExisting = tempDir.resolve("doesNotExist").toFile();
        String regex = ".*\\.log";
        // when
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(nonExisting, regex);
        // then
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void whenFileIsNotDirectory_thenReturnsEmptyArray(@TempDir Path tempDir) throws IOException {
        // given
        Path filePath = Files.createTempFile(tempDir, "plainFile", ".txt");
        // a regular file
        File notADir = filePath.toFile();
        String regex = ".*\\.txt";
        // when
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(notADir, regex);
        // then
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void whenDirectoryContainsMatchingAndNonMatchingFiles_thenOnlyMatchesReturned(@TempDir Path tempDir) throws IOException {
        // given
        // create files: a.log, b.log, c.txt
        Files.createFile(tempDir.resolve("a.log"));
        Files.createFile(tempDir.resolve("b.log"));
        Files.createFile(tempDir.resolve("c.txt"));
        File dir = tempDir.toFile();
        // only *.log files should match
        String regex = ".*\\.log";
        // when
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);
        // then
        assertNotNull(result);
        // we expect exactly two files
        assertEquals(2, result.length, "Should return only the .log files");
        // verify that the returned names are the expected ones (order is not guaranteed)
        assertTrue(containsFileNamed(result, "a.log") && containsFileNamed(result, "b.log"), "Result should contain a.log and b.log");
    }

    @Test
    void whenDirectoryHasNoMatchingFiles_thenReturnsEmptyArray(@TempDir Path tempDir) throws IOException {
        // given
        Files.createFile(tempDir.resolve("x.txt"));
        Files.createFile(tempDir.resolve("y.csv"));
        File dir = tempDir.toFile();
        // nothing matches
        String regex = ".*\\.log";
        // when
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);
        // then
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void whenDirectoryIsEmpty_thenReturnsEmptyArray(@TempDir Path tempDir) {
        // No files are created – the directory is empty.
        File emptyDir = tempDir.toFile();
        String regex = ".*";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(emptyDir, regex);
        assertNotNull(result);
        assertEquals(0, result.length, "An empty directory must yield an empty array");
    }

    @Test
    void whenRegexIsInvalid_thenPatternSyntaxExceptionPropagates() {
        // any existing directory
        File dir = new File(".");
        // malformed pattern
        String invalidRegex = "*invalid[";
        assertThrows(PatternSyntaxException.class, () -> FileFilterUtil.filesInFolderMatchingStemRegex(dir, invalidRegex), "Invalid regex should cause PatternSyntaxException");
    }

    @Test
    void whenStemRegexIsNull_thenNullPointerExceptionPropagates(@TempDir Path tempDir) throws IOException {
        Files.createFile(tempDir.resolve("anyFile.txt"));
        File dir = tempDir.toFile();
        assertThrows(NullPointerException.class, () -> FileFilterUtil.filesInFolderMatchingStemRegex(dir, null), "Null stemRegex should cause NullPointerException");
    }

    @Test
    void whenSubdirectoryNameMatchesRegex_thenSubdirectoryIsReturned(@TempDir Path tempDir) throws IOException {
        // Create a sub‑directory whose name matches the regex.
        Files.createDirectory(tempDir.resolve("log-2021"));
        // Add a regular file that does NOT match – it must be ignored.
        Files.createFile(tempDir.resolve("readme.md"));
        File dir = tempDir.toFile();
        String regex = "^log-\\d{4}$";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);
        assertNotNull(result);
        assertEquals(1, result.length, "Only the matching sub‑directory should be returned");
        assertEquals("log-2021", result[0].getName());
    }

    @Test
    void whenFileNameDiffersInCase_thenNoMatchReturned(@TempDir Path tempDir) throws IOException {
        // Create a file whose name differs only by case.
        Files.createFile(tempDir.resolve("Log-2021.txt"));
        File dir = tempDir.toFile();
        // lower‑case pattern
        String regex = "^log-\\d{4}\\.txt$";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);
        assertNotNull(result);
        assertEquals(0, result.length, "Case‑sensitive matching must not return the file");
    }

    @Test
    void whenHiddenFileMatchesRegex_thenItIsIncluded(@TempDir Path tempDir) throws IOException {
        // Hidden file (starts with a dot).
        Files.createFile(tempDir.resolve(".log-2021.txt"));
        File dir = tempDir.toFile();
        String regex = "^\\.log-\\d{4}\\.txt$";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(".log-2021.txt", result[0].getName());
    }

    @Test
    void whenUnicodeFileNameMatchesRegex_thenItIsReturned(@TempDir Path tempDir) throws IOException {
        // Unicode filename.
        Files.createFile(tempDir.resolve("数据_01.csv"));
        File dir = tempDir.toFile();
        String regex = "^数据_\\d{2}\\.csv$";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals("数据_01.csv", result[0].getName());
    }

    @Test
    void whenListFilesReturnsNull_thenMethodReturnsNull(@Mock File mockDir) {
        // Mock a directory that exists and is readable, but listFiles returns null.
        when(mockDir.exists()).thenReturn(true);
        when(mockDir.isDirectory()).thenReturn(true);
        when(mockDir.listFiles(any(FilenameFilter.class))).thenReturn(null);
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(mockDir, ".*");
        assertNull(result, "If listFiles returns null the method should forward null");
    }

    @Test
    void whenSecurityExceptionDuringListFiles_thenExceptionPropagates(@Mock File mockDir) {
        when(mockDir.exists()).thenReturn(true);
        when(mockDir.isDirectory()).thenReturn(true);
        when(mockDir.listFiles(any(FilenameFilter.class))).thenThrow(new SecurityException("Access denied"));
        assertThrows(SecurityException.class, () -> FileFilterUtil.filesInFolderMatchingStemRegex(mockDir, ".*"), "SecurityException should propagate unchanged");
    }
}
