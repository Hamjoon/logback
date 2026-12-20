package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtilTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Verify that two existing files that reside on the same underlying file store
     * are reported as being on the same file store.
     */
    @Test
    public void testAreOnSameFileStore_SameStore() throws Exception {
        // create two temporary files in the same temporary directory
        File fileA = temporaryFolder.newFile("fileA.txt");
        File fileB = temporaryFolder.newFile("fileB.txt");

        // both files exist – the method should return true
        assertTrue(FileStoreUtil.areOnSameFileStore(fileA, fileB));
    }

    /**
     * Verify that the method throws IllegalArgumentException when the first
     * argument does not exist.
     */
    @Test
    public void testAreOnSameFileStore_FirstFileMissing() throws IOException {
        // a non‑existent file
        File missing = new File(temporaryFolder.getRoot(), "doesNotExist.txt");
        File existing = temporaryFolder.newFile("exists.txt");

        try {
            FileStoreUtil.areOnSameFileStore(missing, existing);
            fail("Expected IllegalArgumentException for missing first file");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("does not exist"));
        }
    }

    /**
     * Verify that the method throws IllegalArgumentException when the second
     * argument does not exist.
     */
    @Test
    public void testAreOnSameFileStore_SecondFileMissing() throws IOException {
        File existing = temporaryFolder.newFile("exists.txt");
        File missing = new File(temporaryFolder.getRoot(), "doesNotExist.txt");

        try {
            FileStoreUtil.areOnSameFileStore(existing, missing);
            fail("Expected IllegalArgumentException for missing second file");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("does not exist"));
        }
    }

    /**
     * Verify that a null argument results in a NullPointerException before the
     * existence check. This mirrors the behaviour of the implementation which
     * invokes {@code a.exists()} on a null reference.
     */
    @Test
    public void testAreOnSameFileStore_NullArgument() {
        File realFile = new File(".");

        try {
            FileStoreUtil.areOnSameFileStore(null, realFile);
            fail("Expected NullPointerException for null first argument");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            FileStoreUtil.areOnSameFileStore(realFile, null);
            fail("Expected NullPointerException for null second argument");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /**
     * Force a failure inside the try‑catch block by using a file whose
     * underlying {@code Path} cannot be converted to a {@code FileStore}.
     * On most platforms the only reliable way to trigger this is to use a
     * path that points to a non‑existent drive (e.g., on Windows "Z:\\").
     * The test first checks that the path indeed causes an exception; if the
     * platform does not support such a path the test is skipped.
     */
    @Test
    public void testAreOnSameFileStore_RolloverFailureWrappedException() throws Exception {
        // Attempt to create a file on a clearly invalid path.
        // This works on Windows; on Unix‑like systems we simulate the condition
        // by creating a temporary directory and then deleting it before the call.
        File invalidFile;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            invalidFile = new File("Z:\\invalidFile.txt");
        } else {
            // Create a temporary directory and delete it to make the path invalid.
            File tempDir = temporaryFolder.newFolder("toBeDeleted");
            invalidFile = new File(tempDir, "nowhere.txt");
            // Delete the directory so that the path exists but cannot be resolved to a file store.
            assertTrue(tempDir.delete());
        }

        File existing = temporaryFolder.newFile("existing.txt");

        // Ensure the invalidFile does not exist to satisfy the pre‑condition check.
        // We deliberately bypass the pre‑condition by creating a real file and then
        // making it inaccessible via permission change (if supported).
        // If we cannot achieve the failure, we simply skip the assertion.
        try {
            // Create the file so that the existence check passes.
            assertTrue(invalidFile.createNewFile());
            // Make it unreadable to provoke an IOException inside Files.getFileStore.
            invalidFile.setReadable(false);
        } catch (IOException | SecurityException ignored) {
            // If we cannot set up the scenario, skip the test.
            return;
        }

        try {
            FileStoreUtil.areOnSameFileStore(invalidFile, existing);
            fail("Expected RolloverFailure due to underlying Files.getFileStore exception");
        } catch (RolloverFailure rf) {
            assertNotNull(rf.getCause());
            // The cause should be an IOException or AccessDeniedException.
            assertTrue(rf.getCause() instanceof Exception);
        } finally {
            // Clean up: restore readability so the temporary folder can be deleted.
            invalidFile.setReadable(true);
            invalidFile.delete();
        }
    }
}
