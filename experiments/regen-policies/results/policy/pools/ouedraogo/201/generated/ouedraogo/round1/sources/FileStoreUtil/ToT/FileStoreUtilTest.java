package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.Assert.*;

public class FileStoreUtilTest {

    private File tempFileA;
    private File tempFileB;
    private File tempDirDifferentStore; // used only if a different store can be found

    /**
     * Helper that creates a temporary file that will be deleted on JVM exit.
     */
    private File createTempFile() throws IOException {
        Path p = Files.createTempFile("filestoreutil-test-" + UUID.randomUUID(), ".tmp");
        File f = p.toFile();
        f.deleteOnExit();
        return f;
    }

    /**
     * Helper that creates a temporary directory that will be deleted on JVM exit.
     */
    private File createTempDirectory() throws IOException {
        Path p = Files.createTempDirectory("filestoreutil-test-" + UUID.randomUUID());
        File d = p.toFile();
        d.deleteOnExit();
        return d;
    }

    @Before
    public void setUp() throws IOException {
        // Two regular files – they will be on the same file store on any normal system.
        tempFileA = createTempFile();
        tempFileB = createTempFile();

        // Attempt to locate a different file store.
        // Many CI environments have only one file store, so this is optional.
        // We try to create a temporary directory under the system's temporary folder
        // and compare its file store with the one of tempFileA; if they differ we keep it,
        // otherwise we set the variable to null and the corresponding test will be skipped.
        File possibleDifferent = createTempDirectory();
        boolean different = !Files.getFileStore(tempFileA.toPath())
                .equals(Files.getFileStore(possibleDifferent.toPath()));
        if (different) {
            tempDirDifferentStore = possibleDifferent;
        } else {
            // Not a different store – clean up and mark as unavailable
            possibleDifferent.delete();
            tempDirDifferentStore = null;
        }
    }

    @After
    public void tearDown() {
        if (tempFileA != null && tempFileA.exists()) {
            tempFileA.delete();
        }
        if (tempFileB != null && tempFileB.exists()) {
            tempFileB.delete();
        }
        if (tempDirDifferentStore != null && tempDirDifferentStore.exists()) {
            tempDirDifferentStore.delete();
        }
    }

    /**
     * Normal case – both files exist and are on the same file store.
     */
    @Test
    public void testAreOnSameFileStore_ReturnsTrueWhenSameStore() throws Exception {
        assertTrue("Both temporary files should be on the same file store",
                FileStoreUtil.areOnSameFileStore(tempFileA, tempFileB));
    }

    /**
     * Edge case – both files exist but reside on different file stores.
     * This test is executed only when the test environment actually provides
     * more than one file store (e.g., a separate mounted volume).
     */
    @Test
    public void testAreOnSameFileStore_ReturnsFalseWhenDifferentStore() throws Exception {
        Assume.assumeTrue("Skipping test – environment does not have multiple file stores",
                tempDirDifferentStore != null);
        // Use a file inside the different store directory
        File fileOnDifferentStore = new File(tempDirDifferentStore, "different.tmp");
        assertTrue("Failed to create file on the different store", fileOnDifferentStore.createNewFile());
        fileOnDifferentStore.deleteOnExit();

        boolean result = FileStoreUtil.areOnSameFileStore(tempFileA, fileOnDifferentStore);
        assertFalse("Files on different stores should return false", result);
    }

    /**
     * Error scenario – first argument does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_ThrowsWhenFirstFileMissing() throws Exception {
        File missing = new File("nonexistent-" + UUID.randomUUID() + ".tmp");
        // Ensure the file truly does not exist
        assertFalse(missing.exists());

        FileStoreUtil.areOnSameFileStore(missing, tempFileB);
    }

    /**
     * Error scenario – second argument does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_ThrowsWhenSecondFileMissing() throws Exception {
        File missing = new File("nonexistent-" + UUID.randomUUID() + ".tmp");
        assertFalse(missing.exists());

        FileStoreUtil.areOnSameFileStore(tempFileA, missing);
    }

    /**
     * Simulate an unexpected exception from {@link java.nio.file.Files#getFileStore(Path)}.
     * By revoking read permissions on the file we can provoke an {@link AccessDeniedException},
     * which is then wrapped into a {@link RolloverFailure}.
     */
    @Test
    public void testAreOnSameFileStore_WrapsUnexpectedExceptionInRolloverFailure() throws Exception {
        // Make tempFileA unreadable (platform dependent – works on Unix-like systems)
        boolean permissionChanged = tempFileA.setReadable(false, false);
        Assume.assumeTrue("Cannot change file permissions – skipping permission‑related test", permissionChanged);

        try {
            FileStoreUtil.areOnSameFileStore(tempFileA, tempFileB);
            fail("Expected RolloverFailure due to AccessDeniedException");
        } catch (RolloverFailure e) {
            // Verify that the cause is indeed an AccessDeniedException (or a subclass thereof)
            assertTrue("Root cause should be an AccessDeniedException",
                    e.getCause() instanceof AccessDeniedException);
        } finally {
            // Restore permissions so that @After can delete the file
            tempFileA.setReadable(true, false);
        }
    }
}
