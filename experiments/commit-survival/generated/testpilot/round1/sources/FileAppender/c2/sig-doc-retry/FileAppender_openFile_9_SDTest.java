package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.spi.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@code openFile(String)} method of {@link FileAppender}.
 */
public class FileAppender_openFile_9_SDTest {

    @Test
    public void testOpenFile() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a temporary directory that will be automatically cleaned up.
        Path tempDir = Files.createTempDirectory("logback-test-");
        // Build a nested file path that does NOT yet exist (including its parent dirs).
        File nestedFile = tempDir.resolve("subdir1/subdir2/app.log").toFile();
        assertFalse("Parent directories must not exist before the test", nestedFile.getParentFile().exists());

        // Create a FileAppender instance and give it a minimal context.
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());

        // ----- act -----------------------------------------------------------
        // Call the method under test.
        appender.openFile(nestedFile.getAbsolutePath());

        // ----- assert ---------------------------------------------------------
        // 1. The parent directories must have been created.
        assertTrue("Parent directories should be created by openFile",
                nestedFile.getParentFile().exists() && nestedFile.getParentFile().isDirectory());

        // 2. The file itself should now exist (ResilientFileOutputStream creates it on open).
        assertTrue("Log file should be created by openFile", nestedFile.isFile());

        // 3. The appender's output stream must be a ResilientFileOutputStream.
        //    The field is declared in the superclass OutputStreamAppender, so we use reflection.
        Field outputStreamField = FileAppender.class.getSuperclass().getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object os = outputStreamField.get(appender);
        assertNotNull("outputStream must not be null after openFile", os);
        assertTrue("outputStream must be an instance of ResilientFileOutputStream",
                os instanceof ResilientFileOutputStream);

        // ----- clean up -------------------------------------------------------
        // Close the appender to release the file handle and delete the temporary files.
        appender.stop();
        // Recursively delete the temporary directory.
        deleteRecursively(tempDir.toFile());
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
