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
        // 1. Empty temporary directory → should be true
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        try {
            assertTrue("Empty directory should be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));

            // 2. Directory containing a file → should be false
            Path innerFile = Files.createFile(emptyDirPath.resolve("inner.txt"));
            assertFalse("Directory with a file should not be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));

            // 3. Regular file (not a directory) → should be false
            Path regularFilePath = Files.createTempFile("regular", ".txt");
            File regularFile = regularFilePath.toFile();
            try {
                assertFalse("A regular file should not be reported as an empty directory",
                        FileFilterUtil.isEmptyDirectory(regularFile));
            } finally {
                Files.deleteIfExists(regularFilePath);
            }

            // 4. Non‑existent path → should be false
            File nonExistent = new File(emptyDir, "doesNotExist");
            assertFalse("A non‑existent path should not be reported as an empty directory",
                    FileFilterUtil.isEmptyDirectory(nonExistent));
        } finally {
            // Cleanup: delete inner file then the temporary directory
            Files.deleteIfExists(emptyDirPath.resolve("inner.txt"));
            Files.deleteIfExists(emptyDirPath);
        }
    }
}
