package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link TimeBasedArchiveRemover#getParentDir(File)}.
 */
public class TimeBasedArchiveRemover_getParentDir_7_STest {

    /**
     * Simple subclass that exposes the protected {@code getParentDir} method.
     */
    private static class ExposedRemover extends TimeBasedArchiveRemover {
        File exposeGetParentDir(File f) {
            return super.getParentDir(f);
        }
    }

    @Test
    public void testGetParentDir() throws IOException {
        ExposedRemover remover = new ExposedRemover();

        // 1. Normal file with a parent directory
        Path tempFile = Files.createTempFile("logback-test-", ".log");
        File file = tempFile.toFile();
        File expectedParent = file.getParentFile();
        assertNotNull("Temp file should have a parent directory", expectedParent);
        assertEquals(expectedParent, remover.exposeGetParentDir(file));

        // 2. File without a parent (relative file name without any path component)
        File relativeFile = new File("just-a-filename.log");
        assertNull("Relative file without path component should yield null parent",
                remover.exposeGetParentDir(relativeFile));

        // 3. Null argument should be handled gracefully (return null)
        assertNull("Null argument should return null", remover.exposeGetParentDir(null));

        // Clean up the temporary file
        Files.deleteIfExists(tempFile);
    }
}
