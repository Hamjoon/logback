package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtilTest {

    /**
     * Helper that creates a temporary file that will be deleted on JVM exit.
     */
    private File createTempFile() throws IOException {
        File tmp = File.createTempFile("filestoreutil-test-", ".tmp");
        tmp.deleteOnExit();
        return tmp;
    }

    /**
     * Basic positive test – the same File instance is passed for both arguments.
     * Expect the method to return true because a file is always on the same store as itself.
     */
    @Test
    public void testAreOnSameFileStore_SameFileInstance() throws Exception {
        File f = createTempFile();
        assertTrue(FileStoreUtil.areOnSameFileStore(f, f));
    }

    /**
     * Basic positive test – two distinct temporary files that live on the default
     * file system. In typical test environments both files are on the same
     * FileStore, therefore the method should return true.
     */
    @Test
    public void testAreOnSameFileStore_TwoTempFiles() throws Exception {
        File f1 = createTempFile();
        File f2 = createTempFile();
        assertTrue(FileStoreUtil.areOnSameFileStore(f1, f2));
    }

    /**
     * Edge case: the first argument does not exist.
     * The method should throw IllegalArgumentException before trying to access the file store.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_FirstFileDoesNotExist() throws Exception {
        File existing = createTempFile();
        File nonExisting = new File(existing.getParentFile(), "nonexistent-" + System.nanoTime());

        // sanity check – ensure the file really does not exist
        assertFalse(nonExisting.exists());

        FileStoreUtil.areOnSameFileStore(nonExisting, existing);
    }

    /**
     * Edge case: the second argument does not exist.
     * The method should throw IllegalArgumentException before trying to access the file store.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_SecondFileDoesNotExist() throws Exception {
        File existing = createTempFile();
        File nonExisting = new File(existing.getParentFile(), "nonexistent-" + System.nanoTime());

        // sanity check – ensure the file really does not exist
        assertFalse(nonExisting.exists());

        FileStoreUtil.areOnSameFileStore(existing, nonExisting);
    }

    /**
     * Edge case: both arguments are null.
     * A NullPointerException is expected because the implementation calls {@code a.exists()}
     * without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testAreOnSameFileStore_BothNull() throws Exception {
        FileStoreUtil.areOnSameFileStore(null, null);
    }

    /**
     * Edge case: first argument is null, second is a valid existing file.
     * Expect NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testAreOnSameFileStore_FirstNull() throws Exception {
        File existing = createTempFile();
        FileStoreUtil.areOnSameFileStore(null, existing);
    }

    /**
     * Edge case: second argument is null, first is a valid existing file.
     * Expect NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testAreOnSameFileStore_SecondNull() throws Exception {
        File existing = createTempFile();
        FileStoreUtil.areOnSameFileStore(existing, null);
    }

    /**
     * Although triggering a {@link RolloverFailure} without mocking is difficult,
     * we can verify that the method does **not** wrap ordinary IOExceptions
     * when the files exist and the underlying file store can be obtained.
     * This test simply ensures that a normal execution path returns a boolean
     * and never throws {@link RolloverFailure}.
     */
    @Test
    public void testAreOnSameFileStore_NoRolloverFailureOnNormalFiles() throws Exception {
        File f1 = createTempFile();
        File f2 = createTempFile();

        try {
            boolean result = FileStoreUtil.areOnSameFileStore(f1, f2);
            // The result must be true for files on the same default store.
            assertTrue(result);
        } catch (RolloverFailure rf) {
            fail("RolloverFailure should not be thrown for normal files: " + rf.getMessage());
        }
    }
}
