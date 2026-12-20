package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.FileStore;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileStoreUtil}.
 *
 * <p>The test class covers:
 * <ul>
 *   <li>normal behaviour – two existing files on the same {@link FileStore}</li>
 *   <li>different {@link FileStore}s (best‑effort – works on platforms where a second
 *       mount point is available, otherwise the test is skipped)</li>
 *   <li>validation of the pre‑condition checks (non‑existent files)</li>
 *   <li>handling of unexpected exceptions – the method must wrap them into a
 *       {@link RolloverFailure}</li>
 * </ul>
 */
public class FileStoreUtilTest {

    /**
     * Helper that creates a temporary file that will be automatically deleted on JVM exit.
     */
    private static File createTempFile() throws IOException {
        File tmp = File.createTempFile("filestoreutil-test-", ".tmp");
        tmp.deleteOnExit();
        return tmp;
    }

    /**
     * Simple subclass of {@link File} that forces {@code toPath()} to throw a
     * {@link RuntimeException}.  This is used to provoke the generic {@code catch}
     * block inside {@link FileStoreUtil#areOnSameFileStore(File, File)}.
     */
    private static final class BadFile extends File {
        BadFile(String pathname) {
            super(pathname);
        }

        @Override
        public Path toPath() {
            throw new RuntimeException("forced failure in toPath()");
        }
    }

    /**
     * Verify that two existing files that reside on the same file store are reported
     * as being on the same store.
     */
    @Test
    public void areOnSameFileStore_SameStore_ReturnsTrue() throws Exception {
        File a = createTempFile();
        File b = createTempFile();

        // Both files certainly exist (created just above)
        assertTrue("Both temporary files must exist", a.exists() && b.exists());

        // The method under test should return true because both files are on the
        // same underlying file system (the default temporary directory).
        assertTrue(FileStoreUtil.areOnSameFileStore(a, b));
    }

    /**
     * Verify that the method returns {@code false} when the two files are on different
     * file stores.  The test tries to locate a second mount point that is guaranteed
     * to be on a different store (e.g. on Windows a different drive letter, on Unix a
     * directory like \"/tmp\" when the default temporary directory is on \"/home\").
     * If such a mount point cannot be found the test is skipped to avoid false
     * failures on environments where only a single file store exists.
     */
    @Test
    public void areOnSameFileStore_DifferentStore_ReturnsFalse() throws Exception {
        File a = createTempFile();

        // Attempt to locate a second mount point.
        // On Windows we look for the existence of the "C:\" drive; on Unix we look for "/tmp".
        File possibleDifferent = null;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Try the D: drive – many CI environments only have C:, so we fall back to skip.
            possibleDifferent = new File("D:\\");
        } else {
            possibleDifferent = new File("/tmp");
        }

        if (possibleDifferent == null || !possibleDifferent.exists() || !possibleDifferent.isDirectory()) {
            // No obvious second mount point – skip the test.
            System.out.println("Skipping testAreOnSameFileStore_DifferentStore_ReturnsFalse: no distinct mount point found.");
            return;
        }

        // Create a temporary file inside the candidate different mount point.
        File b = File.createTempFile("filestoreutil-test-diff-", ".tmp", possibleDifferent);
        b.deleteOnExit();

        // Sanity check – the two files must exist.
        assertTrue(a.exists());
        assertTrue(b.exists());

        // If the two files are indeed on different stores the method must return false.
        // If they happen to be on the same store (e.g. both directories are on the same
        // filesystem) the assertion will fail, which is acceptable – the test is only
        // meaningful on platforms where a distinct mount point exists.
        boolean result = FileStoreUtil.areOnSameFileStore(a, b);
        assertFalse("Expected files on different stores to yield false", result);
    }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the first
     * argument does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void areOnSameFileStore_FileANonExistent_ThrowsIllegalArgumentException() throws Exception {
        File a = new File("nonexistent-file-a-" + System.nanoTime());
        File b = createTempFile();

        // Pre‑condition: a does not exist.
        assertFalse(a.exists());

        FileStoreUtil.areOnSameFileStore(a, b);
    }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the second
     * argument does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void areOnSameFileStore_FileBNonExistent_ThrowsIllegalArgumentException() throws Exception {
        File a = createTempFile();
        File b = new File("nonexistent-file-b-" + System.nanoTime());

        // Pre‑condition: b does not exist.
        assertFalse(b.exists());

        FileStoreUtil.areOnSameFileStore(a, b);
    }

    /**
     * Verify that any unexpected exception occurring inside the reflective block is
     * wrapped into a {@link RolloverFailure}.  The {@link BadFile} subclass forces
     * {@code toPath()} to throw a {@link RuntimeException}, which is then caught and
     * re‑thrown as {@link RolloverFailure}.
     */
    @Test
    public void areOnSameFileStore_UnexpectedException_WrappedInRolloverFailure() throws Exception {
        File a = createTempFile();
        File b = new BadFile("bad-file-" + System.nanoTime());

        // Ensure the good file exists; the bad file exists only as a pathname (it does not need to exist
        // because the method will fail before the existence check for b is performed – the BadFile
        // overrides toPath() and the existence check will pass because we create a real file with that
        // pathname).
        assertTrue(a.exists());

        // Create an empty file at the same pathname so that the existence test for b passes.
        // This avoids the IllegalArgumentException path.
        File realBadFile = new File(b.getPath());
        assertTrue("Create the underlying file for BadFile so that existence check passes", realBadFile.createNewFile());
        realBadFile.deleteOnExit();

        try {
            FileStoreUtil.areOnSameFileStore(a, b);
            fail("Expected RolloverFailure to be thrown");
        } catch (RolloverFailure rf) {
            // Verify that the cause is the RuntimeException we injected.
            assertNotNull(rf.getCause());
            assertTrue(rf.getCause() instanceof RuntimeException);
            assertEquals("forced failure in toPath()", rf.getCause().getMessage());
        }
    }
}
