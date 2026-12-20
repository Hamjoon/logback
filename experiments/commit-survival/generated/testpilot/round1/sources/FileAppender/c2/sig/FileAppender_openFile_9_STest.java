package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileAppender_openFile_9_STest {

    @Test
    public void testOpenFile() throws IOException {
        // Create a temporary file name that does not yet exist
        File temp = File.createTempFile("logback-test-", ".log");
        // Delete the file so that openFile will have to create it
        assertTrue("Unable to delete temp file", temp.delete());

        // Prepare the appender
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setAppend(false);               // we want truncation semantics
        appender.setFile(temp.getAbsolutePath()); // set the target file name

        // Invoke the method under test
        appender.openFile(temp.getAbsolutePath());

        // Verify that the file now exists
        assertTrue("File should have been created by openFile()", temp.exists());

        // Verify that the appender's output stream is a ResilientFileOutputStream
        assertNotNull("OutputStream should not be null after openFile()", appender.getOutputStream());
        assertTrue("OutputStream should be a ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);

        // Verify that the file is empty (length == 0) because we opened it with append = false
        assertEquals("File should be empty after opening with append=false", 0L, temp.length());

        // Clean up
        appender.stop();
        assertTrue("Unable to delete temporary file after test", temp.delete());
    }
}
