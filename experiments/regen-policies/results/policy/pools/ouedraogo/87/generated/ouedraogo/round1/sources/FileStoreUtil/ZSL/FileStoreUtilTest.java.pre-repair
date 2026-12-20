package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;

import static org.junit.Assert.*;

public class FileStoreUtilTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Helper that creates two temporary files that are guaranteed to reside on the same
     * underlying {@link java.nio.file.FileStore}. The method returns the two {@link File}
     * objects for use in the test.
     */
    private File[] createTwoTempFilesOnSameStore() throws IOException {
        File file1 = temporaryFolder.newFile("file1.tmp");
        File file2 = temporaryFolder.newFile("file2.tmp");
        // sanity check – both files must exist
        assertTrue(file1.exists());
        assertTrue(file2.exists());
        return new File[]{file1, file2};
    }

    /**
     * Positive test – both files exist and are on the same file store.
     * The method should return {@code true}.
     */
    @Test
    public void testAreOnSameFileStore_BothExist_SameStore() throws Exception {
        File[] files = createTwoTempFilesOnSameStore();
        File a = files[0];
        File b = files[1];

        boolean result = FileStoreUtil.areOnSameFileStore(a, b);
        assertTrue("Expected files to be on the same file store", result);
    }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the first argument
     * does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_FirstFileDoesNotExist() throws Exception {
        // create a real file for the second argument
        File existing = temporaryFolder.newFile("exists.tmp");
        // create a File object that points to a non‑existent location
        File nonExisting = new File(temporaryFolder.getRoot(), "doesNotExist.tmp");
        assertFalse("File should not exist before the test", nonExisting.exists());

        // This call must throw IllegalArgumentException before any I/O on the second file occurs
        FileStoreUtil.areOnSameFileStore(nonExisting, existing);
    }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the second argument
     * does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_SecondFileDoesNotExist() throws Exception {
        File existing = temporaryFolder.newFile("exists.tmp");
        File nonExisting = new File(temporaryFolder.getRoot(), "doesNotExist.tmp");
        assertFalse("File should not exist before the test", nonExisting.exists());

        FileStoreUtil.areOnSameFileStore(existing, nonExisting);
    }

    /**
     * Simulate a failure inside the reflective block (e.g., an {@link java.io.IOException})
     * by making the file unreadable. On POSIX compliant systems we can remove all permissions
     * from the file's parent directory, which forces {@link Files#getFileStore(Path)} to throw
     * an {@link AccessDeniedException}. The utility method must wrap this exception in a
     * {@link RolloverFailure}.
     *
     * This test is skipped on platforms that do not support POSIX file permissions.
     */
    @Test
    public void testAreOnSameFileStore_IOExceptionWrappedInRolloverFailure() throws Exception {
        // Create a temporary file that we will later make inaccessible.
        File file = temporaryFolder.newFile("inaccessible.tmp");
        assertTrue("File must exist for the test", file.exists());

        // Attempt to remove all permissions from the file's parent directory.
        // This works on POSIX compliant file systems (Linux, macOS). On Windows the operation
        // is a no‑op, so we guard the test with a runtime check.
        Path parentDir = file.getParentFile().toPath();
        boolean posixSupported = Files.getFileStore(parentDir).supportsFileAttributeView("posix");
        if (!posixSupported) {
            // The environment does not support POSIX permissions – we cannot reliably provoke
            // an IOException. The test is considered passed because the main functionality
            // (existence checks) is already covered by other tests.
            System.out.println("POSIX file attribute view not supported – skipping permission‑based failure test.");
            return;
        }

        // Remove all permissions from the directory containing the file.
        Set<PosixFilePermission> noPerms = java.util.Collections.emptySet();
        Files.setPosixFilePermissions(parentDir, noPerms);

        try {
            FileStoreUtil.areOnSameFileStore(file, file);
            fail("Expected a RolloverFailure due to inability to obtain the FileStore");
        } catch (RolloverFailure e) {
            // Verify that the cause is an AccessDeniedException (or a subclass thereof).
            assertTrue("Cause should be an AccessDeniedException or subclass",
                    e.getCause() instanceof AccessDeniedException);
        } finally {
            // Restore permissions so that the temporary folder can be cleaned up by JUnit.
            Set<PosixFilePermission> readWrite = java.util.EnumSet.of(
                    PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE,
                    PosixFilePermission.OWNER_EXECUTE);
            Files.setPosixFilePermissions(parentDir, readWrite);
        }
    }
}
