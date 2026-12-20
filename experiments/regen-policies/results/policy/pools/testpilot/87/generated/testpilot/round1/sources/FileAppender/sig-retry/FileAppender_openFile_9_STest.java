package ch.qos.logback.core;

import ch.qos.logback.core.util.ContextBase;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link FileAppender#openFile(String)}.
 */
public class FileAppender_openFile_9_STest {

    @Test
    public void testOpenFile() throws Exception {
        // Create a temporary directory and a nested file path that does not yet exist
        Path tempDir = Files.createTempDirectory("logback-test-");
        Path nestedFile = tempDir.resolve("subdir").resolve("test.log");

        // Ensure the nested directory does not exist before the call
        assertFalse("Pre‑condition: subdir must not exist", Files.exists(nestedFile.getParent()));

        // Initialise the appender
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        // Use simple settings – no appending, not prudent mode
        appender.setAppend(false);
        appender.setPrudent(false);
        // BufferedIO handling is no longer required for recent Logback versions;
        // the default (unbuffered) behaviour is sufficient for this test.

        // Invoke the method under test
        appender.openFile(nestedFile.toString());

        // Verify that the directory hierarchy has been created
        assertTrue("The parent directory should have been created", Files.isDirectory(nestedFile.getParent()));
        // Verify that the file itself now exists
        assertTrue("The log file should have been created", Files.isRegularFile(nestedFile));

        // Verify that the appender's output stream is a ResilientFileOutputStream pointing to the same file
        OutputStream os = appender.getOutputStream();
        assertNotNull("OutputStream must not be null after openFile", os);
        assertTrue("OutputStream should be a ResilientFileOutputStream", os instanceof ResilientFileOutputStream);
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) os;
        assertEquals("ResilientFileOutputStream should reference the correct file",
                nestedFile.toString(), rfos.getFile());

        // Write a simple line and flush, then verify the content on disk
        String testMessage = "Hello‑Logback";
        os.write(testMessage.getBytes(StandardCharsets.UTF_8));
        os.flush();

        String fileContent = new String(Files.readAllBytes(nestedFile), StandardCharsets.UTF_8);
        assertEquals("File content should match what was written", testMessage, fileContent);

        // Clean‑up: close the appender and delete temporary files
        appender.stop(); // stops and closes the output stream
        deleteRecursively(tempDir);
    }

    /**
     * Recursively delete a directory tree.
     */
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parents
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException e) {
                        // ignore – test cleanup, not critical
                    }
                });
    }
}
