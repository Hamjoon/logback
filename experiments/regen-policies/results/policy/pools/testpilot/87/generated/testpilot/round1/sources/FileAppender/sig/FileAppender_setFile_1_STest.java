package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Test for {@link FileAppender#setFile(String)}.
 */
public class FileAppender_setFile_1_STest {

    @Test
    public void testSetFile() throws Exception {
        // Create a temporary file name and delete the file so that the appender
        // will have to create it when started.
        File temp = File.createTempFile("logback-test", ".log");
        String filePath = temp.getAbsolutePath();
        assertTrue("Unable to delete temporary file before test", temp.delete());

        // Instantiate the appender and give it a minimal context.
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(ContextUtil.getContextBase());

        // Set the file name – this is the method under test.
        appender.setFile(filePath);

        // Verify that the internal state reflects the supplied file name.
        assertEquals("File name not stored correctly by setFile()", filePath, appender.getFile());

        // Starting the appender should cause the file to be created.
        appender.start();
        try {
            File created = new File(filePath);
            assertTrue("Log file should be created after appender.start()", created.exists());
        } finally {
            // Clean up: stop the appender and delete the file.
            appender.stop();
            new File(filePath).delete();
        }
    }
}
