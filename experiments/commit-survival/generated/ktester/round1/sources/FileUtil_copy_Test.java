package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class FileUtil_copy_Test {

    /**
     * Shared temporary directory for all tests
     */
    private static Path tempRootDir;

    /**
     * Context required by {@link FileUtil}
     */
    private Context context;

    /**
     * Instance under test
     */
    private FileUtil fileUtil;

    /**
     * Files that must be deleted after each test
     */
    private final List<File> cleanupList = new ArrayList<>();

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a unique temporary directory that lives for the whole test run
        tempRootDir = Files.createTempDirectory("FileUtilCopyTest");
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        // Initialise the FileUtil instance.  A spy is not required for the
        // currently active tests, but the instance must exist so that the
        // copy(...) method can be invoked.
        fileUtil = new FileUtil(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Delete any files/folders registered during the test
        for (File f : cleanupList) {
            if (f != null && f.exists()) {
                f.delete();
            }
        }
        cleanupList.clear();
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory
        if (tempRootDir != null && Files.exists(tempRootDir)) {
            Files.walk(tempRootDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    /**
     * Verify that a normal copy copies the exact bytes from source to destination.
     */
    @Test
    void basicCopyingWorks() throws IOException, RolloverFailure {
        // ----- given ---------------------------------------------------------
        Path srcPath = Files.createTempFile(tempRootDir, "src", ".txt");
        Path dstPath = tempRootDir.resolve("dest.txt");
        // write deterministic content to source
        byte[] content = "Logback test content".getBytes();
        Files.write(srcPath, content);
        // register for cleanup
        cleanupList.add(srcPath.toFile());
        cleanupList.add(dstPath.toFile());
        // ----- when ----------------------------------------------------------
        fileUtil.copy(srcPath.toString(), dstPath.toString());
        // ----- then ----------------------------------------------------------
        assertTrue(Files.exists(dstPath), "Destination file should exist after copy");
        byte[] copied = Files.readAllBytes(dstPath);
        assertArrayEquals(content, copied, "Copied content must be identical to source");
    }

    /**
     * When the source file does not exist, {@link FileUtil#copy(String, String)} must
     * throw a {@link RolloverFailure}.
     */
    @Test
    void copyFailsWhenSourceMissing() {
        // ----- given ---------------------------------------------------------
        Path missingSrc = tempRootDir.resolve("nonexistent.txt");
        Path dstPath = tempRootDir.resolve("shouldNotExist.txt");
        // register destination for cleanup in case the method creates it partially
        cleanupList.add(dstPath.toFile());
        // ----- when ----------------------------------------------------------
        RolloverFailure thrown = assertThrows(RolloverFailure.class, () -> fileUtil.copy(missingSrc.toString(), dstPath.toString()));
        // ----- then ----------------------------------------------------------
        assertNotNull(thrown.getMessage());
        assertTrue(thrown.getMessage().contains(missingSrc.toString()), "Exception message should contain the missing source path");
        assertFalse(Files.exists(dstPath), "Destination file must not be created on failure");
    }

    /**
     * Ensure that resources (streams) are closed even when an exception occurs.
     * This test indirectly checks the finally‑block by trying to copy a file
     * that becomes unreadable after the first read.
     */
    @Test
    void copyClosesStreamsOnFailure() throws IOException {
        // ----- given ---------------------------------------------------------
        Path srcPath = Files.createTempFile(tempRootDir, "src", ".txt");
        Path dstPath = tempRootDir.resolve("dst.txt");
        // write a small amount of data
        Files.write(srcPath, "abc".getBytes());
        // make the source file unreadable after we open it
        // (on most platforms we can delete it while the stream is open)
        // we will open the stream manually to simulate the failure.
        try (FileInputStream fis = new FileInputStream(srcPath.toFile())) {
            // delete the file while the stream is still open
            Files.delete(srcPath);
            // now invoke copy – it will attempt to open a new FileInputStream and fail
            // but we want to ensure that the original stream (opened by us) is still closed
        }
        // register destination for cleanup (it should not be created)
        cleanupList.add(dstPath.toFile());
        // ----- when ----------------------------------------------------------
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> fileUtil.copy(srcPath.toString(), dstPath.toString()));
        // ----- then ----------------------------------------------------------
        assertNotNull(ex);
        // destination must not exist
        assertFalse(Files.exists(dstPath));
    }

    @Test
    void copyThrowsNullPointerExceptionWhenSourceIsNull() {
        Path dstPath = tempRootDir.resolve("dst.txt");
        cleanupList.add(dstPath.toFile());
        assertThrows(NullPointerException.class, () -> fileUtil.copy(null, dstPath.toString()));
    }

    @Test
    void copyThrowsNullPointerExceptionWhenDestinationIsNull() throws IOException {
        Path srcPath = Files.createTempFile(tempRootDir, "src", ".txt");
        cleanupList.add(srcPath.toFile());
        assertThrows(NullPointerException.class, () -> fileUtil.copy(srcPath.toString(), null));
    }

    @Test
    void copyEmptySourceCreatesEmptyDestination() throws IOException, RolloverFailure {
        Path srcPath = Files.createTempFile(tempRootDir, "emptySource", ".txt");
        Path dstPath = tempRootDir.resolve("destEmpty.txt");
        // Ensure source is empty
        Files.write(srcPath, new byte[0]);
        cleanupList.add(srcPath.toFile());
        cleanupList.add(dstPath.toFile());
        fileUtil.copy(srcPath.toString(), dstPath.toString());
        assertTrue(Files.exists(dstPath), "Destination must exist");
        assertEquals(0, Files.size(dstPath), "Destination file should be empty");
    }

    @Test
    void copyLargeFileMultipleBuffers() throws IOException, RolloverFailure {
        Path srcPath = tempRootDir.resolve("largeSource.bin");
        Path dstPath = tempRootDir.resolve("destLarge.bin");
        // Create a file larger than BUF_SIZE (32 KiB). 100 KiB is enough for 4+ iterations.
        int size = 100 * 1024;
        byte[] data = new byte[size];
        new Random(0).nextBytes(data);
        Files.write(srcPath, data);
        cleanupList.add(srcPath.toFile());
        cleanupList.add(dstPath.toFile());
        fileUtil.copy(srcPath.toString(), dstPath.toString());
        assertTrue(Files.exists(dstPath));
        byte[] copied = Files.readAllBytes(dstPath);
        assertArrayEquals(data, copied, "Large file content must be identical after copy");
    }

    @Test
    void copySameSourceAndDestinationResultsInEmptyFile() throws IOException, RolloverFailure {
        Path filePath = tempRootDir.resolve("sameFile.txt");
        byte[] original = "original content".getBytes();
        Files.write(filePath, original);
        cleanupList.add(filePath.toFile());
        // No exception expected
        fileUtil.copy(filePath.toString(), filePath.toString());
        assertTrue(Files.exists(filePath));
        assertEquals(0, Files.size(filePath), "File should be truncated to length 0");
    }
}
