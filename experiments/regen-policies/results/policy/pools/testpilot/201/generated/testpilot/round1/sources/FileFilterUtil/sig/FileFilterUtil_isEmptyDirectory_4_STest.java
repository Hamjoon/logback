package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileFilterUtil_isEmptyDirectory_4_STest {

    @Test
    public void testIsEmptyDirectory() throws IOException {
        // Create a temporary directory – it should be empty initially.
        Path tempDirPath = Files.createTempDirectory("emptyDirTest");
        File tempDir = tempDirPath.toFile();

        try {
            // Empty directory → true
            assertTrue("Directory should be reported as empty", FileFilterUtil.isEmptyDirectory(tempDir));

            // Add a regular file inside the directory.
            File innerFile = new File(tempDir, "inner.txt");
            Files.write(innerFile.toPath(), "sample".getBytes());

            // Now the directory is not empty → false
            assertFalse("Directory with a file should not be reported as empty", FileFilterUtil.isEmptyDirectory(tempDir));

            // Passing a regular file (not a directory) should also return false.
            assertFalse("A regular file should not be reported as an empty directory", FileFilterUtil.isEmptyDirectory(innerFile));
        } finally {
            // Cleanup: delete the file and directory regardless of test outcome.
            // Delete inner file if it exists.
            File[] contents = tempDir.listFiles();
            if (contents != null) {
                for (File f : contents) {
                    f.delete();
                }
            }
            tempDir.delete();
        }
    }
}
