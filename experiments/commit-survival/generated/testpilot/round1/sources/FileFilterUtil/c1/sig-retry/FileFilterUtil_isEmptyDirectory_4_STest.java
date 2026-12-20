package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#isEmptyDirectory(File)}.
 */
public class FileFilterUtil_isEmptyDirectory_4_STest {

    @Test
    public void testIsEmptyDirectory() throws IOException {
        // 1. Empty temporary directory → should be reported as empty
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        try {
            assertTrue("Empty directory should be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));
        } finally {
            // clean up the empty directory
            emptyDir.delete();
        }

        // 2. Directory containing a file → should NOT be reported as empty
        Path nonEmptyDirPath = Files.createTempDirectory("nonEmptyDir");
        File nonEmptyDir = nonEmptyDirPath.toFile();
        File childFile = new File(nonEmptyDir, "child.txt");
        try {
            // create a file inside the directory
            assertTrue("Failed to create child file", childFile.createNewFile());

            assertFalse("Directory with a file should not be reported as empty",
                    FileFilterUtil.isEmptyDirectory(nonEmptyDir));
        } finally {
            // clean up: delete child file then directory
            childFile.delete();
            nonEmptyDir.delete();
        }

        // 3. Passing a regular file (not a directory) → should throw IllegalArgumentException
        Path regularFilePath = Files.createTempFile("regularFile", ".tmp");
        File regularFile = regularFilePath.toFile();
        try {
            assertThrows("A regular file should cause IllegalArgumentException",
                    IllegalArgumentException.class,
                    () -> FileFilterUtil.isEmptyDirectory(regularFile));
        } finally {
            regularFile.delete();
        }
    }
}
