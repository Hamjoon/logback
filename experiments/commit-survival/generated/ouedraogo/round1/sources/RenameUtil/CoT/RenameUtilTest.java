package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RenameUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal behaviour (successful rename, rename with missing parent directories, rename‑by‑copy)</li>
 *   <li>Edge cases (same source‑target, non‑existent source, null arguments)</li>
 *   <li>Exception handling (RolloverFailure when source does not exist)</li>
 *   <li>toString contract</li>
 * </ul>
 *
 * All temporary files/directories are created under {@code java.io.tmpdir} and
 * cleaned up after each test.
 */
public class RenameUtilTest {

    private RenameUtil renameUtil;
    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        renameUtil = new RenameUtil();          // ContextAwareBase can be used without a Context
        tempDir = Files.createTempDirectory("RenameUtilTest");
    }

    @After
    public void tearDown() throws IOException {
        // Recursively delete the temporary directory used by the tests
        deleteRecursively(tempDir.toFile());
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Helper that creates a file with the given name (relative to {@code tempDir})
     * and writes a simple content string.
     */
    private File createTempFile(String relativePath, String content) throws IOException {
        Path p = tempDir.resolve(relativePath);
        Files.createDirectories(p.getParent());
        Files.write(p, content.getBytes());
        return p.toFile();
    }

    // -----------------------------------------------------------------------
    //  Public method signatures (extracted for documentation)
    // -----------------------------------------------------------------------
    //  public void rename(String src, String target) throws RolloverFailure
    //  public void renameByCopying(String src, String target) throws RolloverFailure
    //  public String toString()

    // -----------------------------------------------------------------------
    //  Basic functional tests
    // -----------------------------------------------------------------------

    @Test
    public void testRename_SameSourceAndTarget_ShouldSkip() throws Exception {
        File src = createTempFile("same.txt", "data");
        // invoke with identical strings
        renameUtil.rename(src.getAbsolutePath(), src.getAbsolutePath());

        // file must still exist and content unchanged
        assertTrue("Source file must still exist", src.exists());
        assertEquals("data", new String(Files.readAllBytes(src.toPath())));
    }

    @Test(expected = RolloverFailure.class)
    public void testRename_NonExistentSource_ShouldThrowRolloverFailure() throws Exception {
        File nonExistent = tempDir.resolve("doesNotExist.log").toFile();
        renameUtil.rename(nonExistent.getAbsolutePath(),
                          tempDir.resolve("target.log").toString());
    }

    @Test
    public void testRename_SimpleSuccessfulRename() throws Exception {
        File src = createTempFile("src.txt", "hello");
        File target = tempDir.resolve("target.txt").toFile();

        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        assertFalse("Source file must be gone after rename", src.exists());
        assertTrue("Target file must exist after rename", target.exists());
        assertEquals("hello", new String(Files.readAllBytes(target.toPath())));
    }

    @Test
    public void testRename_WithMissingParentDirectories_ShouldCreateThem() throws Exception {
        File src = createTempFile("src.txt", "payload");
        // target is nested three levels deep, none of which exist yet
        File target = tempDir.resolve("a/b/c/d/e/target.txt").toFile();

        // parent directories a/b/c/d/e do not exist at this point
        assertFalse("Parent directory should not exist before rename",
                target.getParentFile().exists());

        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        assertFalse("Source file must be removed", src.exists());
        assertTrue("Target file must exist", target.exists());
        assertTrue("All parent directories must have been created",
                target.getParentFile().exists());
        assertEquals("payload", new String(Files.readAllBytes(target.toPath())));
    }

    @Test
    public void testRenameByCopying_CopiesAndDeletesSource() throws Exception {
        File src = createTempFile("copySrc.txt", "copy‑me");
        File target = tempDir.resolve("copyTarget.txt").toFile();

        renameUtil.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be deleted
        assertFalse("Source file should be deleted after renameByCopying", src.exists());
        // target must contain the same data
        assertTrue("Target file must exist after renameByCopying", target.exists());
        assertEquals("copy‑me", new String(Files.readAllBytes(target.toPath())));
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exception tests
    // -----------------------------------------------------------------------

    @Test
    public void testRename_NullSource_ShouldThrowNullPointerException() {
        try {
            renameUtil.rename(null, tempDir.resolve("any.txt").toString());
            fail("Expected NullPointerException because src is null");
        } catch (NullPointerException expected) {
            // expected – the method calls src.equals(target) without a null‑check
        } catch (RolloverFailure e) {
            fail("Did not expect RolloverFailure, got: " + e);
        }
    }

    @Test
    public void testRename_NullTarget_ShouldThrowNullPointerException() throws Exception {
        File src = createTempFile("src.txt", "data");
        try {
            renameUtil.rename(src.getAbsolutePath(), null);
            fail("Expected NullPointerException because target is null");
        } catch (NullPointerException expected) {
            // expected – src.equals(target) will NPE
        }
    }

    @Test
    public void testToString_ReturnsExpectedConstant() {
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", renameUtil.toString());
    }

    // -----------------------------------------------------------------------
    //  Tests for the package‑private helper methods using reflection
    // -----------------------------------------------------------------------

    @Test
    public void testAreOnDifferentVolumes_OnSameFileStore_ReturnsFalse() throws Exception {
        // The method is package‑private; we access it via reflection.
        // On a normal JVM running on JDK 7+, EnvUtil.isJDK7OrHigher() returns true,
        // and FileStoreUtil.areOnSameFileStore will normally return true for files
        // on the same temporary directory, therefore the method should return Boolean.FALSE.
        File src = createTempFile("src.txt", "x");
        File target = tempDir.resolve("sub/target.txt").toFile();

        java.lang.reflect.Method m = RenameUtil.class.getDeclaredMethod(
                "areOnDifferentVolumes", File.class, File.class);
        m.setAccessible(true);
        Object result = m.invoke(renameUtil, src, target);
        assertTrue("Result should be a Boolean", result instanceof Boolean);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testCreateMissingTargetDirsIfNecessary_WhenParentCannotBeCreated_ShouldThrowRolloverFailure()
            throws Exception {
        // Simulate a failure by creating a file where a directory is expected.
        File bogusParent = tempDir.resolve("bogusParent").toFile();
        assertTrue(bogusParent.createNewFile()); // now a file exists with that name

        File target = new File(bogusParent, "subdir/target.txt"); // parent is a file, not a dir

        java.lang.reflect.Method m = RenameUtil.class.getDeclaredMethod(
                "createMissingTargetDirsIfNecessary", File.class);
        m.setAccessible(true);
        try {
            m.invoke(renameUtil, target);
            fail("Expected RolloverFailure due to inability to create parent directories");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue("Cause must be RolloverFailure",
                    ite.getCause() instanceof RolloverFailure);
        }
    }
}
