package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Tests the {@code openFile(String)} method of {@link FileAppender}.
 */
public class FileAppender_openFile_9_STest {

    @Test
    public void testOpenFile() throws IOException {
        // ----- arrange -------------------------------------------------------
        // Create a temporary directory for the test file
        Path tempDir = Files.createTempDirectory("logback-test-");
        Path logFile = tempDir.resolve("test.log");
        // Ensure the file does not exist before the call
        Files.deleteIfExists(logFile);

        // Initialise a FileAppender (raw type is sufficient for the test)
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());

        // ----- act -----------------------------------------------------------
        // The method under test
        appender.openFile(logFile.toString());

        // ----- assert --------------------------------------------------------
        // The file should now exist
        assertTrue("Log file should be created", Files.exists(logFile));

        // The appender's output stream must be a ResilientFileOutputStream
        assertThat(appender.getOutputStream(),
                Matchers.instanceOf(ResilientFileOutputStream.class));

        // The underlying ResilientFileOutputStream must point to the same file
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) appender.getOutputStream();
        assertEquals("ResilientFileOutputStream should reference the correct file",
                logFile.toAbsolutePath().toString(),
                rfos.getFile().getAbsolutePath());

        // ----- cleanup -------------------------------------------------------
        // Close resources and delete temporary files
        appender.stop();
        Files.deleteIfExists(logFile);
        Files.deleteIfExists(tempDir);
    }
}
