package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RenameUtilTest {

    /**
     * Helper that creates a temporary file with some content and returns the {@link File} object.
     */
    private File createTempFileWithContent(String prefix, String suffix, String content) throws IOException {
        File tmp = File.createTempFile(prefix, suffix);
        tmp.deleteOnExit();
        Files.write(tmp.toPath(), content.getBytes());
        return tmp;
    }

    /**
     * Helper that creates a temporary directory (not a file) and returns it.
     */
    private File createTempDirectory(String prefix) throws IOException {
        File tmp = Files.createTempDirectory(prefix).toFile();
        tmp.deleteOnExit();
        return tmp;
    }

    @Test
    public void testRenameWhenSourceAndTargetAreIdentical() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File src = createTempFileWithContent("sameSrc", ".txt", "data");
        // invoke rename with identical paths – should simply return without exception
        renameUtil.rename(src.getAbsolutePath(), src.getAbsolutePath());

        // source file must still exist
        assertTrue("Source file should still exist after no‑op rename", src.exists());
    }

    @Test(expected = RolloverFailure.class)
    public void testRenameWhenSourceDoesNotExist() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File nonExisting = new File("nonexistent-" + System.nanoTime() + ".txt");
        assertFalse("File must not exist before test", nonExisting.exists());

        // should throw RolloverFailure because the source file does not exist
        renameUtil.rename(nonExisting.getAbsolutePath(), "anyTarget.txt");
    }

    @Test
    public void testSuccessfulRename() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        // create source file
        File src = createTempFileWithContent("src", ".txt", "hello world");
        // build a target file in a fresh temporary directory (parent does not exist yet)
        File targetDir = createTempDirectory("targetParent");
        File target = new File(targetDir, "renamed.txt");

        // ensure target does not exist
        assertFalse(target.exists());

        // perform rename
        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be gone, target must exist and have the same content
        assertFalse("Source file must be deleted after successful rename", src.exists());
        assertTrue("Target file must exist after successful rename", target.exists());
        assertEquals("File content must be preserved after rename",
                "hello world",
                new String(Files.readAllBytes(target.toPath())));
    }

    @Test
    public void testRenameFailsBecauseTargetAlreadyExists() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        // source file
        File src = createTempFileWithContent("srcExists", ".txt", "srcContent");
        // target file that already exists – renameTo will return false
        File target = createTempFileWithContent("targetExists", ".txt", "targetContent");

        // sanity check
        assertTrue(src.exists());
        assertTrue(target.exists());

        // invoke rename – it should not throw, but the source file must stay untouched
        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // source still exists, target unchanged
        assertTrue("Source file must still exist after failed rename", src.exists());
        assertTrue("Target file must still exist after failed rename", target.exists());
        assertEquals("targetContent", new String(Files.readAllBytes(target.toPath())));
        assertEquals("srcContent", new String(Files.readAllBytes(src.toPath())));
    }

    @Test
    public void testAreOnDifferentVolumesParentIsNull() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        // Use root ("/" on Unix, "C:\" on Windows) – its parent is null
        File target = new File(File.listRoots()[0].getAbsolutePath()); // root directory
        File src = createTempFileWithContent("srcVol", ".txt", "x");

        // Ensure we are on JDK7+ (EnvUtil.isJDK7OrHigher() is true on modern JDKs)
        Boolean result = renameUtil.areOnDifferentVolumes(src, target);
        assertNull("When target parent is null the method should return null", result);
    }

    @Test
    public void testAreOnDifferentVolumesParentDoesNotExist() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File src = createTempFileWithContent("srcVol2", ".txt", "y");
        // create a path whose parent directory does not exist
        File nonExistingParent = new File(src.getParentFile(), "nonExistingParent");
        File target = new File(nonExistingParent, "child.txt");

        // parent does not exist -> should return null
        Boolean result = renameUtil.areOnDifferentVolumes(src, target);
        assertNull("When parent of target does not exist the method should return null", result);
    }

    @Test
    public void testRenameByCopyingCopiesAndDeletesSource() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File src = createTempFileWithContent("copySrc", ".txt", "copy-me");
        File targetDir = createTempDirectory("copyTargetParent");
        File target = new File(targetDir, "copied.txt");

        renameUtil.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be deleted, target must contain the same data
        assertFalse("Source file must be deleted after copy‑by‑rename", src.exists());
        assertTrue("Target file must exist after copy‑by‑rename", target.exists());
        assertEquals("copy-me", new String(Files.readAllBytes(target.toPath())));
    }

    @Test
    public void testCreateMissingTargetDirsIfNecessaryCreatesParents() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        File src = createTempFileWithContent("srcParent", ".txt", "p");
        // target located in a deep non‑existent directory tree
        File deepParent = new File(src.getParentFile(), "a/b/c/d");
        File target = new File(deepParent, "final.txt");

        // ensure the deep directory does not exist before the call
        assertFalse("Deep parent must not exist before test", deepParent.exists());

        // this should create the missing directories without throwing
        renameUtil.createMissingTargetDirsIfNecessary(target);

        assertTrue("All missing parent directories must be created", deepParent.isDirectory());
    }

    @Test(expected = RolloverFailure.class)
    public void testCreateMissingTargetDirsIfNecessaryFailsWhenParentIsAFile() throws Exception {
        RenameUtil renameUtil = new RenameUtil();

        // create a temporary file that will act as a "directory"
        File fileAsDir = createTempFileWithContent("fileAsDir", ".tmp", "I am a file, not a directory");
        // target tries to create a child inside this "directory"
        File target = new File(fileAsDir, "child.txt");

        // The call must fail because a file cannot be used as a parent directory
        renameUtil.createMissingTargetDirsIfNecessary(target);
    }

    @Test
    public void testToStringReturnsClassName() {
        RenameUtil renameUtil = new RenameUtil();
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", renameUtil.toString());
    }
}
