package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
// <-- added import
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class FileStoreUtil_areOnSameFileStore_Test {

    /**
     * Temporary directory provided by JUnit5.
     */
    @TempDir
    static Path tempRoot;

    /**
     * Supplies the two existence‑check cases.
     */
    private static Stream<Arguments> existenceCheckProvider() throws IOException {
        // Create a real temporary file that will act as the “existing” argument.
        Path existing = Files.createTempFile("existing", ".txt");
        File existingFile = existing.toFile();
        // Case 1 – first argument does not exist.
        File missingA = new File("/nonexistent/pathA.txt");
        // Case 2 – second argument does not exist.
        File missingB = new File("/nonexistent/pathB.txt");
        return Stream.of(Arguments.of(missingA, existingFile, missingA.getPath()), Arguments.of(existingFile, missingB, missingB.getPath()));
    }

    /**
     * Supplies the three null‑argument combinations from the JSON.
     */
    private static Stream<Arguments> nullArgumentProvider() {
        // Dummy file – its existence is irrelevant because NPE occurs first.
        File dummy = new File("dummy.txt");
        return Stream.of(Arguments.of(null, dummy), Arguments.of(dummy, null), Arguments.of(null, null));
    }

    /**
     * Two existing files that reside in the same directory must be reported as being on the same
     * {@link FileStore}.
     */
    @Test
    void sameFileStore_returnsTrue() throws Exception {
        // Arrange – create two files inside the same temporary directory
        Path dir = Files.createDirectory(tempRoot.resolve("sameStore"));
        Path fileA = Files.createFile(dir.resolve("a.txt"));
        Path fileB = Files.createFile(dir.resolve("b.txt"));
        // Act
        boolean result = FileStoreUtil.areOnSameFileStore(fileA.toFile(), fileB.toFile());
        // Assert
        assertTrue(result, "Files that share a parent directory should be on the same FileStore");
    }

    /**
     * When the underlying {@link Files#getFileStore(Path)} returns different {@link FileStore}
     * instances, the utility must return {@code false}.
     */
    @Test
    void differentFileStore_returnsFalse() throws Exception {
        // Arrange – two distinct paths (they can even be in the same directory)
        Path dir = Files.createDirectory(tempRoot.resolve("diffStore"));
        Path fileA = Files.createFile(dir.resolve("a.txt"));
        Path fileB = Files.createFile(dir.resolve("b.txt"));
        FileStore storeA = Mockito.mock(FileStore.class);
        FileStore storeB = Mockito.mock(FileStore.class);
        // Ensure the two mocks are not equal
        Mockito.when(storeA.equals(storeB)).thenReturn(false);
        Mockito.when(storeB.equals(storeA)).thenReturn(false);
        try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
            // Return storeA for the first call (fileA) and storeB for the second call (fileB)
            mockedFiles.when(() -> Files.getFileStore(fileA)).thenReturn(storeA);
            mockedFiles.when(() -> Files.getFileStore(fileB)).thenReturn(storeB);
            // Act
            boolean result = FileStoreUtil.areOnSameFileStore(fileA.toFile(), fileB.toFile());
            // Assert
            assertFalse(result, "Different FileStore instances should yield false");
        }
    }

    /**
     * If either argument does not exist, the method must throw {@link IllegalArgumentException}
     * before any reflection logic is executed.
     */
    @Test
    void missingFile_throwsIllegalArgumentException() {
        // Arrange – a real temporary file and a non‑existent file
        Path existent = tempRoot.resolve("existent.txt");
        Path nonExistent = tempRoot.resolve("doesNotExist.txt");
        assertDoesNotThrow(() -> Files.createFile(existent));
        // Act & Assert – first argument missing
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> FileStoreUtil.areOnSameFileStore(nonExistent.toFile(), existent.toFile()));
        assertTrue(ex1.getMessage().contains(nonExistent.toString()));
        // Act & Assert – second argument missing
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> FileStoreUtil.areOnSameFileStore(existent.toFile(), nonExistent.toFile()));
        assertTrue(ex2.getMessage().contains(nonExistent.toString()));
    }

    /**
     * Any exception thrown while obtaining a {@link FileStore} must be wrapped in a
     * {@link RolloverFailure}.
     */
    @Test
    void ioException_isWrappedInRolloverFailure() throws Exception {
        // Arrange – two existing files
        Path dir = Files.createDirectory(tempRoot.resolve("ioException"));
        Path fileA = Files.createFile(dir.resolve("a.txt"));
        Path fileB = Files.createFile(dir.resolve("b.txt"));
        IOException ioException = new IOException("simulated I/O error");
        try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
            // Simulate an exception for the first call; the second call will never be reached
            mockedFiles.when(() -> Files.getFileStore(fileA)).thenThrow(ioException);
            // Act & Assert
            RolloverFailure rf = assertThrows(RolloverFailure.class, () -> FileStoreUtil.areOnSameFileStore(fileA.toFile(), fileB.toFile()));
            assertSame(ioException, rf.getCause(), "The original IOException should be the cause of the RolloverFailure");
        }
    }

    /**
     * Parameterised test for the existence‑check scenarios described in the JSON.
     * One of the supplied files does not exist; the method must throw
     * {@link IllegalArgumentException} with a message that mentions the missing path.
     */
    @ParameterizedTest(name = "missing file – a={0}, b={1}")
    @MethodSource("existenceCheckProvider")
    void existenceChecks_throwsIllegalArgumentException(File a, File b, String missingPath) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FileStoreUtil.areOnSameFileStore(a, b));
        assertTrue(ex.getMessage().contains(missingPath), () -> "Exception message should contain the missing path: " + missingPath);
    }

    /**
     * Verifies that passing {@code null} for either argument (or both) results in a
     * {@link NullPointerException}.  The method attempts to call {@code exists()} on the
     * arguments, so a NPE is expected before any other validation.
     */
    @ParameterizedTest(name = "null argument – a={0}, b={1}")
    @MethodSource("nullArgumentProvider")
    void nullArguments_throwsNullPointerException(File a, File b) {
        assertThrows(NullPointerException.class, () -> FileStoreUtil.areOnSameFileStore(a, b), "Calling with null arguments should raise NullPointerException");
    }
}
