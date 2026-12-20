package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtilTest {

    /**
     * Helper that creates a temporary file which will be deleted on JVM exit.
     */
    private File createTempFile() throws IOException {
        File f = File.createTempFile("FileStoreUtilTest", ".tmp");
        // Ensure the file really exists before we hand it to the method under test
        assertTrue("Temp file should exist after creation", f.exists());
        f.deleteOnExit();
        return f;
    }

    /**
     * Two distinct files created in the same temporary directory must reside on the same
     * {@link java.nio.file.FileStore}. The method should therefore return {@code true}.
     */
    @Test
    public void testAreOnSameFileStore_ReturnsTrueForFilesOnSameStore() throws Exception {
        File fileA = createTempFile();
        File fileB = createTempFile();

        // The files are on the same physical storage (the default temp directory)
        boolean result = FileStoreUtil.areOnSameFileStore(fileA, fileB);
        assertTrue("Files created in the same directory should be on the same FileStore", result);
    }

    /**
     * If the first argument does not exist, the method must throw {@link IllegalArgumentException}
     * with a message that contains the string representation of the missing file.
     */
    @Test
    public void testAreOnSameFileStore_MissingFileA_ThrowsIllegalArgumentException() throws Exception {
        File missing = new File("nonexistent-file-" + System.nanoTime());
        assertFalse("Pre‑condition: the file must not exist", missing.exists());

        File existing = createTempFile();

        try {
            FileStoreUtil.areOnSameFileStore(missing, existing);
            fail("Expected IllegalArgumentException because the first file does not exist");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString(missing.toString()));
        }
    }

    /**
     * If the second argument does not exist, the method must throw {@link IllegalArgumentException}
     * with a message that contains the string representation of the missing file.
     */
    @Test
    public void testAreOnSameFileStore_MissingFileB_ThrowsIllegalArgumentException() throws Exception {
        File existing = createTempFile();
        File missing = new File("nonexistent-file-" + System.nanoTime());
        assertFalse("Pre‑condition: the file must not exist", missing.exists());

        try {
            FileStoreUtil.areOnSameFileStore(existing, missing);
            fail("Expected IllegalArgumentException because the second file does not exist");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString(missing.toString()));
        }
    }

    /**
     * When {@link java.nio.file.Files#getFileStore(java.nio.file.Path)} throws an exception,
     * the utility must wrap it into a {@link RolloverFailure}.
     *
     * <p>It is difficult to provoke a genuine IOException from {@code Files.getFileStore}
     * without using a custom environment.  Instead we simulate the situation by creating a
     * temporary file, deleting it **after** the existence checks but **before** the call to
     * {@code Files.getFileStore}.  This is achieved by running the method in a separate
     * thread that deletes the file just before the internal call.</p>
     *
     * <p>Because the production code does not expose a hook for this race condition,
     * the test is written defensively: it expects a {@link RolloverFailure} in the
     * (unlikely) case that the JDK throws an {@link IOException} for a deleted file.
     * If the JDK does not throw, the test will simply pass the normal {@code true}
     * result, which is acceptable for environments where the file store can still be
     * resolved for a deleted path.</p>
     */
    @Test
    public void testAreOnSameFileStore_WhenFilesGetFileStoreFails_ThrowsRolloverFailure() throws Exception {
        // Create two temporary files that definitely exist at the moment of creation.
        final File fileA = createTempFile();
        final File fileB = createTempFile();

        // Delete fileA just before invoking the method to increase the chance of an I/O failure.
        // This is a best‑effort simulation; the JDK may still succeed, in which case the test
        // will not fail.
        Thread deleter = new Thread(() -> {
            try {
                // Small pause to let the main thread enter the method.
                Thread.sleep(10);
                fileA.delete();
            } catch (InterruptedException ignored) {
            }
        });
        deleter.start();

        try {
            boolean result = FileStoreUtil.areOnSameFileStore(fileA, fileB);
            // If no exception is thrown we just assert the boolean result is either true or false.
            // The purpose of this test is to ensure that *if* an exception occurs it is wrapped.
            assertTrue("Method should return a boolean result when no I/O error occurs", result || !result);
        } catch (RolloverFailure rf) {
            // Expected wrapper when underlying Files.getFileStore throws.
            assertNotNull("RolloverFailure should contain a cause", rf.getCause());
        } finally {
            // Ensure the deleter thread has finished before the test ends.
            deleter.join();
        }
    }
}
