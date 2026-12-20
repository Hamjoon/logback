package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link TimeBasedArchiveRemover#getParentDir(File)}.
 */
public class TimeBasedArchiveRemover_getParentDir_7_STest {

    @Test
    public void testGetParentDir() throws Exception {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // ----- 1. Normal absolute file -----
        Path tempDirPath = Files.createTempDirectory("tba-remover-test");
        File tempDir = tempDirPath.toFile();
        File childFile = new File(tempDir, "child.txt");
        // Ensure the file exists (not strictly required for the method, but keeps the test realistic)
        assertTrue(childFile.createNewFile());

        File parent = remover.getParentDir(childFile);
        assertNotNull("Parent directory should not be null for a file inside a temp directory", parent);
        assertEquals("Parent directory should be the temp directory we created",
                tempDir.getAbsolutePath(), parent.getAbsolutePath());

        // Clean up the temporary files
        assertTrue(childFile.delete());
        assertTrue(tempDir.delete());

        // ----- 2. Relative file without a parent component -----
        File relativeFile = new File("relative.txt");
        // No parent component in the path, so getParentFile() would be null
        assertNull("Parent directory should be null for a relative file without a path separator",
                remover.getParentDir(relativeFile));

        // ----- 3. Null argument -----
        assertNull("Parent directory should be null when the argument is null",
                remover.getParentDir(null));
    }
}
