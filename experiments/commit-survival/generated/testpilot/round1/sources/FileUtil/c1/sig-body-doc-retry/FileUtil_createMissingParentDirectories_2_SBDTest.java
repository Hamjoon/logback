package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;   // <-- added import

public class FileUtil_createMissingParentDirectories_2_SBDTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // ---------- 1. No parent directory specified ----------
        File noParent = new File("orphanFile.txt"); // relative name, no path separator → parent == null
        boolean resultNoParent = FileUtil.createMissingParentDirectories(noParent);
        assertTrue("Method should return true when file has no parent", resultNoParent);
        // No side‑effects: the file should still not exist
        assertFalse("No file should be created by the method", noParent.exists());

        // ---------- 2. Missing parent directories ----------
        Path tempRoot = Files.createTempDirectory("fileutil-test-");
        try {
            Path nestedPath = tempRoot.resolve(Paths.get("level1", "level2", "test.txt"));
            File nestedFile = nestedPath.toFile();

            // Ensure the parent hierarchy does NOT exist yet
            assertFalse("Parent directory should not exist before call", nestedPath.getParent().toFile().exists());

            boolean resultNested = FileUtil.createMissingParentDirectories(nestedFile);
            assertTrue("Method should create missing parent directories and return true", resultNested);
            assertTrue("Parent directories must exist after call", nestedPath.getParent().toFile().exists());

            // ---------- 3. Parent path is a regular file (cannot be a directory) ----------
            Path fileAsParent = tempRoot.resolve("fileAsDir");
            Files.createFile(fileAsParent); // create a plain file
            File target = fileAsParent.resolve("inner.txt").toFile();

            boolean resultFailure = FileUtil.createMissingParentDirectories(target);
            assertFalse("Method should return false when parent exists as a file", resultFailure);
            // No directory should be created; the parent should remain a regular file, not a directory
            assertFalse("Parent should not be a directory", fileAsParent.toFile().isDirectory());

        } finally {
            // Clean up the temporary directory recursively
            Files.walk(tempRoot)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
