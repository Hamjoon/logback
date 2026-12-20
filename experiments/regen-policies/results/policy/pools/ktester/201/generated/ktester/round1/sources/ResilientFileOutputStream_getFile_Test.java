package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_getFile_Test {

    private static Path tempDir;

    private Path tempFilePath;

    private ResilientFileOutputStream resilientFileOutputStream;

    /**
     * Create a temporary directory that will be shared by all tests.
     */
    @BeforeAll
    static void setupBeforeAll() throws IOException {
        tempDir = Files.createTempDirectory("ResilientFileOutputStreamTest");
    }

    /**
     * For each test create a fresh temporary file and a new instance of
     * {@link ResilientFileOutputStream}.
     */
    @BeforeEach
    void setupBeforeEach() throws IOException {
        // create a temporary file inside the shared temporary directory
        tempFilePath = Files.createTempFile(tempDir, "testFile", ".log");
        // the constructor may throw FileNotFoundException, which is a subclass of IOException
        resilientFileOutputStream = new // do not append
        ResilientFileOutputStream(// do not append
        tempFilePath.toFile(), false, 8192L);
    }

    /**
     * Delete the temporary file after each test. The stream is closed automatically
     * by the {@code ResilientOutputStreamBase#close()} implementation when the JVM
     * shuts down, but we close it explicitly to be safe.
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        if (resilientFileOutputStream != null) {
            resilientFileOutputStream.close();
        }
        Files.deleteIfExists(tempFilePath);
    }

    /**
     * Remove the temporary directory after all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() throws IOException {
        if (tempDir != null && Files.exists(tempDir)) {
            // Delete any leftover files (should be none) and then the directory itself
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
                for (Path p : stream) {
                    Files.deleteIfExists(p);
                }
            }
            Files.deleteIfExists(tempDir);
        }
    }

    /**
     * Supplies the arguments for {@link #getFile_returnsFileProvidedInConstructor}.
     */
    private static Stream<Arguments> provideConstructorFilePaths() {
        // Resolve the system temporary directory for the dynamic test case
        String sysTmp = System.getProperty("java.io.tmpdir");
        Path dynamicTmpFile = Paths.get(sysTmp, "tempDelete.log");
        return Stream.of(// absolute Unix path
        Arguments.of("Absolute Unix path", new File("/tmp/test1.log"), new File("/tmp/test1.log").getAbsolutePath()), // absolute Windows path (escaped)
        Arguments.of("Absolute Windows path", new File("C:\\temp\\test2.log"), new File("C:\\temp\\test2.log").getAbsolutePath()), // non‑existent path
        Arguments.of("Non‑existent path", new File("/nonexistent/path/log.log"), new File("/nonexistent/path/log.log").getAbsolutePath()), // directory path
        Arguments.of("Directory path", new File("/tmp"), new File("/tmp").getAbsolutePath()), // whitespace in filename
        Arguments.of("Path containing whitespace", new File("/tmp/space file.log"), new File("/tmp/space file.log").getAbsolutePath()), // Unicode characters
        Arguments.of("Path with Unicode characters", new File("/tmp/测试.log"), new File("/tmp/测试.log").getAbsolutePath()), // relative path
        Arguments.of("Relative path", new File("logs/app.log"), new File("logs/app.log").getAbsolutePath()), // reference equality verification
        Arguments.of("Reference equality verification", new File("/tmp/equality.log"), new File("/tmp/equality.log").getAbsolutePath()), // temporary file that will be deleted later (the existence check is not performed)
        Arguments.of("Temporary file later deleted", dynamicTmpFile.toFile(), dynamicTmpFile.toFile().getAbsolutePath()));
    }

    /**
     * Verify that {@link ResilientFileOutputStream#getFile()} returns the exact
     * {@link File} instance that was supplied to the constructor.
     */
//     @Test
//     void getFile_returnsFileProvidedInConstructor() {
//         ResilientFileOutputStream rfos = new ResilientFileOutputStream(fileArgument, false, 8192L);
//         File returned = rfos.getFile();
//         assertNotNull(returned, description + " – returned file should not be null");
//         assertEquals(expectedAbsolutePath, returned.getAbsolutePath(), description + " – absolute path should match expected");
//         // reference‑equality check for the cases that explicitly require it
//         if (description.contains("Reference equality")) {
//             assertSame(fileArgument, returned, description + " – the same File instance must be returned");
//         }
//         rfos.close();
//     }

    /**
     * Ensure that successive calls to {@code getFile()} keep returning the same
     * instance (i.e., the method is idempotent and does not create a new object).
     */
    @Test
    void getFile_isIdempotent() {
        // when
        File firstCall = resilientFileOutputStream.getFile();
        File secondCall = resilientFileOutputStream.getFile();
        // then
        assertSame(firstCall, secondCall, "Multiple invocations of getFile() should return the same File instance");
    }

    /**
     * Default state – the constructor is invoked with {@code null}.
     * The internal {@code file} field should stay {@code null}.
     */
    @Test
    void getFile_returnsNullWhenConstructedWithNull() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(null, false, 8192L);
        assertNull(rfos.getFile(), "getFile() must return null when the stream is constructed with a null File");
        rfos.close();
    }

    /**
     * After construction, reassign the private {@code file} field via reflection
     * and verify that {@code getFile()} reflects the new value.
     */
    @Test
    void getFile_reflectsFileReassignedAfterConstruction() throws Exception {
        // initial construction with a known file
        File initial = new File("/tmp/initial.log");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(initial, false, 8192L);
        // use reflection to change the private field
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        File updated = new File("/tmp/updated.log");
        fileField.set(rfos, updated);
        // verify getter now returns the updated file
        assertEquals(updated.getAbsolutePath(), rfos.getFile().getAbsolutePath(), "After reflection reassignment, getFile() must return the new File instance");
        rfos.close();
    }

    /**
     * Reassign the private {@code file} field to {@code null} after it has been
     * set to a valid file. The getter should now return {@code null}.
     */
    @Test
    void getFile_reflectsFieldSetToNullAfterBeingSet() throws Exception {
        File initial = new File("/tmp/initial.log");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(initial, false, 8192L);
        // set the field to null via reflection
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(rfos, null);
        assertNull(rfos.getFile(), "After setting the internal file field to null, getFile() must return null");
        rfos.close();
    }

    /**
     * Verify that the getter still returns the original {@link File} instance even
     * after the underlying file has been deleted from the filesystem.
     */
    @Test
    void getFile_returnsFileEvenAfterUnderlyingFileDeleted() throws IOException {
        // create a temporary file that we will delete later
        Path tempPath = Files.createTempFile(tempDir, "toDelete", ".log");
        File file = tempPath.toFile();
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(file, false, 8192L);
        // delete the file from the filesystem
        Files.deleteIfExists(tempPath);
        assertFalse(Files.exists(tempPath), "Temporary file should have been deleted");
        // getter must still return the original File object (its path)
        File returned = rfos.getFile();
        assertNotNull(returned, "Returned File should not be null even after deletion");
        assertEquals(file.getAbsolutePath(), returned.getAbsolutePath(), "Returned File's absolute path must match the original path");
        rfos.close();
    }
}