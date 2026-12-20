package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RenameUtil_createMissingTargetDirsIfNecessary_4_SBTest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws IOException {
        // ---------- SUCCESS CASE ----------
        // Create a temporary directory that will act as the base for our test
        File tempBaseDir = Files.createTempDirectory("renameUtilSuccess").toFile();
        // Target file whose parent directories do not exist yet
        File targetFile = new File(tempBaseDir, "subdir1/subdir2/log.txt");

        // The method should create the missing parent directories without throwing
        RenameUtil.createMissingTargetDirsIfNecessary(targetFile);
        // Verify that the directories were indeed created
        assertTrue("Parent directories should have been created", targetFile.getParentFile().exists());
        assertTrue("Parent directories should be directories", targetFile.getParentFile().isDirectory());

        // Clean up success case files
        FileUtil.deleteRecursive(tempBaseDir);

        // ---------- FAILURE CASE ----------
        // Create a regular file that will later be used as a *file* parent
        File parentFile = File.createTempFile("renameUtilFailureParent", ".tmp");
        // Construct a target whose parent is this regular file (not a directory)
        File badTarget = new File(parentFile, "child.log");

        try {
            RenameUtil.createMissingTargetDirsIfNecessary(badTarget);
            fail("Expected RolloverFailure because parent is not a directory");
        } catch (RolloverFailure e) {
            // Verify that the exception message contains the absolute path of the target file
            String expectedPath = badTarget.getAbsolutePath();
            assertTrue("Exception message should contain target path",
                    e.getMessage().contains(expectedPath));
        } finally {
            // Clean up the temporary file used as a parent
            parentFile.delete();
        }
    }
}
