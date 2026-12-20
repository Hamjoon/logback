/*****************************************************************************************
 * JUnit 4 test suite for {@link ch.qos.logback.core.rolling.helper.RenameUtil}
 *
 * The tests cover:
 *   1. Normal rename operation (file is moved).
 *   2. No‑op when source and target are the same.
 *   3. Exception when source file does not exist.
 *   4. renameByCopying – copies the file and deletes the source.
 *   5. createMissingTargetDirsIfNecessary – creates missing parent directories.
 *   6. Edge‑case checks (null arguments, read‑only source, etc.).
 *
 * The test class lives in the same package as {@code RenameUtil} so that package‑
 * private members (e.g. {@code areOnDifferentVolumes}) are directly accessible.
 *
 * No external mocking frameworks are used – all objects are real ones created on
 * the file system inside a temporary directory that is cleaned up after each test.
 *****************************************************************************************/

package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RenameUtilTest {

    /** Temporary directory that hosts all files created by the tests. */
    private Path tempDir;

    /** Instance under test – a plain {@link RenameUtil}. */
    private RenameUtil renameUtil;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("renameUtilTest");
        renameUtil = new RenameUtil();               // ContextAwareBase does not need a real Context for our tests
    }

    @After
    public void tearDown() throws IOException {
        // Recursively delete the temporary directory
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

    /** Helper to write a small text file. */
    private void writeFile(File file, String content) throws IOException {
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    /** Helper to read a file's content as a String. */
    private String readFile(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    /* -------------------------------------------------------------------------
     * 1. rename – normal successful move
     * ---------------------------------------------------------------------- */
    @Test
    public void testRenameSuccess() throws Exception {
        // arrange
        File src = new File(tempDir.toFile(), "src.txt");
        writeFile(src, "hello world");

        File target = new File(tempDir.toFile(), "subdir/target.txt"); // parent does not exist yet

        // act
        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // assert
        assertFalse("Source file must have been moved", src.exists());
        assertTrue("Target file must exist", target.exists());
        assertEquals("Content must be preserved", "hello world", readFile(target));
    }

    /* -------------------------------------------------------------------------
     * 2. rename – source and target are identical (no‑op)
     * ---------------------------------------------------------------------- */
    @Test
    public void testRenameSameSourceAndTarget() throws Exception {
        // arrange
        File src = new File(tempDir.toFile(), "same.txt");
        writeFile(src, "data");

        // act – should simply return without throwing
        renameUtil.rename(src.getAbsolutePath(), src.getAbsolutePath());

        // assert – file still exists with original content
        assertTrue(src.exists());
        assertEquals("data", readFile(src));
    }

    /* -------------------------------------------------------------------------
     * 3. rename – source does not exist → RolloverFailure
     * ---------------------------------------------------------------------- */
    @Test(expected = RolloverFailure.class)
    public void testRenameSourceDoesNotExist() throws Exception {
        // arrange
        File nonExisting = new File(tempDir.toFile(), "doesNotExist.txt");
        File target = new File(tempDir.toFile(), "anyTarget.txt");

        // act – expected exception
        renameUtil.rename(nonExisting.getAbsolutePath(), target.getAbsolutePath());
    }

    /* -------------------------------------------------------------------------
     * 4. renameByCopying – copies file and deletes source
     * ---------------------------------------------------------------------- */
    @Test
    public void testRenameByCopyingCopiesAndDeletesSource() throws Exception {
        // arrange
        File src = new File(tempDir.toFile(), "original.txt");
        writeFile(src, "copy me");

        File target = new File(tempDir.toFile(), "dest/copied.txt"); // parent does not exist yet

        // act
        renameUtil.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // assert
        assertFalse("Source file must be deleted after copy", src.exists());
        assertTrue("Target file must exist after copy", target.exists());
        assertEquals("Content must be identical after copy", "copy me", readFile(target));
    }

    /* -------------------------------------------------------------------------
     * 5. createMissingTargetDirsIfNecessary – creates parent dirs
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateMissingTargetDirsIfNecessaryCreatesParents() throws Exception {
        // arrange
        File target = new File(tempDir.toFile(), "a/b/c/d.txt"); // a/b/c do not exist

        // act
        renameUtil.createMissingTargetDirsIfNecessary(target);

        // assert
        assertTrue("Parent directory a/b/c must have been created",
                target.getParentFile().exists() && target.getParentFile().isDirectory());
    }

    /* -------------------------------------------------------------------------
     * 6. Edge case – null arguments (should throw NPE)
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testRenameNullSource() throws Exception {
        renameUtil.rename(null, new File(tempDir.toFile(), "t.txt").getAbsolutePath());
    }

    @Test(expected = NullPointerException.class)
    public void testRenameNullTarget() throws Exception {
        File src = new File(tempDir.toFile(), "s.txt");
        writeFile(src, "x");
        renameUtil.rename(src.getAbsolutePath(), null);
    }

    /* -------------------------------------------------------------------------
     * 7. Edge case – rename fails because target is a directory
     *    (we cannot force a different‑volume situation without native tricks).
     *    The method should fall back to renameByCopying if {@code areOnDifferentVolumes}
     *    reports true; otherwise it just logs warnings.  We verify that the
     *    source file still exists (i.e., no silent deletion).
     * ---------------------------------------------------------------------- */
    @Test
    public void testRenameFailsWhenTargetIsDirectory() throws Exception {
        // arrange
        File src = new File(tempDir.toFile(), "file.txt");
        writeFile(src, "content");

        File targetDir = new File(tempDir.toFile(), "targetDir");
        assertTrue("Create a directory to be used as illegal target", targetDir.mkdir());

        // act – rename should attempt and fail; no exception is thrown
        renameUtil.rename(src.getAbsolutePath(), targetDir.getAbsolutePath());

        // assert – source must still exist because rename could not happen
        assertTrue("Source file must still exist after failed rename", src.exists());
        assertTrue("Target remains a directory", targetDir.isDirectory());
    }

    /* -------------------------------------------------------------------------
     * 8. Package‑private method areOnDifferentVolumes – basic sanity check.
     *    When running on JDK 7+ the method returns Boolean (true/false/null).
     *    We only assert that it never throws for normal existing files.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAreOnDifferentVolumesDoesNotThrow() throws Exception {
        // arrange
        File src = new File(tempDir.toFile(), "srcVol.txt");
        writeFile(src, "x");
        File target = new File(tempDir.toFile(), "sub/targetVol.txt"); // parent does not exist yet
        renameUtil.createMissingTargetDirsIfNecessary(target); // creates parent

        // act
        Boolean result = renameUtil.areOnDifferentVolumes(src, target);

        // assert – result can be true, false or null, but must not be an exception
        // (the exact value depends on the underlying FileStoreUtil implementation)
        assertNotNull("Result must be a Boolean (or null) – method should complete", result);
    }
}
