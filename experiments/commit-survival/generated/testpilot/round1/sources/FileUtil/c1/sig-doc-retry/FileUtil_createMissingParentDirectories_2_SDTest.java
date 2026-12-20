package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;   // <-- added import

public class FileUtil_createMissingParentDirectories_2_SDTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // --------------------------------------------------------------------
        // 1) Normal case – the file resides in a non‑existent directory tree.
        // --------------------------------------------------------------------
        Path tempRoot = Files.createTempDirectory("fileutil_test");
        try {
            File fileWithMissingParents = tempRoot.resolve("a/b/c.txt").toFile();

            boolean created = FileUtil.createMissingParentDirectories(fileWithMissingParents);
            assertTrue("Method should return true when it creates missing parents", created);
            assertTrue("Parent directories must exist after the call",
                    fileWithMissingParents.getParentFile().exists());

            // ---------------------------------------------------------------
            // 2) Edge case – a parent component exists but is a regular file.
            // ---------------------------------------------------------------
            File parentFile = tempRoot.resolve("parentFile").toFile();
            assertTrue("Setup: create a regular file that will act as a bad parent", parentFile.createNewFile());

            File childFile = new File(parentFile, "child.txt");
            boolean failed = FileUtil.createMissingParentDirectories(childFile);
            assertFalse("Method should return false when a parent component is a file", failed);
            assertFalse("No directory should be created under a file parent",
                    childFile.getParentFile().isDirectory());

            // ---------------------------------------------------------------
            // 3) No‑parent case – the File instance has no parent path.
            // ---------------------------------------------------------------
            File noParentFile = new File("simpleName.txt");
            boolean noParentResult = FileUtil.createMissingParentDirectories(noParentFile);
            assertTrue("Method should return true when the file has no parent", noParentResult);
        } finally {
            // Clean up everything we created under the temporary directory.
            deleteRecursively(tempRoot);
            // The simpleName.txt file should never have been created, but delete it if it exists.
            new File("simpleName.txt").delete();
        }
    }

    // ------------------------------------------------------------------------
    // Helper: recursively delete a directory tree created by Files.createTempDirectory.
    // ------------------------------------------------------------------------
    private static void deleteRecursively(Path root) throws IOException {
        if (root == null || !Files.exists(root)) {
            return;
        }
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                    throws IOException {
                Files.deleteIfExists(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc)
                    throws IOException {
                Files.deleteIfExists(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
