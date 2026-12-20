package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileAppender#setFile(String)}.
 */
public class FileAppender_setFile_1_SDTest {

    @Test
    public void testSetFile() throws IOException {
        // Create a temporary file name (the file itself must NOT exist yet)
        File temp = File.createTempFile("logback-test-", ".log");
        // Delete it so that setFile points to a non‑existing file – this is the normal use case.
        assertTrue("Unable to delete temporary file", temp.delete());
        String filePath = temp.getAbsolutePath();

        // Instantiate the appender (raw type is sufficient for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // Provide a minimal context – required for start()
        // In recent Logback versions ContextUtil does not expose getContextBase(),
        // so we create a ContextBase directly.
        appender.setContext(new ContextBase());

        // ---- Exercise the method under test ----
        appender.setFile(filePath);

        // Verify that the internal file name was stored correctly
        assertEquals("File name not stored correctly by setFile()", filePath, appender.getFile());

        // At this point the file must not exist because the appender has not been started yet
        assertFalse("File should not exist before appender.start()", new File(filePath).exists());

        // Start the appender – this should create the file and the underlying output stream
        appender.start();

        // Verify that the file now exists
        File created = new File(filePath);
        assertTrue("File was not created after appender.start()", created.isFile());

        // Verify that the output stream is a ResilientFileOutputStream (the default for FileAppender)
        assertTrue("OutputStream is not a ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);

        // Clean up
        appender.stop();
        assertTrue("Unable to delete the log file during cleanup", created.delete());
    }
}
