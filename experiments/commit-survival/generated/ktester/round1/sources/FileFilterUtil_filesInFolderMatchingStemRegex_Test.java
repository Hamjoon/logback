package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.PatternSyntaxException;
import static org.mockito.Mockito.*;
// added import
import java.io.FileFilter;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_filesInFolderMatchingStemRegex_Test {

    @TempDir
    static Path // used for @BeforeAll / @AfterAll if needed
    sharedTempDir;

    @Test
    void whenFileIsNull_thenReturnEmptyArray() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length, "Result should be an empty array when the input file is null");
    }

    @Test
    void whenFileDoesNotExist_thenReturnEmptyArray(@TempDir Path tempDir) {
        File nonExisting = tempDir.resolve("doesNotExist").toFile();
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(nonExisting, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void whenFileIsNotDirectory_thenReturnEmptyArray(@TempDir Path tempDir) throws IOException {
        // Create a regular file (not a directory)
        File regularFile = tempDir.resolve("regular.txt").toFile();
        assertTrue(regularFile.createNewFile());
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void whenDirectoryIsEmpty_thenReturnEmptyArray(@TempDir Path tempDir) {
        // the temporary directory is empty at this point
        File emptyDir = tempDir.toFile();
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(emptyDir, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void whenDirectoryContainsMatchingAndNonMatchingFiles_thenReturnOnlyMatching(@TempDir Path tempDir) throws IOException {
        // Arrange: create files
        File file1 = tempDir.resolve("log-2023-01.txt").toFile();
        File file2 = tempDir.resolve("log-2023-02.txt").toFile();
        File file3 = tempDir.resolve("other.txt").toFile();
        assertTrue(file1.createNewFile());
        assertTrue(file2.createNewFile());
        assertTrue(file3.createNewFile());
        String stemRegex = "log-.*\\.txt";
        // Act
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        // Assert
        assertNotNull(result);
        // Sort results for deterministic comparison
        Arrays.sort(result, Comparator.comparing(File::getName));
        assertEquals(2, result.length, "Should return only the files that match the regex");
        assertEquals(file1.getName(), result[0].getName());
        assertEquals(file2.getName(), result[1].getName());
    }

    @Test
    void whenDirectoryContainsOnlyMatchingFiles_simpleRegex(@TempDir Path tempDir) throws IOException {
        // Files that should match the simple regex "log-\\d{4}\\.txt"
        File f2021 = tempDir.resolve("log-2021.txt").toFile();
        File f2022 = tempDir.resolve("log-2022.txt").toFile();
        // not a match
        File fOther = tempDir.resolve("log-202A.txt").toFile();
        assertTrue(f2021.createNewFile());
        assertTrue(f2022.createNewFile());
        assertTrue(fOther.createNewFile());
        String stemRegex = "log-\\d{4}\\.txt";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        assertNotNull(result);
        Arrays.sort(result, Comparator.comparing(File::getName));
        assertEquals(2, result.length);
        assertEquals("log-2021.txt", result[0].getName());
        assertEquals("log-2022.txt", result[1].getName());
    }

    @Test
    void whenNoFilesMatchRegex_thenReturnEmptyArray(@TempDir Path tempDir) throws IOException {
        // Create files that do NOT match the supplied regex
        File a = tempDir.resolve("app.log").toFile();
        File b = tempDir.resolve("readme.txt").toFile();
        assertTrue(a.createNewFile());
        assertTrue(b.createNewFile());
        String stemRegex = "doesNotExist.*";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void whenRegexIsInvalid_thenPatternSyntaxExceptionPropagates() {
        // Invalid regex: unclosed character class
        String badRegex = "[unclosed";
        // Use a real existing directory (the temporary one is fine)
        // already created by JUnit
        Path dir = sharedTempDir;
        assertThrows(PatternSyntaxException.class, () -> FileFilterUtil.filesInFolderMatchingStemRegex(dir.toFile(), badRegex));
    }

    @Test
    void whenRegexContainsEscapedSpecialCharacters_thenMatchCorrectly(@TempDir Path tempDir) throws IOException {
        // File name contains literal brackets which are escaped in the regex
        File special = tempDir.resolve("file[1].log").toFile();
        assertTrue(special.createNewFile());
        String stemRegex = "file\\[1\\]\\.log";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(special.getName(), result[0].getName());
    }

    @Test
    void whenRegexIsCaseSensitive_thenOnlyExactCaseMatches(@TempDir Path tempDir) throws IOException {
        File upper = tempDir.resolve("Log-Alpha.txt").toFile();
        File lower = tempDir.resolve("log-alpha.txt").toFile();
        assertTrue(upper.createNewFile());
        assertTrue(lower.createNewFile());
        // capital L
        String stemRegex = "Log-.*\\.txt";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(upper.getName(), result[0].getName());
    }

    @Test
    void whenFilesHaveSimilarNamesButDoNotFullyMatch_thenExcludeThem(@TempDir Path tempDir) throws IOException {
        // Only app-01.log and app-99.log should match "app-\\d{2}\\.log"
        File good1 = tempDir.resolve("app-01.log").toFile();
        File good2 = tempDir.resolve("app-99.log").toFile();
        // only one digit
        File bad1 = tempDir.resolve("app-1.log").toFile();
        // three digits
        File bad2 = tempDir.resolve("app-001.log").toFile();
        assertTrue(good1.createNewFile());
        assertTrue(good2.createNewFile());
        assertTrue(bad1.createNewFile());
        assertTrue(bad2.createNewFile());
        String stemRegex = "app-\\d{2}\\.log";
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        assertNotNull(result);
        Arrays.sort(result, Comparator.comparing(File::getName));
        assertEquals(2, result.length);
        assertEquals(good1.getName(), result[0].getName());
        assertEquals(good2.getName(), result[1].getName());
    }

    @Test
    void whenStemRegexIsNull_thenNullPointerExceptionPropagates() throws IOException {
        // Use an existing temporary directory
        Path dir = sharedTempDir;
        // No need to create any files – the method should fail before touching the FS
        assertThrows(NullPointerException.class, () -> FileFilterUtil.filesInFolderMatchingStemRegex(dir.toFile(), null));
    }

    @Test
    void whenDirectoryIsUnreadable_thenSecurityExceptionPropagates() {
        // Mock a File that throws SecurityException on listFiles()
        File mockedDir = mock(File.class);
        when(mockedDir.exists()).thenReturn(true);
        when(mockedDir.isDirectory()).thenReturn(true);
        // Disambiguate the overloaded method by specifying the type
        when(mockedDir.listFiles(any(FileFilter.class))).thenThrow(new SecurityException("Access denied"));
        // The regex itself is irrelevant – we just need to trigger the call
        assertThrows(SecurityException.class, () -> FileFilterUtil.filesInFolderMatchingStemRegex(mockedDir, ".*"));
    }

    @Test
    void whenDirectoryIsEmpty(@TempDir Path tempDir) {
        // the temporary directory is empty at this point
        File emptyDir = tempDir.toFile();
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(emptyDir, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }
}
