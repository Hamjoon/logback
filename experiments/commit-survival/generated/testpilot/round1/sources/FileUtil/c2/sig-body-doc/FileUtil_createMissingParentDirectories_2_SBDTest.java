package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileUtil#createMissingParentDirectories(File)}.
 */
public class FileUtil_createMissingParentDirectories_2_SBDTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // -------------------------------------------------
        // Scenario 1: parent directories do not exist and must be created
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("logback-test");
        File base = tempDir.toFile();

        File nestedFile = new File(base, "dir1/dir2/file.txt");
        assertFalse("Parent should not exist before the call", nestedFile.getParentFile().exists());

        boolean created = FileUtil.createMissingParentDirectories(nestedFile);
        assertTrue("Method should return true when it successfully creates missing parents", created);
        assertTrue("Parent directories must exist after the call", nestedFile.getParentFile().exists());

        // -------------------------------------------------
        // Scenario 2: file has no parent (e.g., simple name)
        // -------------------------------------------------
        File noParent = new File("orphan.txt");
        assertNull("Parent should be null for a simple file name", noParent.getParentFile());

        boolean noParentResult = FileUtil.createMissingParentDirectories(noParent);
        assertTrue("Method should return true when there is no parent to create", noParentResult);

        // -------------------------------------------------
        // Scenario 3: parent cannot be created because a regular file blocks the path
        // -------------------------------------------------
        File blockingFile = new File(base, "blocking");
        assertTrue("Create a regular file that will block directory creation", blockingFile.createNewFile());

        File impossibleFile = new File(blockingFile, "child.txt"); // parent is a regular file, not a directory
        boolean impossibleResult = FileUtil.createMissingParentDirectories(impossibleFile);
        assertFalse("Method should return false when parent cannot be created", impossibleResult);

        // -------------------------------------------------
        // Cleanup
        // -------------------------------------------------
        // Delete the blocking file and the temporary directory tree
        blockingFile.delete();
        deleteRecursively(base);
    }

    /**
     * Recursively deletes a file or directory.
     */
    private static void deleteRecursively(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        f.delete();
    }
}
