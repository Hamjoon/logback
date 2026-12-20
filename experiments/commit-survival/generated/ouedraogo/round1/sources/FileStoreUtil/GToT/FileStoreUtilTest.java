package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.Assume;

import java.io.File;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link FileStoreUtil}.
 *
 * The tests use real temporary files/directories created on the host file system.
 * No mocking frameworks are used – the tests rely only on the public API of the
 * JDK and the classes supplied in the assignment.
 */
public class FileStoreUtilTest {

    private File tempFileA;
    private File tempFileB;
    private File unreadableDir;

    /**
     * Create two temporary files that are guaranteed to exist on the same
     * {@code FileStore}. They are deleted in {@link #tearDown()}.
     */
    @Before
    public void setUp() throws IOException {
        // Two regular files in the default temporary directory
        tempFileA = File.createTempFile("filestoreutil-a", ".tmp");
        tempFileB = File.createTempFile("filestoreutil-b", ".tmp");

        // A temporary directory that we will later make unreadable (POSIX only)
        Path dirPath = Files.createTempDirectory("filestoreutil-unreadable");
        unreadableDir = dirPath.toFile();
    }

    /**
     * Clean up everything we created.
     */
    @After
    public void tearDown() throws IOException {
        if (tempFileA != null && tempFileA.exists()) {
            tempFileA.delete();
        }
        if (tempFileB != null && tempFileB.exists()) {
            tempFileB.delete();
        }
        if (unreadableDir != null && unreadableDir.exists()) {
            // Restore permissions so the directory can be removed
            try {
                Files.setPosixFilePermissions(unreadableDir.toPath(),
                        PosixFilePermission.values().length > 0 ?
                                PosixFilePermission.fromString("rwxrwxrwx") :
                                Set.of());
            } catch (UnsupportedOperationException ignore) {
                // On Windows the permission fix is not needed
            }
            unreadableDir.delete();
        }
    }

    /**
     * Basic happy‑path test: two existing files on the same file store should
     * return {@code true}.
     */
    @Test
    public void testAreOnSameFileStore_SameStore() throws Exception {
        boolean result = FileStoreUtil.areOnSameFileStore(tempFileA, tempFileB);
        assertTrue("Two temporary files created in the same directory must be on the same FileStore", result);
    }

    /**
     * Verify that a missing first argument produces an {@code IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_MissingFirstFile() throws Exception {
        File missing = new File("this_file_should_not_exist_12345.tmp");
        // Ensure the file truly does not exist
        assertFalse(missing.exists());

        FileStoreUtil.areOnSameFileStore(missing, tempFileA);
    }

    /**
     * Verify that a missing second argument produces an {@code IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_MissingSecondFile() throws Exception {
        File missing = new File("this_file_should_not_exist_98765.tmp");
        assertFalse(missing.exists());

        FileStoreUtil.areOnSameFileStore(tempFileA, missing);
    }

    /**
     * Force an {@code AccessDeniedException} from {@code Files.getFileStore}
     * by making a directory unreadable (POSIX only). The method must wrap the
     * original exception in a {@link RolloverFailure}.
     *
     * This test is skipped on platforms that do not support POSIX file permissions
     * (e.g., Windows).
     */
    @Test
    public void testAreOnSameFileStore_WrapsUnderlyingException() throws Exception {
        // Skip the test if the platform does not support POSIX permissions
        Assume.assumeTrue(Files.getFileStore(unreadableDir.toPath()).supportsFileAttributeView("posix"));

        // Remove all permissions – any attempt to read the FileStore should fail
        Set<PosixFilePermission> noPerms = Set.of();
        Files.setPosixFilePermissions(unreadableDir.toPath(), noPerms);

        // The directory still exists, so the existence checks pass
        assertTrue(unreadableDir.exists());

        try {
            FileStoreUtil.areOnSameFileStore(unreadableDir, tempFileA);
            fail("Expected a RolloverFailure because Files.getFileStore should have thrown an exception");
        } catch (RolloverFailure rf) {
            // The cause should be an AccessDeniedException (or a subclass thereof)
            Throwable cause = rf.getCause();
            assertNotNull("RolloverFailure must have a cause", cause);
            assertTrue("Cause should be an AccessDeniedException or subclass",
                    cause instanceof AccessDeniedException);
        } finally {
            // Restore permissions so the directory can be deleted in tearDown()
            Files.setPosixFilePermissions(unreadableDir.toPath(),
                    PosixFilePermission.fromString("rwxrwxrwx"));
        }
    }

    /**
     * Helper to convert a string like "rwxrwxrwx" to a {@link Set} of
     * {@link PosixFilePermission}. This method is only used inside the test
     * to restore permissions after the failure‑wrapping test.
     */
    private static Set<PosixFilePermission> fromString(String perms) {
        // Simple implementation for the three typical permission groups
        Set<PosixFilePermission> set = java.util.EnumSet.noneOf(PosixFilePermission.class);
        if (perms.charAt(0) == 'r') set.add(PosixFilePermission.OWNER_READ);
        if (perms.charAt(1) == 'w') set.add(PosixFilePermission.OWNER_WRITE);
        if (perms.charAt(2) == 'x') set.add(PosixFilePermission.OWNER_EXECUTE);
        if (perms.charAt(3) == 'r') set.add(PosixFilePermission.GROUP_READ);
        if (perms.charAt(4) == 'w') set.add(PosixFilePermission.GROUP_WRITE);
        if (perms.charAt(5) == 'x') set.add(PosixFilePermission.GROUP_EXECUTE);
        if (perms.charAt(6) == 'r') set.add(PosixFilePermission.OTHERS_READ);
        if (perms.charAt(7) == 'w') set.add(PosixFilePermission.OTHERS_WRITE);
        if (perms.charAt(8) == 'x') set.add(PosixFilePermission.OTHERS_EXECUTE);
        return set;
    }
}
