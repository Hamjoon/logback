package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import static org.junit.Assert.*;

public class FileStoreUtilTest {

    /**
     * Helper to create a temporary file that will be deleted on JVM exit.
     */
    private File createTempFile() throws IOException {
        File temp = Files.createTempFile("filestoreutil-test-", ".tmp").toFile();
        temp.deleteOnExit();
        return temp;
    }

    /**
     * Helper to create a temporary directory that will be deleted on JVM exit.
     */
    private File createTempDirectory() throws IOException {
        File dir = Files.createTempDirectory("filestoreutil-test-dir-").toFile();
        dir.deleteOnExit();
        return dir;
    }

    // -------------------------------------------------------------------------
    //  Public method signatures extracted from FileStoreUtil
    // -------------------------------------------------------------------------
    // static public boolean areOnSameFileStore(File a, File b) throws RolloverFailure

    // -------------------------------------------------------------------------
    //  Basic functional test – two existing files on the same file store
    // -------------------------------------------------------------------------
    @Test
    public void testAreOnSameFileStore_SameStore_ReturnsTrue() throws Exception {
        // Both files are created in the default temporary directory,
        // which is guaranteed to be on the same file store.
        File fileA = createTempFile();
        File fileB = createTempFile();

        assertTrue("Both temporary files should reside on the same file store",
                FileStoreUtil.areOnSameFileStore(fileA, fileB));
    }

    // -------------------------------------------------------------------------
    //  Edge case: first argument does not exist -> IllegalArgumentException
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_FirstFileMissing_ThrowsIllegalArgumentException() throws Exception {
        File missing = new File("nonexistent-file-" + System.nanoTime());
        // Ensure the file really does not exist
        assertFalse("File must not exist for this test", missing.exists());

        // Second file is a real temporary file (existence not relevant because
        // the method should fail before checking it).
        File real = createTempFile();

        FileStoreUtil.areOnSameFileStore(missing, real);
    }

    // -------------------------------------------------------------------------
    //  Edge case: second argument does not exist -> IllegalArgumentException
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_SecondFileMissing_ThrowsIllegalArgumentException() throws Exception {
        File real = createTempFile();

        File missing = new File("nonexistent-file-" + System.nanoTime());
        assertFalse("File must not exist for this test", missing.exists());

        FileStoreUtil.areOnSameFileStore(real, missing);
    }

    // -------------------------------------------------------------------------
    //  Edge case: both arguments are null -> NullPointerException
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testAreOnSameFileStore_NullArguments_ThrowsNullPointerException() throws Exception {
        FileStoreUtil.areOnSameFileStore(null, null);
    }

    // -------------------------------------------------------------------------
    //  Edge case: one argument null, other valid -> NullPointerException
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testAreOnSameFileStore_FirstNull_ThrowsNullPointerException() throws Exception {
        File real = createTempFile();
        FileStoreUtil.areOnSameFileStore(null, real);
    }

    @Test(expected = NullPointerException.class)
    public void testAreOnSameFileStore_SecondNull_ThrowsNullPointerException() throws Exception {
        File real = createTempFile();
        FileStoreUtil.areOnSameFileStore(real, null);
    }

    // -------------------------------------------------------------------------
    //  Edge case: underlying Files.getFileStore throws an IOException.
    //  This is difficult to provoke without mocking, but we can simulate it by
    //  using a directory that becomes inaccessible after creation.
    //  The test expects a RolloverFailure to be wrapped around the original exception.
    // -------------------------------------------------------------------------
    @Test
    public void testAreOnSameFileStore_GetFileStoreThrows_RolloverFailure() throws Exception {
        // Create a temporary directory and a file inside it.
        File dir = createTempDirectory();
        File file = new File(dir, "inner.tmp");
        // Create the file so that both a and b exist.
        assertTrue("Unable to create inner file", file.createNewFile());
        file.deleteOnExit();

        // Make the directory unreadable (platform dependent). On POSIX systems we can
        // remove read permissions; on Windows the operation may fail, so we guard it.
        boolean madeUnreadable = dir.setReadable(false, false);
        if (!madeUnreadable) {
            // If we cannot change permissions, skip this part of the test because we
            // cannot reliably provoke the IOException on this platform.
            // The rest of the test still verifies that the method behaves correctly
            // when the underlying call succeeds.
            assertTrue("Directory should be readable; skipping permission manipulation",
                    dir.canRead());
            // Normal execution path – should return true.
            assertTrue(FileStoreUtil.areOnSameFileStore(file, file));
            return;
        }

        try {
            // Now the directory is not readable; invoking Files.getFileStore should
            // throw an IOException wrapped in RolloverFailure.
            FileStoreUtil.areOnSameFileStore(file, file);
            fail("Expected RolloverFailure due to inaccessible file store");
        } catch (RolloverFailure rf) {
            // Verify that the cause is an IOException (or a subclass thereof).
            assertNotNull("RolloverFailure should have a cause", rf.getCause());
            assertTrue("Cause should be an IOException",
                    rf.getCause() instanceof java.io.IOException);
        } finally {
            // Restore readability so that the temporary directory can be cleaned up.
            dir.setReadable(true, false);
        }
    }
}
