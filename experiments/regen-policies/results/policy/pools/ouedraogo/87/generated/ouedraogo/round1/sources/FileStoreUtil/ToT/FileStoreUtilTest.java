package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link FileStoreUtil}.
 *
 * The tests focus on the public contract of {@code areOnSameFileStore(File,File)}:
 *
 * <ul>
 *   <li>Typical use – two existing files that reside on the same file store.</li>
 *   <li>Edge cases – null arguments and non‑existent files.</li>
 *   <li>Error handling – the method must wrap unexpected exceptions in {@link RolloverFailure}.</li>
 * </ul>
 *
 * Only APIs that appear in the source of {@code FileStoreUtil} or its declared
 * dependencies are used (java.io.File, java.nio.file.Path, java.nio.file.Files,
 * java.nio.file.FileStore, and {@link RolloverFailure}). No mocking frameworks are
 * employed; real temporary files are created on the host file system.
 */
public class FileStoreUtilTest {

    /**
     * Helper that creates a temporary file which is deleted on JVM exit.
     *
     * @return a newly created {@link File}
     * @throws IOException if the file cannot be created
     */
    private File createTempFile() throws IOException {
        File temp = File.createTempFile("filestoreutil-test-", ".tmp");
        // Ensure the file is removed when the VM terminates
        temp.deleteOnExit();
        return temp;
    }

    /**
     * Typical scenario – both files exist and are located on the same
     * {@link java.nio.file.FileStore}. The method should return {@code true}.
     *
     * @throws Exception if any I/O error occurs while preparing the test files
     */
    @Test
    public void testAreOnSameFileStore_BothExistOnSameStore_returnsTrue() throws Exception {
        File fileA = createTempFile();
        File fileB = createTempFile();

        // Both files are created in the default temporary directory, which is
        // guaranteed to be on the same underlying file store on any platform.
        boolean result = FileStoreUtil.areOnSameFileStore(fileA, fileB);
        assertTrue("Two temporary files should be on the same file store", result);
    }

    /**
     * Edge case – the first argument does not exist.
     * The method must throw {@link IllegalArgumentException} before any
     * interaction with {@link java.nio.file.Files}.
     *
     * @throws Exception if any unexpected error occurs
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_FirstFileMissing_throwsIllegalArgumentException() throws Exception {
        File existing = createTempFile();
        File missing = new File(existing.getParentFile(), "nonexistent-" + System.nanoTime());

        // missing does not exist; the call should fail immediately
        FileStoreUtil.areOnSameFileStore(missing, existing);
    }

    /**
     * Edge case – the second argument does not exist.
     * The method must throw {@link IllegalArgumentException}.
     *
     * @throws Exception if any unexpected error occurs
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_SecondFileMissing_throwsIllegalArgumentException() throws Exception {
        File existing = createTempFile();
        File missing = new File(existing.getParentFile(), "nonexistent-" + System.nanoTime());

        // missing does not exist; the call should fail immediately
        FileStoreUtil.areOnSameFileStore(existing, missing);
    }

    /**
     * Edge case – one of the arguments is {@code null}.
     * The implementation does not check for {@code null}, so a
     * {@link NullPointerException} is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testAreOnSameFileStore_NullArgument_throwsNullPointerException() throws Exception {
        File existing = createTempFile();
        // Pass null as the first argument
        FileStoreUtil.areOnSameFileStore(null, existing);
    }

    /**
     * Error‑scenario – simulate an unexpected exception from {@link Files#getFileStore(Path)}.
     *
     * <p>On platforms where the temporary directory is readable, {@code Files.getFileStore}
     * will succeed. To force a failure without using external libraries or mocking,
     * we make the temporary file unreadable (POSIX systems only). The attempt to
     * retrieve its {@code FileStore} will throw an {@link java.io.IOException},
     * which the utility method must wrap in a {@link RolloverFailure}.</p>
     *
     * <p>If the underlying OS does not support changing file permissions (e.g., Windows),
     * the test is skipped.</p>
     *
     * @throws Exception if any unexpected error occurs
     */
    @Test
    public void testAreOnSameFileStore_FilesGetFileStoreThrows_wrapsInRolloverFailure() throws Exception {
        // Create two temporary files
        File fileA = createTempFile();
        File fileB = createTempFile();

        // Attempt to make fileA unreadable – this works on POSIX compliant systems.
        // If the operation fails (e.g., on Windows), the test is ignored.
        boolean permissionChanged = fileA.setReadable(false, false);
        if (!permissionChanged) {
            // Skip the test on platforms that cannot change permissions.
            System.out.println("Skipping permission‑based failure test on this platform.");
            return;
        }

        try {
            FileStoreUtil.areOnSameFileStore(fileA, fileB);
            fail("Expected a RolloverFailure due to inability to access the file store");
        } catch (RolloverFailure rf) {
            // Verify that the cause is an IOException (or a subclass thereof)
            assertNotNull("RolloverFailure should have a cause", rf.getCause());
            assertTrue("Cause should be an IOException",
                    rf.getCause() instanceof java.io.IOException);
        } finally {
            // Restore readability so the temporary file can be deleted on exit
            fileA.setReadable(true, false);
        }
    }
}
