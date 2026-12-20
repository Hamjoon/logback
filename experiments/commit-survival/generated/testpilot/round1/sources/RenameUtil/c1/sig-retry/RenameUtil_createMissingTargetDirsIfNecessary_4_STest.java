package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link RenameUtil#createMissingTargetDirsIfNecessary(File)}.
 */
public class RenameUtil_createMissingTargetDirsIfNecessary_4_STest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws IOException {
        // ---------- Successful creation of missing directories ----------
        Path tempRoot = Files.createTempDirectory("renameUtilTestSuccess");
        try {
            // target file whose parent directories do not exist yet
            File targetFile = tempRoot.resolve("level1/level2/target.log").toFile();

            // sanity check: parent does not exist
            assertFalse("Parent directory should not exist before the call", targetFile.getParentFile().exists());

            // invoke the method under test (instance method)
            new RenameUtil().createMissingTargetDirsIfNecessary(targetFile);

            // verify that the missing directories have been created
            assertTrue("Parent directory should exist after the call", targetFile.getParentFile().exists());
            assertTrue("Parent directory should be a directory", targetFile.getParentFile().isDirectory());
        } finally {
            deleteRecursively(tempRoot.toFile());
        }

        // ---------- Failure when a file blocks directory creation ----------
        Path tempRootFail = Files.createTempDirectory("renameUtilTestFail");
        try {
            // create a regular file that will occupy the place where a directory is expected
            File blockingFile = tempRootFail.resolve("blockingFile").toFile();
            assertTrue("Unable to create blocking file", blockingFile.createNewFile());

            // construct a target whose parent path includes the blocking file as a directory component
            File badTarget = new File(blockingFile, "subdir/target.log");

            // the call should throw a RolloverFailure because mkdirs cannot turn a file into a directory
            try {
                new RenameUtil().createMissingTargetDirsIfNecessary(badTarget);
                fail("Expected RolloverFailure due to existing file in the parent path");
            } catch (RolloverFailure e) {
                // verify that the exception message mentions the failure to create parent directories
                assertThat(e.getMessage(), Matchers.containsString("Failed to create parent directories"));
            }
        } finally {
            deleteRecursively(tempRootFail.toFile());
        }
    }

    /**
     * Recursively deletes a file or directory.
     *
     * @param f the file or directory to delete
     */
    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }
}
