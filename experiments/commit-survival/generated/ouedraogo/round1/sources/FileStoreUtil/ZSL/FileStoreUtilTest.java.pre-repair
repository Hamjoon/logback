package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.After;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtilTest {

    private File tempFileA;
    private File tempFileB;

    /**
     * Helper that creates a temporary file and ensures it is deleted after the test.
     */
    private File createTempFile(String prefix) throws IOException {
        File f = File.createTempFile(prefix, ".tmp");
        // Mark for deletion on JVM exit as a safety net
        f.deleteOnExit();
        return f;
    }

    /**
     * Clean up any temporary files that might have been created during a test.
     */
    @After
    public void tearDown() {
        if (tempFileA != null && tempFileA.exists()) {
            tempFileA.delete();
        }
        if (tempFileB != null && tempFileB.exists()) {
            tempFileB.delete();
        }
        tempFileA = null;
        tempFileB = null;
    }

    /**
     * Verify that two existing files that reside on the same underlying file store
     * are reported as being on the same file store.
     */
    @Test
    public void testAreOnSameFileStore_SameStore_ReturnsTrue() throws Exception {
        tempFileA = createTempFile("storeA");
        tempFileB = createTempFile("storeB");

        // Both files exist; they should be on the same default file store.
        boolean result = FileStoreUtil.areOnSameFileStore(tempFileA, tempFileB);
        assertTrue("Expected files to be on the same file store", result);
    }

    /**
     * Verify that the method returns true when the same File instance is passed for both
     * parameters. This also exercises the early existence checks.
     */
    @Test
    public void testAreOnSameFileStore_SameFile_ReturnsTrue() throws Exception {
        tempFileA = createTempFile("single");
        // Pass the same File object for both arguments
        boolean result = FileStoreUtil.areOnSameFileStore(tempFileA, tempFileA);
        assertTrue("Expected the same file to be on the same file store", result);
    }

    /**
     * Verify that an IllegalArgumentException is thrown when the first argument does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_FirstFileDoesNotExist_ThrowsIAE() throws Exception {
        // Create a real file for the second argument
        tempFileB = createTempFile("existent");
        // Construct a File object that does not exist on disk
        File nonExistent = new File("nonexistent_file_12345.tmp");
        // Ensure the file truly does not exist
        assertFalse("Precondition failed: file should not exist", nonExistent.exists());

        // This should throw IllegalArgumentException before any I/O is attempted
        FileStoreUtil.areOnSameFileStore(nonExistent, tempFileB);
    }

    /**
     * Verify that an IllegalArgumentException is thrown when the second argument does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_SecondFileDoesNotExist_ThrowsIAE() throws Exception {
        // Create a real file for the first argument
        tempFileA = createTempFile("existent");
        // Construct a File object that does not exist on disk
        File nonExistent = new File("nonexistent_file_54321.tmp");
        // Ensure the file truly does not exist
        assertFalse("Precondition failed: file should not exist", nonExistent.exists());

        // This should throw IllegalArgumentException before any I/O is attempted
        FileStoreUtil.areOnSameFileStore(tempFileA, nonExistent);
    }

    /**
     * Verify that a RolloverFailure is wrapped around any unexpected exception
     * thrown by the underlying NIO APIs. This test forces an exception by
     * passing a directory that the test process does not have permission to read.
     *
     * Note: On most platforms the temporary directory used by the JVM is readable,
     * so we create a directory and then remove read permissions (where supported).
     * If the platform does not support permission changes, the test will be skipped.
     */
    @Test
    public void testAreOnSameFileStore_UnexpectedException_WrappedInRolloverFailure() throws Exception {
        // Create two temporary files that will be used as placeholders
        tempFileA = createTempFile("permA");
        tempFileB = createTempFile("permB");

        // Create a directory and revoke read permissions (POSIX only)
        File restrictedDir = new File(System.getProperty("java.io.tmpdir"), "restrictedDir_" + System.nanoTime());
        assertTrue("Failed to create restricted directory", restrictedDir.mkdir());
        restrictedDir.deleteOnExit();

        // Attempt to make the directory unreadable; if not supported, skip the test
        boolean permissionChanged = restrictedDir.setReadable(false, false);
        if (!permissionChanged) {
            // Clean up and exit early; the environment does not allow permission changes.
            restrictedDir.delete();
            return;
        }

        // The File objects now point to existing files, but the underlying Files.getFileStore
        // call will attempt to access the file system metadata of the parent directory.
        // The lack of read permission should cause an IOException which the utility
        // should wrap in a RolloverFailure.
        try {
            FileStoreUtil.areOnSameFileStore(tempFileA, tempFileB);
            fail("Expected a RolloverFailure due to permission issue");
        } catch (RolloverFailure e) {
            // Verify that the cause is an IOException (or a subclass)
            assertNotNull("RolloverFailure should have a cause", e.getCause());
            assertTrue("Cause should be an IOException or subclass",
                    e.getCause() instanceof java.io.IOException);
        } finally {
            // Restore permissions so the temporary directory can be deleted cleanly
            restrictedDir.setReadable(true, false);
            restrictedDir.delete();
        }
    }
}
