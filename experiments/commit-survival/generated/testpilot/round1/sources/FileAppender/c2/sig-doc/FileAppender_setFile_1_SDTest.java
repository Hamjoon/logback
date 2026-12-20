package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileAppender#setFile(String)}.
 */
public class FileAppender_setFile_1_SDTest {

    @Test
    public void testSetFile() throws IOException {
        // Create a temporary file path (the file itself does not need to exist yet)
        File temp = File.createTempFile("logback-test-", ".log");
        // Delete it so that the appender will create it on start()
        assertTrue("Unable to delete temporary file before test", temp.delete());

        // Mock a Context – the appender only needs a non‑null context for internal use
        Context mockContext = Mockito.mock(Context.class);
        // The ContextUtil may request the "RESILIENCE_STRATEGY" object; return null is fine
        Mockito.when(mockContext.getObject(Mockito.anyString())).thenReturn(null);

        // Instantiate the appender and configure it
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(mockContext);
        appender.setFile(temp.getAbsolutePath());

        // Verify that the file name was stored correctly
        assertEquals("File name should be stored unchanged", temp.getAbsolutePath(), appender.getFile());

        // Start the appender – this should create the underlying ResilientFileOutputStream
        appender.start();

        try {
            // The output stream should be a ResilientFileOutputStream
            assertTrue("OutputStream should be a ResilientFileOutputStream after start()",
                    appender.getOutputStream() instanceof ResilientFileOutputStream);

            // The file should now exist on disk
            assertTrue("Log file should be created after appender.start()", temp.isFile());

            // Write a test line to ensure the stream works
            String testMessage = "JUnit test message";
            appender.doAppend(new ch.qos.logback.classic.spi.LoggingEvent(
                    null, // logger name (unused)
                    null, // logger (unused)
                    ch.qos.logback.classic.Level.INFO,
                    testMessage,
                    null,
                    null));

            // Flush and close to make sure data is written
            appender.stop();

            // Verify that the file contains the test message
            String content = new String(java.nio.file.Files.readAllBytes(temp.toPath()));
            assertTrue("Log file should contain the test message", content.contains(testMessage));
        } finally {
            // Ensure resources are released and the temporary file is removed
            appender.stop();
            if (temp.exists()) {
                assertTrue("Failed to delete temporary log file", temp.delete());
            }
        }
    }
}
