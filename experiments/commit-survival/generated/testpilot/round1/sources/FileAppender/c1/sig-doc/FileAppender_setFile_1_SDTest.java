package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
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
        // Create a temporary file name (the file itself is not created yet)
        File temp = File.createTempFile("logback-test-", ".log");
        // Delete it so that the appender can create it later if needed
        assertTrue("Unable to delete temporary file", temp.delete());
        String tempPath = temp.getAbsolutePath();

        // Instantiate the appender and give it a minimal context
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(ContextUtil.getContextBase());

        // Invoke the method under test
        appender.setFile(tempPath);

        // Verify that the internal state reflects the supplied file name
        assertEquals("File name should be stored unchanged", tempPath, appender.getFile());

        // Clean‑up: ensure the temporary file does not linger if the appender created it
        if (temp.exists()) {
            assertTrue("Failed to delete file created by appender", temp.delete());
        }
    }
}
