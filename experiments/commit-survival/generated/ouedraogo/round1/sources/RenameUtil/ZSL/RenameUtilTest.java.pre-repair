package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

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
     * Helper that reads a file as a string.
     */
    private String readFileToString(File file) throws IOException {
        byte[] bytes = Files.readAllBytes(file.toPath());
        return new String(bytes, "UTF-8");
    }

    @Test
    public void testRenameWhenSourceAndTargetAreIdentical() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File src = tmp.newFile("same.txt");
        writeStringToFile(src, "content");

        // No exception should be thrown and the file must stay unchanged.
        renameUtil.rename(src.getAbsolutePath(), src.getAbsolutePath());

        assertTrue("Source file must still exist", src.exists());
        assertEquals("content", readFileToString(src));
    }

    @Test(expected = RolloverFailure.class)
    public void testRenameWhenSourceDoesNotExist() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File missing = new File(tmp.getRoot(), "doesNotExist.txt");
        File target = new File(tmp.getRoot(), "target.txt");

        renameUtil.rename(missing.getAbsolutePath(), target.getAbsolutePath());
    }

    @Test
    public void testSuccessfulRenameCreatesMissingTargetDirectories() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        // source file
        File src = tmp.newFile("source.txt");
        String payload = "payload-data";
        writeStringToFile(src, payload);

        // target is in a nested directory that does not exist yet
        File target = new File(tmp.getRoot(), "nested/dir/target.txt");
        assertFalse("Target parent directory must not exist before rename", target.getParentFile().exists());

        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be gone, target must exist with same content
        assertFalse("Source file must have been moved", src.exists());
        assertTrue("Target file must exist after rename", target.exists());
        assertEquals("File content must be preserved", payload, readFileToString(target));
    }

    @Test
    public void testRenameWhenRenameFailsAndCopyIsAttempted() throws Exception {
        // This test forces the rename to fail by making the target an existing directory.
        // The method will then try to determine if the two files are on different volumes.
        // In a typical environment (same filesystem) areOnDifferentVolumes returns false,
        // therefore the copy‑by‑renaming path will NOT be executed.  We only verify that
        // the original source file is still present after the call.
        RenameUtil renameUtil = new RenameUtil();

        File src = tmp.newFile("src.txt");
        writeStringToFile(src, "data");

        // create a directory with the same name as the intended target file
        File targetDir = tmp.newFolder("targetDir");
        File target = new File(targetDir, "src.txt"); // this is a file *inside* an existing directory
        // Now make the rename fail by trying to rename the source file onto the existing directory itself.
        // We pass the directory path as the target (renameTo will return false).
        renameUtil.rename(src.getAbsolutePath(), targetDir.getAbsolutePath());

        // The source file must still exist because rename failed and copy was not triggered.
        assertTrue("Source file must still exist after failed rename", src.exists());
        // No new file should have been created inside the target directory.
        assertFalse("No file should have been copied into the target directory", new File(targetDir, "src.txt").exists());
    }

    @Test
    public void testRenameByCopyingCopiesFileAndDeletesSource() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File src = tmp.newFile("copySrc.txt");
        String data = "copy‑data";
        writeStringToFile(src, data);

        File target = new File(tmp.getRoot(), "copyTarget.txt");
        // ensure target does not exist
        assertFalse(target.exists());

        renameUtil.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be deleted, target must contain the data
        assertFalse("Source file must be deleted after copy‑rename", src.exists());
        assertTrue("Target file must exist after copy‑rename", target.exists());
        assertEquals("Content must be identical after copy‑rename", data, readFileToString(target));
    }

    @Test
    public void testCreateMissingTargetDirsIfNecessaryCreatesParents() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File target = new File(tmp.getRoot(), "a/b/c/d.txt");
        // parent directories (a/b/c) do not exist yet
        assertFalse("Parent directories must not exist initially", target.getParentFile().exists());

        // invoke the protected method via reflection (the method is package‑private, so we can call it directly)
        renameUtil.createMissingTargetDirsIfNecessary(target);

        assertTrue("Parent directories must have been created", target.getParentFile().exists());
        // No exception means the method succeeded
    }

    @Test(expected = RolloverFailure.class)
    public void testCreateMissingTargetDirsIfNecessaryFailsWhenParentIsFile() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        // Create a regular file that will be used as the parent of the target
        File bogusParent = tmp.newFile("bogusParent.txt");
        File target = new File(bogusParent, "child.txt"); // parent is a file, not a directory

        // This should throw because the parent cannot be turned into a directory
        renameUtil.createMissingTargetDirsIfNecessary(target);
    }

    @Test
    public void testAreOnDifferentVolumesReturnsNullWhenParentIsNull() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        // Use a root path where getParentFile() is null (Unix root "/")
        // On Windows the root like "C:\" also has a parent of null.
        File root = new File(File.listRoots()[0].getAbsolutePath());
        File target = new File(root, "someFile.txt");

        // Ensure we have a real source file (it can be any existing file)
        File src = tmp.newFile("srcTmp.txt");

        // Call the package‑private method directly
        Boolean result = renameUtil.areOnDifferentVolumes(src, target);

        assertNull("Result should be null when parent of target is null", result);
    }

    @Test
    public void testAreOnDifferentVolumesReturnsNullWhenParentDoesNotExist() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File src = tmp.newFile("srcTmp2.txt");
        // Construct a target whose parent directory does not exist
        File nonExistentParent = new File(tmp.getRoot(), "nonexistentParent");
        File target = new File(nonExistentParent, "target.txt");

        // Verify the parent indeed does not exist
        assertFalse("Parent directory must not exist", nonExistentParent.exists());

        Boolean result = renameUtil.areOnDifferentVolumes(src, target);
        assertNull("Result should be null when parent of target does not exist", result);
    }

    @Test
    public void testToStringReturnsExpectedValue() {
        RenameUtil renameUtil = new RenameUtil();
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", renameUtil.toString());
    }
}
