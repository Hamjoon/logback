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
     * Verify that two existing files located on the same underlying file store
     * are reported as being on the same file store.
     */
    @Test
    public void testAreOnSameFileStore_SameStore() throws Exception {
        // create two temporary files in the same temporary directory
        File fileA = temporaryFolder.newFile("a.txt");
        File fileB = temporaryFolder.newFile("b.txt");

        // both files exist – the method should return true
        assertTrue("Files on the same file store should be considered equal",
                FileStoreUtil.areOnSameFileStore(fileA, fileB));
    }

    /**
     * Verify that the method throws {@link IllegalArgumentException}
     * when the first argument does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_FirstFileDoesNotExist() throws Exception {
        // a real temporary file that we delete immediately
        File existent = temporaryFolder.newFile("existent.txt");
        File nonExistent = new File(temporaryFolder.getRoot(), "doesNotExist.txt");

        // ensure the file really does not exist
        assertFalse("Pre‑condition: file must not exist", nonExistent.exists());

        // invoke – should throw IllegalArgumentException for the missing first file
        FileStoreUtil.areOnSameFileStore(nonExistent, existent);
    }

    /**
     * Verify that the method throws {@link IllegalArgumentException}
     * when the second argument does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_SecondFileDoesNotExist() throws Exception {
        File existent = temporaryFolder.newFile("existent.txt");
        File nonExistent = new File(temporaryFolder.getRoot(), "doesNotExist.txt");

        assertFalse("Pre‑condition: file must not exist", nonExistent.exists());

        // invoke – should throw IllegalArgumentException for the missing second file
        FileStoreUtil.areOnSameFileStore(existent, nonExistent);
    }

    /**
     * Verify that the exception message contains the problematic file name.
     */
    @Test
    public void testAreOnSameFileStore_ExceptionMessageContainsFileName() {
        File existent = null;
        File missing = new File("nonexistent.file");
        try {
            existent = temporaryFolder.newFile("existent.txt");
            FileStoreUtil.areOnSameFileStore(existent, missing);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            // The message should reference the missing file
            assertTrue("Exception message should contain the missing file path",
                    e.getMessage().contains(missing.toString()));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /**
     * Attempt to provoke a {@link RolloverFailure} by making a file unreadable.
     * On platforms where the unreadable state triggers an {@link java.io.IOException}
     * from {@code Files.getFileStore}, the method should wrap it in a
     * {@link RolloverFailure}. If the platform does not throw, the test will
     * simply verify normal operation.
     */
    @Test
    public void testAreOnSameFileStore_RolloverFailureWrapping() throws IOException {
        File fileA = temporaryFolder.newFile("a.txt");
        File fileB = temporaryFolder.newFile("b.txt");

        // Try to make the files unreadable – this may cause an IOException on some OSes
        boolean madeUnreadableA = fileA.setReadable(false);
        boolean madeUnreadableB = fileB.setReadable(false);

        // If we could not change the permission, skip the special verification
        if (!madeUnreadableA || !madeUnreadableB) {
            // simply ensure the method still works (returns true)
            assertTrue(FileStoreUtil.areOnSameFileStore(fileA, fileB));
            return;
        }

        try {
            // The call is expected to fail with a RolloverFailure on platforms
            // that enforce read permission for Files.getFileStore.
            FileStoreUtil.areOnSameFileStore(fileA, fileB);
            // If no exception is thrown, the method behaved like a normal case.
            // We still assert that the return value is true.
            assertTrue(FileStoreUtil.areOnSameFileStore(fileA, fileB));
        } catch (RolloverFailure rf) {
            // Verify that the cause is an IOException (or subclass)
            assertNotNull("RolloverFailure should have a cause", rf.getCause());
            assertTrue("Cause should be an IOException",
                    rf.getCause() instanceof java.io.IOException);
        } finally {
            // restore permissions so the temporary folder can be cleaned up
            fileA.setReadable(true);
            fileB.setReadable(true);
        }
    }
}
