package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RenameUtil_createMissingTargetDirsIfNecessary_4_SBTest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        // ----- SUCCESS CASE -------------------------------------------------
        // Create a temporary base directory
        Path baseDir = Files.createTempDirectory("renameUtilTestSuccess");
        try {
            // Target file whose parent directories do not exist yet
            File target = new File(baseDir.toFile(), "a/b/c/log.txt");

            // The method should create the missing directories without throwing
            RenameUtil.createMissingTargetDirsIfNecessary(target);

            // Verify that the parent directories were indeed created
            assertTrue("Parent directories should exist after successful call",
                    target.getParentFile().exists());
            assertTrue("Parent directories should be directories",
                    target.getParentFile().isDirectory());
        } finally {
            // Cleanup the temporary directory recursively
            deleteRecursively(baseDir.toFile());
        }

        // ----- FAILURE CASE -------------------------------------------------
        // Create another temporary base directory
        Path baseDir2 = Files.createTempDirectory("renameUtilTestFailure");
        try {
            // Create a regular file that will later be used as a "parent"
            File blockingFile = new File(baseDir2.toFile(), "blockingFile.txt");
            assertTrue("Unable to create blocking file", blockingFile.createNewFile());

            // Construct a target whose parent path resolves to the blocking file
            File targetWithBadParent = new File(blockingFile, "subdir/log.txt");

            // Expect a RolloverFailure because the parent cannot be turned into a directory
            try {
                RenameUtil.createMissingTargetDirsIfNecessary(targetWithBadParent);
                fail("Expected RolloverFailure was not thrown");
            } catch (RolloverFailure e) {
                // Verify that the exception message contains the problematic path
                assertTrue("Exception message should contain target path",
                        e.getMessage().contains(targetWithBadParent.getAbsolutePath()));
            }
        } finally {
            // Cleanup the temporary directory recursively
            deleteRecursively(baseDir2.toFile());
        }
    }

    /**
     * Recursively delete a file or directory.
     */
    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        // ignore result; in test environments we don't need to assert deletion success
        file.delete();
    }
}
