package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileFilterUtil_isEmptyDirectory_4_SBTest {

    @Test
    public void testIsEmptyDirectory() throws IOException {
        // 1. Create a temporary empty directory and verify it is reported as empty.
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        try {
            assertTrue("Empty directory should be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));

            // 2. Add a file inside the directory and verify it is no longer empty.
            Files.createTempFile(emptyDirPath, "inner", ".txt");
            assertFalse("Directory containing a file should not be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));

            // 3. Pass a regular file (not a directory) and expect IllegalArgumentException.
            Path regularFilePath = Files.createTempFile("regularFile", ".txt");
            File regularFile = regularFilePath.toFile();
            try {
                FileFilterUtil.isEmptyDirectory(regularFile);
                fail("Expected IllegalArgumentException when argument is not a directory");
            } catch (IllegalArgumentException e) {
                // expected
                assertTrue(e.getMessage().contains("must be a directory"));
            } finally {
                regularFile.delete();
            }
        } finally {
            // Clean up the temporary directory recursively.
            deleteRecursively(emptyDir);
        }
    }

    // Helper to delete a directory tree.
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
