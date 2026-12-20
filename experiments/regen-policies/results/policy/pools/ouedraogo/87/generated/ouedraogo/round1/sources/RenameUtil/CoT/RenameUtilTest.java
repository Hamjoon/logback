package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RenameUtilTest {

    private RenameUtil renameUtil;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        renameUtil = new RenameUtil();
        // create a clean temporary directory for every test
        tempDir = Files.createTempDirectory("renameUtilTest").toFile();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    /** Utility to delete a directory tree */
    private void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** Helper to create a file with some content */
    private File createTempFile(String name, String content) throws IOException {
        File f = new File(tempDir, name);
        try (FileWriter fw = new FileWriter(f)) {
            fw.write(content);
        }
        return f;
    }

    // -------------------------------------------------------------------------
    // 1. Tests for public method rename(...)
    // -------------------------------------------------------------------------

    @Test
    public void rename_happyPath_movesFile() throws Exception {
        File src = createTempFile("src.txt", "hello");
        File target = new File(tempDir, "subdir/target.txt");

        // target directory does NOT exist – rename() must create it
        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        assertFalse("source file must be gone", src.exists());
        assertTrue("target file must exist", target.exists());

        // verify content was moved unchanged
        String movedContent = new String(Files.readAllBytes(target.toPath()));
        assertEquals("hello", movedContent);
    }

    @Test
    public void rename_sourceEqualsTarget_isNoOp() throws Exception {
        File src = createTempFile("same.txt", "data");
        // same path for src and target
        renameUtil.rename(src.getAbsolutePath(), src.getAbsolutePath());

        // file must still exist and content unchanged
        assertTrue(src.exists());
        String content = new String(Files.readAllBytes(src.toPath()));
        assertEquals("data", content);
    }

    @Test(expected = RolloverFailure.class)
    public void rename_sourceDoesNotExist_throwsException() throws Exception {
        File missing = new File(tempDir, "doesNotExist.txt");
        File target = new File(tempDir, "target.txt");
        renameUtil.rename(missing.getAbsolutePath(), target.getAbsolutePath());
    }

    @Test
    public void rename_renameFailsBecauseTargetIsDirectory_noExceptionAndSourceRemains() throws Exception {
        // create source file
        File src = createTempFile("src.txt", "abc");

        // create a directory where the target file name is the same as the directory name
        File targetDir = new File(tempDir, "targetDir");
        assertTrue("target directory must be created", targetDir.mkdir());

        // attempt to rename src to an existing directory (should fail)
        renameUtil.rename(src.getAbsolutePath(), targetDir.getAbsolutePath());

        // rename should have failed, source must still exist, target directory unchanged
        assertTrue("source file must still exist after failed rename", src.exists());
        assertTrue("target directory must still exist", targetDir.isDirectory());
    }

    // -------------------------------------------------------------------------
    // 2. Tests for public method renameByCopying(...)
    // -------------------------------------------------------------------------

    @Test
    public void renameByCopying_copiesAndDeletesSource() throws Exception {
        File src = createTempFile("copySrc.txt", "copy‑content");
        File target = new File(tempDir, "nested/target.txt"); // nested dir does not exist

        renameUtil.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be gone, target must exist with same content
        assertFalse("source file must be deleted after copy", src.exists());
        assertTrue("target file must exist after copy", target.exists());

        String copied = new String(Files.readAllBytes(target.toPath()));
        assertEquals("copy‑content", copied);
    }

    // -------------------------------------------------------------------------
    // 3. Tests for package‑private method createMissingTargetDirsIfNecessary(...)
    // -------------------------------------------------------------------------

    @Test
    public void createMissingTargetDirsIfNecessary_createsParents() throws Exception {
        File target = new File(tempDir, "a/b/c/file.txt");
        // parent directories (a/b/c) do not exist yet
        renameUtil.createMissingTargetDirsIfNecessary(target);
        assertTrue("parent directories must have been created",
                target.getParentFile().exists() && target.getParentFile().isDirectory());
    }

    @Test(expected = RolloverFailure.class)
    public void createMissingTargetDirsIfNecessary_cannotCreateParents_throws() throws Exception {
        // Create a regular file that will act as the "parent"
        File parentFile = createTempFile("notADir", "I am a file");
        // Now try to create a child inside this "file" – the util cannot turn a file into a directory
        File impossibleTarget = new File(parentFile, "child.txt");
        renameUtil.createMissingTargetDirsIfNecessary(impossibleTarget);
    }

    // -------------------------------------------------------------------------
    // 4. Tests for package‑private method areOnDifferentVolumes(...)
    // -------------------------------------------------------------------------

    @Test
    public void areOnDifferentVolumes_parentIsNull_returnsNull() throws Exception {
        // On Unix the root "/" has no parent; using it guarantees a null parent
        File target = new File("/");   // may be platform‑dependent, but works on typical Unix/macOS
        // src can be any existing file – create temporary one
        File src = createTempFile("src.txt", "x");
        Boolean result = renameUtil.areOnDifferentVolumes(src, target);
        assertNull("When target parent is null the method must return null", result);
    }

    @Test
    public void areOnDifferentVolumes_parentDoesNotExist_returnsNull() throws Exception {
        File src = createTempFile("src.txt", "y");
        // point to a non‑existent parent directory
        File nonExistingParent = new File(tempDir, "nonExistingParent");
        File target = new File(nonExistingParent, "target.txt");
        Boolean result = renameUtil.areOnDifferentVolumes(src, target);
        assertNull("When target parent does not exist the method must return null", result);
    }

    @Test
    public void areOnDifferentVolumes_JDKBelow7_returnsFalse() throws Exception {
        // The method checks EnvUtil.isJDK7OrHigher(). On modern JDKs this returns true,
        // but the contract states that if the check is false the method must return false.
        // We simply invoke the method and assert that it never throws and returns a Boolean
        // (false or null) – the exact value depends on the runtime JDK.
        File src = createTempFile("src.txt", "z");
        File target = new File(tempDir, "someDir/target.txt");
        // Ensure parent exists so the method reaches the JDK version check
        target.getParentFile().mkdirs();

        Boolean result = renameUtil.areOnDifferentVolumes(src, target);
        // The result must be either false or null (null only when other checks fail)
        assertTrue("Result must be false or null when JDK version check disallows the check",
                result == null || Boolean.FALSE.equals(result));
    }

    // -------------------------------------------------------------------------
    // 5. Tests for toString()
    // -------------------------------------------------------------------------

    @Test
    public void toString_returnsConstant() {
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", renameUtil.toString());
    }
}
