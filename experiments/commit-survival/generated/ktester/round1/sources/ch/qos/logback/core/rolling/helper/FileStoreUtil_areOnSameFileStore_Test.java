package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.nio.file.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;
import java.nio.file.FileStore;

@ExtendWith(MockitoExtension.class)
class FileStoreUtil_areOnSameFileStore_Test {

    /**
     * The tests in this class rely on JDK 7+ APIs (java.nio.file.*).  If the
     * runtime does not satisfy this requirement we simply abort the test
     * execution using JUnit's {@link Assumptions}.
     */
    @BeforeAll
    static void setupBeforeAll() {
        Assumptions.assumeTrue(System.getProperty("java.version") != null && !System.getProperty("java.version").isEmpty(),
                "JDK version information not available – aborting tests.");
    }

    static Stream<Arguments> existenceCheckProvider() {
        // firstExists, secondExists
        return Stream.of(
                // first file missing
                arguments(false, true),
                // second file missing
                arguments(true, false));
    }

    static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(
                // first argument null
                arguments(true),
                // second argument null
                arguments(false));
    }

    /**
     * Verifies that two {@link File} objects that reside in the same directory
     * are reported to be on the same {@code FileStore}.
     */
    @Test
    void filesOnSameFolderShouldBeOnTheSameFileStore(@TempDir Path tempDir) throws IOException, RolloverFailure {
        // Arrange
        // existing directory
        File parent = tempDir.toFile();
        // file that will be created inside the directory
        File child = new File(parent, "child.txt");
        assertTrue(child.createNewFile(), "Failed to create temporary file");
        // Act
        boolean result = FileStoreUtil.areOnSameFileStore(parent, child);
        // Assert
        assertTrue(result, "Files that share the same folder must be on the same FileStore");
    }

    /**
     * The method must reject non‑existent files with an {@link IllegalArgumentException}.
     */
    @Test
    void shouldThrowWhenFirstFileDoesNotExist(@TempDir Path tempDir) {
        // Arrange
        File nonExisting = new File(tempDir.toFile(), "does-not-exist.txt");
        // guaranteed to exist
        File existingDir = tempDir.toFile();
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> FileStoreUtil.areOnSameFileStore(nonExisting, existingDir),
                "Expected an IllegalArgumentException when the first argument does not exist");
        assertTrue(thrown.getMessage().contains(nonExisting.getPath()));
    }

    /**
     * The method must reject non‑existent files with an {@link IllegalArgumentException}
     * when the second argument does not exist.
     */
    @Test
    void shouldThrowWhenSecondFileDoesNotExist(@TempDir Path tempDir) throws IOException {
        // Arrange
        File existingFile = new File(tempDir.toFile(), "present.txt");
        assertTrue(existingFile.createNewFile(), "Failed to create temporary file");
        File nonExisting = new File(tempDir.toFile(), "absent.txt");
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> FileStoreUtil.areOnSameFileStore(existingFile, nonExisting),
                "Expected an IllegalArgumentException when the second argument does not exist");
        assertTrue(thrown.getMessage().contains(nonExisting.getPath()));
    }

    /**
     * If an unexpected exception occurs while querying the underlying {@code FileStore},
     * the method must wrap it in a {@link RolloverFailure}.  This situation is hard to
     * provoke on a normal filesystem, therefore we simulate it by passing {@code null}
     * as one of the arguments – which triggers a {@code NullPointerException} inside
     * the reflective call chain.
     */
    @Test
    void shouldWrapUnexpectedExceptionsInRolloverFailure() {
        // Arrange
        File existing = new File(System.getProperty("java.io.tmpdir"));
        // will cause a NPE inside the method
        File nullFile = null;
        // Act & Assert
        RolloverFailure failure = assertThrows(RolloverFailure.class,
                () -> FileStoreUtil.areOnSameFileStore(existing, nullFile),
                "Expected a RolloverFailure when an unexpected exception occurs");
        assertNotNull(failure.getCause(), "The cause of the RolloverFailure should not be null");
        assertTrue(failure.getCause() instanceof NullPointerException,
                "The underlying cause should be a NullPointerException");
    }

    /**
     * Existence checks – the method must reject non‑existent files with an
     * {@link IllegalArgumentException}.  Both permutations (first missing,
     * second missing) are exercised via a parameterised test.
     */
    @ParameterizedTest(name = "[{index}] firstExists={0}, secondExists={1}")
    @MethodSource("existenceCheckProvider")
    void existenceChecks(boolean firstExists, boolean secondExists, @TempDir Path tempDir) throws IOException {
        // Build the two File objects according to the flags
        File a = firstExists
                ? Files.createFile(tempDir.resolve("a.txt")).toFile()
                : new File(tempDir.toFile(), "nonexistentA.txt");
        File b = secondExists
                ? Files.createFile(tempDir.resolve("b.txt")).toFile()
                : new File(tempDir.toFile(), "nonexistentB.txt");
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> FileStoreUtil.areOnSameFileStore(a, b),
                "Expected IllegalArgumentException when a file does not exist");
        // The message must contain the path of the *missing* file
        if (!firstExists) {
            assertTrue(ex.getMessage().contains(a.getPath()));
        } else {
            assertTrue(ex.getMessage().contains(b.getPath()));
        }
    }

    /**
     * Null argument checks – passing {@code null} for either parameter should
     * result in a {@link NullPointerException} because the method dereferences
     * the argument before entering the reflective block.
     */
    @ParameterizedTest(name = "[{index}] nullFirst={0}")
    @MethodSource("nullArgumentProvider")
    void nullArgumentChecks(Boolean nullFirst, @TempDir Path tempDir) throws IOException {
        // Create a regular temporary file that definitely exists
        File existing = Files.createFile(tempDir.resolve("present.txt")).toFile();
        File a = nullFirst ? null : existing;
        File b = nullFirst ? existing : null;
        // Act & Assert
        NullPointerException npe = assertThrows(NullPointerException.class,
                () -> FileStoreUtil.areOnSameFileStore(a, b),
                "Expected NullPointerException when a null argument is supplied");
        // The exception message is not defined by the implementation; we only
        // verify that the exception type is correct.
        assertNotNull(npe);
    }

    /**
     * Simulates an {@link IOException} thrown by {@link Files#getFileStore(Path)}.
     * The method must wrap the original exception in a {@link RolloverFailure}.
     */
    @Test
    void shouldWrapIOExceptionInRolloverFailure(@TempDir Path tempDir) throws IOException {
        // Arrange – two existing files
        File a = Files.createFile(tempDir.resolve("a.txt")).toFile();
        File b = Files.createFile(tempDir.resolve("b.txt")).toFile();
        // Mock static Files methods
        try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
            // Normal behaviour for the first file
            FileStore storeA = Mockito.mock(FileStore.class);
            mockedFiles.when(() -> Files.getFileStore(a.toPath())).thenReturn(storeA);
            // Simulate IOException for the second file
            mockedFiles.when(() -> Files.getFileStore(b.toPath()))
                    .thenThrow(new IOException("simulated I/O error"));
            // Act & Assert
            RolloverFailure failure = assertThrows(RolloverFailure.class,
                    () -> FileStoreUtil.areOnSameFileStore(a, b),
                    "Expected a RolloverFailure when Files.getFileStore throws IOException");
            assertNotNull(failure.getCause(), "Cause should be present");
            assertTrue(failure.getCause() instanceof IOException,
                    "Cause must be the simulated IOException");
        }
    }

    /**
     * Simulates a {@link SecurityException} thrown by {@link Files#getFileStore(Path)}.
     * The method must wrap the original exception in a {@link RolloverFailure}.
     */
    @Test
    void shouldWrapSecurityExceptionInRolloverFailure(@TempDir Path tempDir) throws IOException {
        // Arrange – two existing files
        File a = Files.createFile(tempDir.resolve("a.txt")).toFile();
        File b = Files.createFile(tempDir.resolve("b.txt")).toFile();
        // Mock static Files methods
        try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
            // Normal behaviour for the first file
            FileStore storeA = Mockito.mock(FileStore.class);
            mockedFiles.when(() -> Files.getFileStore(a.toPath())).thenReturn(storeA);
            // Simulate SecurityException for the second file
            mockedFiles.when(() -> Files.getFileStore(b.toPath()))
                    .thenThrow(new SecurityException("simulated security error"));
            // Act & Assert
            RolloverFailure failure = assertThrows(RolloverFailure.class,
                    () -> FileStoreUtil.areOnSameFileStore(a, b),
                    "Expected a RolloverFailure when Files.getFileStore throws SecurityException");
            assertNotNull(failure.getCause(), "Cause should be present");
            assertTrue(failure.getCause() instanceof SecurityException,
                    "Cause must be the simulated SecurityException");
        }
    }
}