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
        // 1️⃣ Create a temporary directory – it is empty at this point.
        Path tempDirPath = Files.createTempDirectory("emptyDirTest");
        File tempDir = tempDirPath.toFile();

        try {
            // The directory is empty → should return true.
            assertTrue("Empty directory should be reported as empty",
                    FileFilterUtil.isEmptyDirectory(tempDir));

            // 2️⃣ Add a file inside the directory.
            Files.createTempFile(tempDirPath, "inner", ".txt");

            // Now the directory is not empty → should return false.
            assertFalse("Non‑empty directory should be reported as not empty",
                    FileFilterUtil.isEmptyDirectory(tempDir));

            // 3️⃣ Create a regular file (not a directory) and verify that an
            //     IllegalArgumentException is thrown.
            Path regularFilePath = Files.createTempFile("notADir", ".txt");
            File regularFile = regularFilePath.toFile();
            try {
                FileFilterUtil.isEmptyDirectory(regularFile);
                fail("Expected IllegalArgumentException when argument is not a directory");
            } catch (IllegalArgumentException expected) {
                // Expected path – nothing to do.
            } finally {
                // Clean up the regular file.
                regularFile.delete();
            }
        } finally {
            // Clean up everything created for the test.
            // Delete any files that may still be inside the temporary directory.
            File[] leftovers = tempDir.listFiles();
            if (leftovers != null) {
                for (File f : leftovers) {
                    f.delete();
                }
            }
            // Delete the temporary directory itself.
            tempDir.delete();
        }
    }
}
