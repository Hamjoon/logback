package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class RenameUtil_rename_1_SBDTest {

    @Test
    public void testRename() throws IOException {
        RenameUtil renameUtil = new RenameUtil();

        // ---------- 1. Successful rename ----------
        // create a temporary source file with some content
        Path srcPath = Files.createTempFile("logback-rename-src-", ".txt");
        Files.write(srcPath, "logback-test".getBytes());
        File srcFile = srcPath.toFile();

        // define a target file in the same directory
        Path targetPath = srcPath.resolveSibling("logback-rename-tgt-" + System.nanoTime() + ".txt");
        File targetFile = targetPath.toFile();

        // ensure target does not exist before rename
        assertFalse("Target must not exist before rename", targetFile.exists());

        // perform rename
        renameUtil.rename(srcFile.getAbsolutePath(), targetFile.getAbsolutePath());

        // verify rename succeeded
        assertFalse("Source file should be gone after rename", srcFile.exists());
        assertTrue("Target file should exist after rename", targetFile.exists());
        assertEquals("File content must be preserved",
                "logback-test",
                new String(Files.readAllBytes(targetPath)));

        // clean up target for next part
        assertTrue("Cleanup of target file", targetFile.delete());

        // ---------- 2. Source and target are the same ----------
        // recreate source file
        srcPath = Files.createTempFile("logback-rename-same-", ".txt");
        Files.write(srcPath, "same-path".getBytes());
        srcFile = srcPath.toFile();

        // invoke rename with identical src and target
        renameUtil.rename(srcFile.getAbsolutePath(), srcFile.getAbsolutePath());

        // file must still exist and content unchanged
        assertTrue("File must still exist when src==target", srcFile.exists());
        assertEquals("Content must stay unchanged when src==target",
                "same-path",
                new String(Files.readAllBytes(srcPath)));

        // clean up
        assertTrue("Cleanup of same‑path file", srcFile.delete());

        // ---------- 3. Source does not exist ----------
        File nonExistent = new File(srcPath.getParent().toFile(),
                "nonexistent-" + System.nanoTime() + ".txt");
        File anyTarget = new File(srcPath.getParent().toFile(),
                "any-target-" + System.nanoTime() + ".txt");

        try {
            renameUtil.rename(nonExistent.getAbsolutePath(), anyTarget.getAbsolutePath());
            fail("Expected RolloverFailure when source file does not exist");
        } catch (RolloverFailure e) {
            // expected exception – verify its message contains the source name
            assertTrue("Exception message should mention missing source",
                    e.getMessage().contains(nonExistent.getName()));
        }
    }
}
