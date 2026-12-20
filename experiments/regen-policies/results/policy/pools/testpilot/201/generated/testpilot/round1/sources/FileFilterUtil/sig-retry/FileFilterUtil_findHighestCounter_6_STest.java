package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileFilterUtil_findHighestCounter_6_STest {

    @Test
    public void testFindHighestCounter() throws Exception {
        // create a temporary directory
        Path tempDir = Files.createTempDirectory("ffuTest");
        try {
            // create a mixture of matching and non‑matching files
            Files.createFile(tempDir.resolve("app.5.log"));
            Files.createFile(tempDir.resolve("app.2.log"));
            // note: we deliberately do NOT create "app.log" because it does not contain a counter
            Files.createFile(tempDir.resolve("other.9.log"));      // different stem

            File[] files = tempDir.toFile().listFiles();
            assertNotNull("listFiles() should not return null", files);

            // stemRegex that captures the numeric counter after "app."
            int highest = FileFilterUtil.findHighestCounter(files, "app\\.(\\d+)\\.log");
            assertEquals("The highest counter for stem 'app' should be 5", 5, highest);

            // stemRegex that matches no file – should return -1
            int none = FileFilterUtil.findHighestCounter(files, "nonexistent\\.(\\d+)\\.log");
            assertEquals("When no files match the stem regex the result should be -1", -1, none);
        } finally {
            // clean up the temporary files and directory
            File[] toDelete = tempDir.toFile().listFiles();
            if (toDelete != null) {
                for (File f : toDelete) {
                    f.delete();
                }
            }
            tempDir.toFile().delete();
        }
    }
}
