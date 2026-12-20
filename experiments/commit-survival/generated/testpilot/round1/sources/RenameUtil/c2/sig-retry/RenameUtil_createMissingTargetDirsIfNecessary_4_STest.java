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
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.FileVisitResult;

/**
 * Tests for {@link RenameUtil#createMissingTargetDirsIfNecessary(File)}.
 */
public class RenameUtil_createMissingTargetDirsIfNecessary_4_STest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws IOException {
        // ----- happy path: missing directories are created -----
        File tempRoot = Files.createTempDirectory("renameUtilTest").toFile();
        try {
            // a nested directory that does not exist yet
            File missingDir = new File(tempRoot, "level1/level2/level3");
            File targetFile = new File(missingDir, "log.txt");

            // sanity check: the directory must not exist before the call
            assertFalse("Pre‑condition failed: directory should not exist", missingDir.exists());

            // invoke the method under test (instance method)
            new RenameUtil().createMissingTargetDirsIfNecessary(targetFile);

            // the missing directory hierarchy must now exist
            assertTrue("Directory hierarchy should have been created", missingDir.isDirectory());

            // ----- error path: parent cannot be created (parent is a regular file) -----
            File parentFile = new File(tempRoot, "parentFile.txt");
            assertTrue("Unable to create a regular file used as a bogus parent", parentFile.createNewFile());

            File bogusTarget = new File(parentFile, "child.log");

            try {
                new RenameUtil().createMissingTargetDirsIfNecessary(bogusTarget);
                fail("Expected RolloverFailure because parent is not a directory");
            } catch (RolloverFailure e) {
                // Verify that the exception message mentions the target file
                assertThat(e.getMessage(), Matchers.containsString(bogusTarget.getPath()));
            }
        } finally {
            // clean up the temporary directory tree
            deleteRecursively(tempRoot);
        }
    }

    /**
     * Recursively deletes a file or directory.
     */
    private static void deleteRecursively(File file) throws IOException {
        if (file == null || !file.exists()) {
            return;
        }
        Path path = file.toPath();
        Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                    throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc)
                    throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
