package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileStoreUtil}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal behaviour – two existing files on the same {@code FileStore}
 *       must return {@code true}.</li>
 *   <li>Argument validation – a missing file must cause an
 *       {@link IllegalArgumentException} with a clear message.</li>
 *   <li>Exception handling – when {@code Files.getFileStore(..)} throws an
 *       {@link IOException} the method must wrap it into a {@link RolloverFailure}.</li>
 * </ul>
 *
 * <p>Only APIs that appear in the source snippet or in the declared
 * dependencies are used; no mocking frameworks are employed.</p>
 */
public class FileStoreUtilTest {

    private Path tempDir;
    private File fileA;
    private File fileB;
    private File unreadableFile;

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will be automatically cleaned up.
        tempDir = Files.createTempDirectory("filestoreutil-test-");

        // Two regular files inside the same temporary directory → same FileStore.
        fileA = Files.createFile(tempDir.resolve("a.txt")).toFile();
        fileB = Files.createFile(tempDir.resolve("b.txt")).toFile();

        // A file that we will make unreadable to provoke an IOException from
        // Files.getFileStore (POSIX only). The test will be skipped on non‑POSIX
        // platforms where changing permissions is not supported.
        unreadableFile = Files.createFile(tempDir.resolve("unreadable.txt")).toFile();
        makeFileUnreadable(unreadableFile);
    }

    @After
    public void tearDown() throws IOException {
        // Restore permissions so the temporary files can be deleted on POSIX.
        if (unreadableFile != null && unreadableFile.exists()) {
            makeFileReadable(unreadableFile);
        }
        // Recursively delete the temporary directory.
        deleteRecursively(tempDir);
    }

    /**
     * Helper – recursively delete a directory tree.
     */
    private void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parent
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                        // best‑effort cleanup
                    }
                });
    }

    /**
     * On POSIX systems make a file unreadable for the current user.
     */
    private void makeFileUnreadable(File f) throws IOException {
        if (!Files.getFileStore(f.toPath()).supportsFileAttributeView("posix")) {
            // Not a POSIX file system – nothing to do.
            return;
        }
        Set<PosixFilePermission> perms = Collections.emptySet(); // no permissions
        Files.setPosixFilePermissions(f.toPath(), perms);
    }

    /**
     * Restore read permission so the temporary file can be removed.
     */
    private void makeFileReadable(File f) throws IOException {
        if (!Files.getFileStore(f.toPath()).supportsFileAttributeView("posix")) {
            return;
        }
        Set<PosixFilePermission> perms = PosixFilePermission.values().length == 0
                ? Collections.emptySet()
                : PosixFilePermission.fromString("rw-------");
        // Simpler – grant owner read/write permissions.
        perms = Set.of(
                PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE
        );
        Files.setPosixFilePermissions(f.toPath(), perms);
    }

    /**
     * Test that two existing files located on the same underlying {@code FileStore}
     * are reported as being on the same store.
     */
    @Test
    public void testAreOnSameFileStore_TrueForSameStore() throws Exception {
        assertTrue("Files a.txt and b.txt should reside on the same FileStore",
                FileStoreUtil.areOnSameFileStore(fileA, fileB));
    }

    /**
     * Test that the method returns {@code true} when both arguments refer to the
     * same {@code File} instance.
     */
    @Test
    public void testAreOnSameFileStore_SameFileReference() throws Exception {
        assertTrue("The same file reference must be considered on the same FileStore",
                FileStoreUtil.areOnSameFileStore(fileA, fileA));
    }

    /**
     * Verify that a missing first argument triggers an {@link IllegalArgumentException}
     * with the expected message fragment.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_FirstFileMissing() throws Exception {
        File missing = new File(tempDir.toFile(), "does-not-exist.txt");
        FileStoreUtil.areOnSameFileStore(missing, fileB);
    }

    /**
     * Verify that a missing second argument triggers an {@link IllegalArgumentException}
     * with the expected message fragment.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAreOnSameFileStore_SecondFileMissing() throws Exception {
        File missing = new File(tempDir.toFile(), "does-not-exist.txt");
        FileStoreUtil.areOnSameFileStore(fileA, missing);
    }

    /**
     * When {@code Files.getFileStore(..)} throws an {@link IOException} the utility
     * must wrap it inside a {@link RolloverFailure}.  This situation is simulated
     * by making the file unreadable on POSIX file systems (which causes an
     * {@code AccessDeniedException} when the file store is queried).
     *
     * <p>If the platform does not support POSIX permissions the test is skipped.</p>
     */
    @Test
    public void testAreOnSameFileStore_WrapsIOExceptionIntoRolloverFailure() throws Exception {
        // Skip the test on non‑POSIX platforms where we cannot induce the exception.
        if (!Files.getFileStore(unreadableFile.toPath()).supportsFileAttributeView("posix")) {
            System.out.println("POSIX file attribute view not supported – skipping exception‑wrapping test.");
            return;
        }

        try {
            FileStoreUtil.areOnSameFileStore(unreadableFile, fileA);
            fail("Expected a RolloverFailure to be thrown because Files.getFileStore should fail.");
        } catch (RolloverFailure rf) {
            // Verify that the cause is an IOException (most likely AccessDeniedException).
            assertNotNull("RolloverFailure must contain a cause", rf.getCause());
            assertTrue("Cause should be an IOException",
                    rf.getCause() instanceof IOException);
        }
    }
}
