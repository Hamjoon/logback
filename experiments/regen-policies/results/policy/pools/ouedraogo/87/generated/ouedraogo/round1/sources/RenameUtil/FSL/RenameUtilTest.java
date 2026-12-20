package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RenameUtilTest {

    /**
     * Helper to create a temporary file that will be automatically deleted on JVM exit.
     */
    private File createTempFile(String prefix, String suffix) throws IOException {
        File f = File.createTempFile(prefix, suffix);
        f.deleteOnExit();
        return f;
    }

    /**
     * Helper to write a simple string into a file.
     */
    private void writeStringToFile(File file, String content) throws IOException {
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(content);
        }
    }

    /**
     * Helper to read the whole content of a file as a string.
     */
    private String readFile(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()));
    }

    @Test
    public void testRenameWhenSourceAndTargetAreIdentical() throws Exception {
        RenameUtil util = new RenameUtil();
        File src = createTempFile("same", ".txt");
        // invoke rename with identical src and target
        util.rename(src.getAbsolutePath(), src.getAbsolutePath());
        // file must still exist and be unchanged
        assertTrue(src.exists());
    }

    @Test(expected = RolloverFailure.class)
    public void testRenameWhenSourceDoesNotExist() throws Exception {
        RenameUtil util = new RenameUtil();
        File nonExisting = new File("nonexistent-file-xyz.tmp");
        // Ensure the file really does not exist
        assertFalse(nonExisting.exists());
        util.rename(nonExisting.getAbsolutePath(), nonExisting.getAbsolutePath() + ".renamed");
    }

    @Test
    public void testSuccessfulRename() throws Exception {
        RenameUtil util = new RenameUtil();

        // create source file
        File src = createTempFile("src", ".txt");
        writeStringToFile(src, "hello");

        // target file in the same directory (renameTo should succeed)
        File target = new File(src.getParentFile(), "target.txt");
        // make sure target does not exist
        if (target.exists()) {
            target.delete();
        }

        util.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be gone, target must exist with same content
        assertFalse("source file should have been renamed away", src.exists());
        assertTrue("target file should exist after rename", target.exists());
        assertEquals("hello", readFile(target));
    }

    @Test
    public void testRenameFailsBecauseTargetParentMissing() throws Exception {
        RenameUtil util = new RenameUtil();

        // create source file
        File src = createTempFile("srcMissingParent", ".txt");
        writeStringToFile(src, "data");

        // target is placed inside a non‑existent directory
        File nonExistentDir = new File(src.getParentFile(), "doesNotExistDir");
        File target = new File(nonExistentDir, "target.txt");
        assertFalse("parent directory must not exist before test", nonExistentDir.exists());

        // rename should not throw, but will fail internally and leave source untouched
        util.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // source must still exist because rename could not be performed
        assertTrue("source file should still exist after failed rename", src.exists());
        // target must not exist
        assertFalse("target file must not exist after failed rename", target.exists());
    }

    @Test
    public void testRenameByCopyingCopiesAndDeletesSource() throws Exception {
        RenameUtil util = new RenameUtil();

        // source file with known content
        File src = createTempFile("srcCopy", ".txt");
        String content = "copy‑content";
        writeStringToFile(src, content);

        // target file in a different directory (ensure parent exists)
        File targetDir = new File(src.getParentFile(), "targetDir");
        assertTrue("create target parent directory", targetDir.mkdirs());
        File target = new File(targetDir, "copied.txt");

        // perform copy‑rename
        util.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be deleted
        assertFalse("source file should be deleted after copy‑rename", src.exists());
        // target must exist with identical content
        assertTrue("target file should exist after copy‑rename", target.exists());
        assertEquals(content, readFile(target));
    }

    @Test
    public void testCreateMissingTargetDirsIfNecessarySucceeds() throws Exception {
        RenameUtil util = new RenameUtil();

        // target file whose parent directory exists
        File existingParent = new File(System.getProperty("java.io.tmpdir"));
        File target = new File(existingParent, "subdir/file.txt");

        // The parent "subdir" does not exist yet; method should create it
        util.createMissingTargetDirsIfNecessary(target);

        // Verify that the directory was indeed created
        assertTrue("parent directory should have been created", target.getParentFile().exists());
    }

    @Test(expected = RolloverFailure.class)
    public void testCreateMissingTargetDirsIfNecessaryFailsWhenParentIsFile() throws Exception {
        RenameUtil util = new RenameUtil();

        // create a regular file that will act as the "parent"
        File fileAsParent = createTempFile("fileAsParent", ".tmp");
        // target tries to create a child inside this file (which is impossible)
        File target = new File(fileAsParent, "impossible/target.txt");

        // This should throw because the "parent" cannot be turned into a directory
        util.createMissingTargetDirsIfNecessary(target);
    }

    @Test
    public void testAreOnDifferentVolumesParentIsNullReturnsNull() throws Exception {
        RenameUtil util = new RenameUtil();

        // src file can be any existing file
        File src = createTempFile("srcRoot", ".txt");

        // target is the root directory ("/" on Unix, "C:\" on Windows)
        // Using File.listRoots() to be portable
        File root = File.listRoots()[0];
        // Ensure we pass a file object whose parent is null
        File target = new File(root.getPath());

        // Call the package‑private method directly (test class is in the same package)
        Boolean result = util.areOnDifferentVolumes(src, target);

        assertNull("When target parent is null the method must return null", result);
    }

    @Test
    public void testToString() {
        RenameUtil util = new RenameUtil();
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", util.toString());
    }
}
