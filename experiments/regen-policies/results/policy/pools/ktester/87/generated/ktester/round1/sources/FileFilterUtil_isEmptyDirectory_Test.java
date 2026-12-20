package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_isEmptyDirectory_Test {

    /**
     * Base temporary directory used for all tests
     */
    private static Path baseTempDir;

    /**
     * Temporary directory created for each test method
     */
    private Path testDir;

    /**
     * Create a single base temporary directory that lives for the whole test run.
     * This avoids repeatedly hitting the file‑system for a top‑level temp folder.
     */
    @BeforeAll
    static void setupBeforeAll() throws IOException {
        baseTempDir = Files.createTempDirectory("FileFilterUtilTest");
    }

    /**
     * For every test create a fresh sub‑directory under the base temp directory.
     * The sub‑directory is deleted after the test finishes.
     */
    @BeforeEach
    void setupBeforeEach() throws IOException {
        testDir = Files.createDirectory(baseTempDir.resolve("test-" + System.nanoTime()));
    }

    /**
     * Delete the directory (and any possible contents) created for the test.
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        if (Files.exists(testDir)) {
            Files.walk(testDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    /**
     * Remove the base temporary directory after all tests have run.
     */
    @AfterAll
    static void teardownAfterAll() throws IOException {
        if (Files.exists(baseTempDir)) {
            Files.walk(baseTempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    @Test
    @DisplayName("isEmptyDirectory returns true for an empty directory")
    void shouldReturnTrueWhenDirectoryIsEmpty() {
        // given: a freshly created directory with no entries
        File emptyDir = testDir.toFile();
        // when
        boolean result = FileFilterUtil.isEmptyDirectory(emptyDir);
        // then
        assertTrue(result, "Expected empty directory to be reported as empty");
    }

    @Test
    @DisplayName("isEmptyDirectory returns false for a directory containing files")
    void shouldReturnFalseWhenDirectoryHasFiles() throws IOException {
        // given
        File dirWithFile = testDir.toFile();
        // create a dummy file inside the directory
        Files.createFile(testDir.resolve("dummy.txt"));
        // when
        boolean result = FileFilterUtil.isEmptyDirectory(dirWithFile);
        // then
        assertFalse(result, "Expected non‑empty directory to be reported as not empty");
    }

    @Test
    @DisplayName("isEmptyDirectory throws IllegalArgumentException when argument is not a directory")
    void shouldThrowWhenArgumentIsNotDirectory() throws IOException {
        // given
        Path regularFilePath = Files.createFile(testDir.resolve("regular.txt"));
        File regularFile = regularFilePath.toFile();
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FileFilterUtil.isEmptyDirectory(regularFile), "Expected IllegalArgumentException for non‑directory argument");
        assertTrue(ex.getMessage().contains(regularFile.toString()), "Exception message should contain the offending path");
    }

    @Test
    @DisplayName("isEmptyDirectory returns false for a directory containing a regular file")
    void shouldReturnFalseWhenDirectoryHasFile() throws IOException {
        // given
        File dirWithFile = testDir.toFile();
        Files.createFile(testDir.resolve("dummy.txt"));
        // when
        boolean result = FileFilterUtil.isEmptyDirectory(dirWithFile);
        // then
        assertFalse(result, "Expected non‑empty directory (file) to be reported as not empty");
    }

    @Test
    @DisplayName("isEmptyDirectory returns false for a directory containing a sub‑directory")
    void shouldReturnFalseWhenDirectoryHasSubdirectory() throws IOException {
        // given: create a sub‑directory inside testDir
        Files.createDirectory(testDir.resolve("subdir"));
        File dirWithSubdir = testDir.toFile();
        // when
        boolean result = FileFilterUtil.isEmptyDirectory(dirWithSubdir);
        // then
        assertFalse(result, "A directory that contains a sub‑directory should be reported as not empty");
    }

//     @Test
//     @DisplayName("isEmptyDirectory returns true when directory is unreadable (list() returns null)")
//     void shouldTreatUnreadableDirectoryAsEmpty() {
//         // given: a mock File that pretends to be a readable directory but whose list() returns null
//         File unreadableDir = mock(File.class);
//         when(unreadableDir.isDirectory()).thenReturn(true);
//         when(unreadableDir.list()).thenReturn(null);
//         // when
//         boolean result = FileFilterUtil.isEmptyDirectory(unreadableDir);
//         // then
//         assertTrue(result, "When list() returns null the method should treat the directory as empty");
//     }

    @Test
    @DisplayName("isEmptyDirectory throws NullPointerException when argument is null")
    void shouldThrowNPEWhenArgumentIsNull() {
        // when / then
        assertThrows(NullPointerException.class, () -> FileFilterUtil.isEmptyDirectory(null), "Calling with null should raise NullPointerException");
    }

    @Test
    @DisplayName("isEmptyDirectory throws IllegalArgumentException for a non‑existent path")
    void shouldThrowWhenPathDoesNotExist() {
        // given: a File pointing to a path that does not exist
        File nonExistent = new File(testDir.toFile(), "doesNotExist");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FileFilterUtil.isEmptyDirectory(nonExistent), "Non‑existent path should be rejected");
        assertTrue(ex.getMessage().contains(nonExistent.toString()), "Exception message should contain the offending path");
    }

//     @Test
//     @DisplayName("isEmptyDirectory propagates SecurityException from isDirectory()")
//     void shouldPropagateSecurityExceptionFromIsDirectory() {
//         // given: a mock that throws SecurityException when isDirectory() is called
//         File secureFile = mock(File.class);
//         when(secureFile.isDirectory()).thenThrow(new SecurityException("access denied"));
//         // when / then
//         SecurityException ex = assertThrows(SecurityException.class, () -> FileFilterUtil.isEmptyDirectory(secureFile), "SecurityException from isDirectory() should propagate");
//         assertEquals("access denied", ex.getMessage());
//     }

//     @Test
//     @DisplayName("isEmptyDirectory propagates SecurityException from list()")
//     void shouldPropagateSecurityExceptionFromList() {
//         // given: a mock that is a directory but throws SecurityException on list()
//         File secureFile = mock(File.class);
//         when(secureFile.isDirectory()).thenReturn(true);
//         when(secureFile.list()).thenThrow(new SecurityException("list denied"));
//         // when / then
//         SecurityException ex = assertThrows(SecurityException.class, () -> FileFilterUtil.isEmptyDirectory(secureFile), "SecurityException from list() should propagate");
//         assertEquals("list denied", ex.getMessage());
//     }
}