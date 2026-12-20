package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_STest {

    @Test
    public void testGetFile() throws Exception {
        // Create a fresh FileAppender instance (raw type is sufficient for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. Before any configuration the file name must be null
        assertNull("File name should be null before it is set", appender.getFile());

        // 2. Set a file name and verify that getFile() returns the same value
        String testPath = "target/testGetFile.log";
        appender.setFile(testPath);
        assertEquals("File name returned by getFile() must match the value set via setFile()", testPath, appender.getFile());

        // 3. Provide a context and start the appender – this should not change the stored file name
        appender.setContext(new ContextBase());
        appender.start();
        assertEquals("File name must remain unchanged after start()", testPath, appender.getFile());

        // 4. Clean up – stop the appender and delete the file that may have been created
        appender.stop();
        java.io.File f = new java.io.File(testPath);
        if (f.exists()) {
            assertTrue("Failed to delete temporary log file", f.delete());
        }
    }
}
