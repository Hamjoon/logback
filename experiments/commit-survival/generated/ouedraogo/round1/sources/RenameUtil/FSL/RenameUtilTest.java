package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.*;

public class RenameUtilTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    /**
     * Helper that writes a string into a file.
     */
    private void writeStringToFile(File file, String content) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
            w.write(content);
        }
    }

    /**
     * Helper that reads the whole content of a file as a string.
     */
    private String readFileToString(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), "UTF-8");
    }

    /* -------------------------------------------------------------
     * rename(String src, String target) – happy path
     * ------------------------------------------------------------- */
    @Test
    public void testRenameSuccess() throws Exception {
        RenameUtil util = new RenameUtil();

        // create source file with some data
        File src = tmp.newFile("source.txt");
        writeStringToFile(src, "hello world");

        // target path (different name, same directory)
        File target = new File(src.getParentFile(), "target.txt");
        assertFalse(target.exists());

        // perform rename
        util.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be gone, target must exist with same content
        assertFalse("Source file should have been removed", src.exists());
        assertTrue("Target file should exist", target.exists());
        assertEquals("File content must be preserved", "hello world", readFileToString(target));
    }

    /* -------------------------------------------------------------
     * rename(String src, String target) – src == target
     * ------------------------------------------------------------- */
    @Test
    public void testRenameSameSourceAndTarget() throws Exception {
        RenameUtil util = new RenameUtil();

        File src = tmp.newFile("same.txt");
        writeStringToFile(src, "data");

        // same path for src and target
        util.rename(src.getAbsolutePath(), src.getAbsolutePath());

        // file must still exist and be unchanged
        assertTrue(src.exists());
        assertEquals("data", readFileToString(src));
    }

    /* -------------------------------------------------------------
     * rename(String src, String target) – source does not exist
     * ------------------------------------------------------------- */
    @Test(expected = RolloverFailure.class)
    public void testRenameSourceDoesNotExist() throws Exception {
        RenameUtil util = new RenameUtil();

        File nonExisting = new File(tmp.getRoot(), "doesNotExist.txt");
        File target = new File(tmp.getRoot(), "target.txt");

        util.rename(nonExisting.getAbsolutePath(), target.getAbsolutePath());
    }

    /* -------------------------------------------------------------
     * rename(String src, String target) – rename fails because target
     * is a directory (renameTo returns false). The method should
     * swallow the failure and leave the source untouched.
     * ------------------------------------------------------------- */
    @Test
    public void testRenameFailsWhenTargetIsDirectory() throws Exception {
        RenameUtil util = new RenameUtil();

        // source file
        File src = tmp.newFile("file.txt");
        writeStringToFile(src, "content");

        // target is an existing directory
        File targetDir = tmp.newFolder("targetDir");
        assertTrue(targetDir.isDirectory());

        // invoke rename – we expect no exception
        util.rename(src.getAbsolutePath(), targetDir.getAbsolutePath());

        // source must still exist, target directory unchanged
        assertTrue("Source file must still be present after failed rename", src.exists());
        assertTrue("Target directory must still be a directory", targetDir.isDirectory());
    }

    /* -------------------------------------------------------------
     * areOnDifferentVolumes – parent of target is null (root path)
     * ------------------------------------------------------------- */
    @Test
    public void testAreOnDifferentVolumesParentNull() throws Exception {
        RenameUtil util = new RenameUtil();

        // any existing file as source
        File src = tmp.newFile("src.txt");

        // pick a root directory – its parent is null
        File root = File.listRoots()[0];
        File target = new File(root.getAbsolutePath());

        // method is package‑private, we can call it directly
        Boolean result = util.areOnDifferentVolumes(src, target);
        assertNull("When parent of target is null the method must return null", result);
    }

    /* -------------------------------------------------------------
     * areOnDifferentVolumes – parent does not exist
     * ------------------------------------------------------------- */
    @Test
    public void testAreOnDifferentVolumesParentDoesNotExist() throws Exception {
        RenameUtil util = new RenameUtil();

        File src = tmp.newFile("src.txt");

        // construct a target whose parent directory is missing
        File missingParent = new File(tmp.getRoot(), "missingParent");
        File target = new File(missingParent, "file.txt");
        assertFalse(missingParent.exists());

        Boolean result = util.areOnDifferentVolumes(src, target);
        assertNull("When parent of target does not exist the method must return null", result);
    }

    /* -------------------------------------------------------------
     * renameByCopying – normal copy + delete source
     * ------------------------------------------------------------- */
    @Test
    public void testRenameByCopyingCopiesAndDeletesSource() throws Exception {
        RenameUtil util = new RenameUtil();

        File src = tmp.newFile("srcCopy.txt");
        writeStringToFile(src, "copy-me");

        File target = new File(tmp.getRoot(), "copied.txt");
        assertFalse(target.exists());

        util.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be gone, target must exist with same content
        assertFalse("Source file should have been deleted", src.exists());
        assertTrue("Target file must exist after copy", target.exists());
        assertEquals("Content must be identical after copy", "copy-me", readFileToString(target));
    }

    /* -------------------------------------------------------------
     * createMissingTargetDirsIfNecessary – successful creation
     * ------------------------------------------------------------- */
    @Test
    public void testCreateMissingTargetDirsSuccess() throws Exception {
        RenameUtil util = new RenameUtil();

        // target file deep inside a non‑existent directory tree
        File nestedDir = new File(tmp.getRoot(), "a/b/c");
        File target = new File(nestedDir, "file.txt");

        // make sure the directory does not exist yet
        assertFalse(nestedDir.exists());

        // should create the directories without throwing
        util.createMissingTargetDirsIfNecessary(target);

        assertTrue("Parent directories must have been created", nestedDir.isDirectory());
    }

    /* -------------------------------------------------------------
     * createMissingTargetDirsIfNecessary – failure case.
     * The parent of the target is a regular file, so mkdirs fails.
     * ------------------------------------------------------------- */
    @Test(expected = RolloverFailure.class)
    public void testCreateMissingTargetDirsFailure() throws Exception {
        RenameUtil util = new RenameUtil();

        // create a regular file that will later be used as the "parent"
        File parentFile = tmp.newFile("notADirectory");
        assertTrue(parentFile.isFile());

        // target whose parent is that file (not a directory)
        File target = new File(parentFile, "child/file.txt");

        // this must throw RolloverFailure because the parent cannot be created
        util.createMissingTargetDirsIfNecessary(target);
    }

    /* -------------------------------------------------------------
     * toString – simple sanity check
     * ------------------------------------------------------------- */
    @Test
    public void testToString() {
        RenameUtil util = new RenameUtil();
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", util.toString());
    }
}
