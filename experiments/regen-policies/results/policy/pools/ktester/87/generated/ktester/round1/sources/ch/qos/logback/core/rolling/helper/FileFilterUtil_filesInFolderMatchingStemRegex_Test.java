package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import java.util.regex.PatternSyntaxException;
import org.mockito.junit.jupiter.MockitoExtension;

// retained from the template; not used but harmless
@ExtendWith(MockitoExtension.class)
class FileFilterUtil_filesInFolderMatchingStemRegex_Test {

    @Test
    void shouldReturnEmptyArrayWhenFileIsNull() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length, "Result should be an empty array when the input file is null");
    }

    @Test
    void shouldReturnEmptyArrayWhenFileDoesNotExist(@TempDir Path tempDir) {
        File nonExisting = new File(tempDir.toFile(), "doesNotExist");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(nonExisting, ".*");
        assertNotNull(result);
        assertEquals(0, result.length, "Result should be empty for a non‑existent directory");
    }

    @Test
    void shouldReturnEmptyArrayWhenFileIsNotDirectory(@TempDir Path tempDir) throws IOException {
        File regularFile = new File(tempDir.toFile(), "regular.txt");
        assertTrue(regularFile.createNewFile(), "Failed to create temporary file");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertNotNull(result);
        assertEquals(0, result.length, "Result should be empty when the supplied File is not a directory");
    }

    @Test
    void shouldReturnMatchingFilesWhenRegexMatches(@TempDir Path tempDir) throws IOException {
        // arrange
        File matching1 = new File(tempDir.toFile(), "log-2021-01.txt");
        File matching2 = new File(tempDir.toFile(), "log-2021-02.txt");
        File nonMatching = new File(tempDir.toFile(), "other.log");
        assertTrue(matching1.createNewFile());
        assertTrue(matching2.createNewFile());
        assertTrue(nonMatching.createNewFile());
        String stemRegex = "log-.*\\.txt";
        // act
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        // assert
        assertNotNull(result);
        assertEquals(2, result.length, "Exactly two files should match the regex");
        Set<String> resultNames = Arrays.stream(result).map(File::getName).collect(Collectors.toSet());
        assertTrue(resultNames.containsAll(Set.of("log-2021-01.txt", "log-2021-02.txt")), "Result should contain the two matching files");
        assertFalse(resultNames.contains("other.log"), "Non‑matching file must not be present");
    }

    @Test
    void shouldReturnEmptyArrayWhenNoFileMatchesRegex(@TempDir Path tempDir) throws IOException {
        // arrange
        new File(tempDir.toFile(), "a.txt").createNewFile();
        new File(tempDir.toFile(), "b.log").createNewFile();
        String stemRegex = "doesNotMatch.*";
        // act
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        // assert
        assertNotNull(result);
        assertEquals(0, result.length, "No files should match the provided regex");
    }

    @Test
    void shouldReturnEmptyArrayForEmptyDirectory(@TempDir Path tempDir) {
        // The temporary directory is empty by default.
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), ".*");
        assertNotNull(result);
        assertEquals(0, result.length, "An empty directory must yield an empty result array");
    }

    @Test
    void shouldMatchFilesWithSpecialRegexChars(@TempDir Path tempDir) throws IOException {
        // arrange: create files that exercise character classes and quantifiers
        File file1 = new File(tempDir.toFile(), "file-01.log");
        File file2 = new File(tempDir.toFile(), "file_02.log");
        File other = new File(tempDir.toFile(), "file03.log");
        assertTrue(file1.createNewFile());
        assertTrue(file2.createNewFile());
        assertTrue(other.createNewFile());
        String stemRegex = "file[-_]\\d{2}\\.log";
        // act
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        // assert
        assertNotNull(result);
        assertEquals(2, result.length, "Only the two files matching the special‑char regex should be returned");
        Set<String> names = Arrays.stream(result).map(File::getName).collect(Collectors.toSet());
        assertTrue(names.containsAll(Set.of("file-01.log", "file_02.log")));
        assertFalse(names.contains("file03.log"));
    }

    @Test
    void shouldThrowNullPointerExceptionWhenRegexIsNull(@TempDir Path tempDir) {
        // arrange: an existing directory (empty is fine)
        // act & assert
        assertThrows(NullPointerException.class, () -> FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), null), "Passing a null regex should result in NullPointerException from Pattern.compile");
    }

    @Test
    void shouldThrowPatternSyntaxExceptionForInvalidRegex(@TempDir Path tempDir) {
        // arrange: malformed regex
        String badRegex = "[unclosed";
        // act & assert
        assertThrows(PatternSyntaxException.class, () -> FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), badRegex), "An ill‑formed regex must cause PatternSyntaxException");
    }

    @Test
    void shouldRespectCaseSensitivity(@TempDir Path tempDir) throws IOException {
        // arrange
        File lower = new File(tempDir.toFile(), "test.txt");
        File upper = new File(tempDir.toFile(), "TEST.txt");
        assertTrue(lower.createNewFile());
        assertTrue(upper.createNewFile());
        // lower‑case pattern
        String stemRegex = "test\\.txt";
        // act
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), stemRegex);
        // assert
        assertNotNull(result);
        assertEquals(1, result.length, "Only the lower‑case file should match due to case‑sensitivity");
        assertEquals("test.txt", result[0].getName());
    }

    @Test
    void shouldPropagateSecurityExceptionWhenReadAccessDenied(@TempDir Path tempDir) throws IOException {
        // arrange: create a directory with a single file
        File secretFile = new File(tempDir.toFile(), "secret.txt");
        assertTrue(secretFile.createNewFile());
        // Install a SecurityManager that forbids reading the directory.
        SecurityManager originalSm = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                // Deny any read access to the temporary directory path.
                if (file != null && file.startsWith(tempDir.toFile().getAbsolutePath())) {
                    throw new SecurityException("Read access denied for testing");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }
        });
        try {
            // act & assert
            assertThrows(SecurityException.class, () -> FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), ".*"), "When the security manager denies read access, a SecurityException should be thrown");
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(originalSm);
        }
    }
}