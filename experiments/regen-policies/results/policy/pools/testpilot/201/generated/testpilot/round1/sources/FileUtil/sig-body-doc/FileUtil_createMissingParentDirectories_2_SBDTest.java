package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileUtil#createMissingParentDirectories(File)}.
 * The single test method covers several scenarios:
 * <ul>
 *   <li>File without a parent directory (should return {@code true}).</li>
 *   <li>File whose parent already exists (should return {@code true} and not modify the file system).</li>
 *   <li>File whose parent does not exist (should create the missing directories and return {@code true}).</li>
 * </ul>
 */
public class FileUtil_createMissingParentDirectories_2_SBDTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // 1. File with no parent (relative file name without any path separator)
        File noParentFile = new File("orphanFile.txt");
        // The method should simply return true
        assertTrue("Method should return true when file has no parent", 
                   FileUtil.createMissingParentDirectories(noParentFile));

        // 2. File with an existing parent directory
        Path existingParentDir = Files.createTempDirectory("existingParent");
        try {
            File existingParentFile = new File(existingParentDir.toFile(), "child.txt");
            // Parent already exists, method should return true and leave the FS unchanged
            assertTrue("Method should return true when parent already exists",
                       FileUtil.createMissingParentDirectories(existingParentFile));
            assertTrue("Parent directory must still exist after call",
                       existingParentDir.toFile().exists());
        } finally {
            // Cleanup
            Files.walk(existingParentDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }

        // 3. File with a missing parent directory hierarchy
        Path baseTempDir = Files.createTempDirectory("base");
        try {
            // Build a nested path that does not exist yet
            File missingParentFile = new File(baseTempDir.toFile(),
                                              "level1/level2/level3/missing.txt");
            File missingParentDir = missingParentFile.getParentFile();

            // Ensure the directory hierarchy does NOT exist before the call
            assertFalse("Pre‑condition: parent directories must not exist",
                        missingParentDir.exists());

            // Invoke the method – it should create the whole hierarchy and return true
            assertTrue("Method should create missing parent directories and return true",
                       FileUtil.createMissingParentDirectories(missingParentFile));

            // Verify that the directories were indeed created
            assertTrue("Parent directories should now exist after call",
                       missingParentDir.exists());
            assertTrue("All intermediate directories should exist",
                       new File(baseTempDir.toFile(), "level1").exists());
            assertTrue("All intermediate directories should exist",
                       new File(baseTempDir.toFile(), "level1/level2").exists());
            assertTrue("All intermediate directories should exist",
                       new File(baseTempDir.toFile(), "level1/level2/level3").exists());
        } finally {
            // Cleanup the whole temporary tree
            Files.walk(baseTempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
