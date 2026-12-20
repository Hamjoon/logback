package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.spi.ContextBase;   // corrected import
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
public class FileAppender_openFile_9_SBDTest {

    /**
     * A concrete subclass that exposes {@code openFile} for testing.
     */
    private static class TestFileAppender extends FileAppender<Object> {
        void callOpenFile(String fileName) throws IOException {
            super.openFile(fileName);
        }
    }

    @Test
    public void testOpenFile() throws Exception {
        // create a temporary directory that will be automatically cleaned up
        Path tempDir = Files.createTempDirectory("logback-test-");
        try {
            // a nested, non‑existent directory inside the temp directory
            Path nestedDir = tempDir.resolve("a/b/c");
            Path logFile = nestedDir.resolve("test.log");

            // sanity check – the directory must not exist before the call
            assertFalse("Parent directory should not exist before openFile", Files.exists(nestedDir));

            // set up the appender
            TestFileAppender appender = new TestFileAppender();
            appender.setContext(new ContextBase());

            // invoke the method under test
            appender.callOpenFile(logFile.toString());

            // 1. parent directories must have been created
            assertTrue("Parent directories must be created", Files.isDirectory(nestedDir));

            // 2. the output stream must be a ResilientFileOutputStream
            Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
            outField.setAccessible(true);
            Object outObj = outField.get(appender);
            assertNotNull("outputStream should be set", outObj);
            assertTrue("outputStream should be a ResilientFileOutputStream",
                    outObj instanceof ResilientFileOutputStream);
            ResilientFileOutputStream rfos = (ResilientFileOutputStream) outObj;

            // 3. the ResilientFileOutputStream must reference the correct file
            Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
            fileField.setAccessible(true);
            File actualFile = (File) fileField.get(rfos);
            assertEquals("ResilientFileOutputStream should point to the requested file",
                    logFile.toFile().getAbsolutePath(),
                    actualFile.getAbsolutePath());

            // 4. the file itself should now exist (the stream creates it lazily on first write,
            //    but the constructor of ResilientFileOutputStream creates the file)
            assertTrue("Log file should exist after openFile", Files.isRegularFile(logFile));
        } finally {
            // clean up the temporary directory recursively
            deleteRecursively(tempDir.toFile());
        }
    }

    /** Helper that deletes a directory tree. */
    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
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
