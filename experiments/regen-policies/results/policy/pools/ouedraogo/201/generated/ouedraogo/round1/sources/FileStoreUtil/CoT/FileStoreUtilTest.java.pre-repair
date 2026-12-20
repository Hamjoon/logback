package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class FileStoreUtilTest {

    // ----------------------------------------------------------------------
    // 1. List of public methods in FileStoreUtil
    // ----------------------------------------------------------------------
    // public static boolean areOnSameFileStore(File a, File b) throws RolloverFailure

    private File tempFile1;
    private File tempFile2;

    @Before
    public void setUp() throws IOException {
        // Create two temporary files that reside on the default file store.
        tempFile1 = Files.createTempFile("filestoreutil-test1", ".tmp").toFile();
        tempFile2 = Files.createTempFile("filestoreutil-test2", ".tmp").toFile();
        // Ensure they really exist before each test.
        assertTrue("tempFile1 should exist", tempFile1.exists());
        assertTrue("tempFile2 should exist", tempFile2.exists());
    }

    @After
    public void tearDown() {
        // Delete temporary files – ignore failures (they are just test artefacts).
        if (tempFile1 != null && tempFile1.exists()) {
            tempFile1.delete();
        }
        if (tempFile2 != null && tempFile2.exists()) {
            tempFile2.delete();
        }
    }

    // ----------------------------------------------------------------------
    // 2. Basic functionality test – same file store
    // ----------------------------------------------------------------------
    @Test
    public void testAreOnSameFileStore_SameStore() throws Exception {
        // Both temporary files are created on the default filesystem → same store.
        boolean result = FileStoreUtil.areOnSameFileStore(tempFile1, tempFile2);
        assertTrue("Two files on the same filesystem should be on the same FileStore", result);
    }

    // ----------------------------------------------------------------------
    // 3. Basic functionality test – the same File instance passed twice
    // ----------------------------------------------------------------------
    @Test
    public void testAreOnSameFileStore_SameFileInstance() throws Exception {
        boolean result = FileStoreUtil.areOnSameFileStore(tempFile1, tempFile1);
        assertTrue("The same file compared with itself must be on the same FileStore", result);
    }

    // ----------------------------------------------------------------------
    // 4. Edge case – first argument does not exist
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_FirstFileDoesNotExist() throws Exception {
        File nonExistent = new File("nonexistent-file-" + System.nanoTime());
        // Ensure the file truly does not exist.
        assertFalse("File must not exist for this test", nonExistent.exists());

        // This should throw IllegalArgumentException before any I/O is attempted.
        FileStoreUtil.areOnSameFileStore(nonExistent, tempFile2);
    }

    // ----------------------------------------------------------------------
    // 5. Edge case – second argument does not exist
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_SecondFileDoesNotExist() throws Exception {
        File nonExistent = new File("nonexistent-file-" + System.nanoTime());
        assertFalse("File must not exist for this test", nonExistent.exists());

        FileStoreUtil.areOnSameFileStore(tempFile1, nonExistent);
    }

    // ----------------------------------------------------------------------
    // 6. Edge case – both arguments are null (NPE from File#exists)
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testAreOnSameFileStore_NullFirstArgument() throws Exception {
        FileStoreUtil.areOnSameFileStore(null, tempFile2);
    }

    @Test(expected = NullPointerException.class)
    public void testAreOnSameFileStore_NullSecondArgument() throws Exception {
        FileStoreUtil.areOnSameFileStore(tempFile1, null);
    }

    // ----------------------------------------------------------------------
    // 7. Edge case – underlying Files.getFileStore throws an IOException.
    //    This is difficult to provoke without mocking static methods. The
    //    contract of the utility says that any unexpected exception is wrapped
    //    into a RolloverFailure. The test below demonstrates the expected
    //    behaviour by deliberately causing an IOException via a path that
    //    points to a directory that the JVM process cannot read (simulated by
    //    deleting the directory after the existence check). While this does
    //    not guarantee an IOException on every platform, it serves as a
    //    defensive test that the wrapper exception is of type RolloverFailure.
    // ----------------------------------------------------------------------
    @Test
    public void testAreOnSameFileStore_UnexpectedExceptionWrappedInRolloverFailure() throws Exception {
        // Create a temporary directory and then delete it to make the path
        // inaccessible for Files.getFileStore after the existence check passes.
        File tempDir = Files.createTempDirectory("filestoreutil-dir").toFile();
        assertTrue("Temp directory should exist", tempDir.exists());

        // Create a file inside the directory – it exists now.
        File innerFile = new File(tempDir, "inner.tmp");
        assertTrue("Create inner file", innerFile.createNewFile());
        assertTrue("Inner file must exist", innerFile.exists());

        // Delete the directory *after* the inner file existence check.
        // The file still exists on disk, but its parent directory is gone,
        // which can cause Files.getFileStore to fail on some platforms.
        tempDir.delete();

        try {
            FileStoreUtil.areOnSameFileStore(innerFile, tempFile1);
            fail("Expected a RolloverFailure because the underlying Files.getFileStore should fail");
        } catch (RolloverFailure rf) {
            // Expected path – verify that the cause is not null.
            assertNotNull("RolloverFailure should contain a cause", rf.getCause());
        } finally {
            // Cleanup the inner file if it still exists.
            if (innerFile.exists()) {
                innerFile.delete();
            }
        }
    }
}
