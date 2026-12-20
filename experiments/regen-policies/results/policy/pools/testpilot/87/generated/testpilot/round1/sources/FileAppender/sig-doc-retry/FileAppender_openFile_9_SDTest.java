package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextBase;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Tests the {@link FileAppender#openFile(String)} method.
 */
public class FileAppender_openFile_9_SDTest {

    @Test
    public void testOpenFile() throws IOException {
        // ----- arrange -------------------------------------------------------
        // Create a temporary directory and a file path inside it.
        Path tempDir = Files.createTempDirectory("logback-test-");
        File logFile = new File(tempDir.toFile(), "test.log");
        // Ensure the file does not exist before the call.
        assertFalse("Log file should not exist before openFile()", logFile.exists());

        // Create a FileAppender instance and give it a minimal context.
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        // We do not want to append to an existing file – start fresh.
        appender.setAppend(false);

        // ----- act -----------------------------------------------------------
        // Call the method under test.
        appender.openFile(logFile.getAbsolutePath());

        // ----- assert --------------------------------------------------------
        // 1. The appender should now remember the file name.
        assertEquals("File name should be stored in the appender",
                logFile.getAbsolutePath(), appender.getFile());

        // 2. The underlying output stream must be a ResilientFileOutputStream.
        assertTrue("Output stream should be a ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);

        // 3. The file must have been created on disk.
        assertTrue("Log file must exist after openFile()", logFile.exists());

        // 4. Writing through the appender's output stream must end up in the file.
        String payload = "logback-test-message";
        appender.getOutputStream().write(payload.getBytes("UTF-8"));
        appender.getOutputStream().flush();

        // Read back the file content.
        String fileContent = new String(Files.readAllBytes(logFile.toPath()), "UTF-8");
        assertEquals("File content should match what was written", payload, fileContent);

        // ----- cleanup -------------------------------------------------------
        // Close the appender (which closes the stream) and delete temporary files.
        appender.stop();

        // Recursively delete the temporary directory.
        try (Stream<Path> walk = Files.walk(tempDir)) {
            walk.sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException e) {
                        // If deletion fails, rethrow as unchecked to fail the test.
                        throw new RuntimeException(e);
                    }
                });
        }
    }
}
