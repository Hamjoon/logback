package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;

/**
 * Tests the {@link FileAppender#start()} method.
 */
public class FileAppender_start_5_SDTest {

    @Test
    public void testStart() throws Exception {
        // Create a temporary file name and delete the file so that the appender can create it.
        File temp = File.createTempFile("logback-test", ".log");
        String filePath = temp.getAbsolutePath();
        assertTrue("Unable to delete temporary file before test", temp.delete());

        // Configure the appender.
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(filePath);
        appender.setAppend(false);          // non‑append mode
        // The setBufferedIO method is no longer present in recent Logback versions,
        // so we simply omit it. The default (unbuffered) behavior is sufficient for this test.

        // Invoke the method under test.
        appender.start();

        // Verify that the appender reports being started.
        assertTrue("Appender should be started", appender.isStarted());

        // Verify that the file property is correctly stored.
        assertEquals("File property should be the path we set", filePath, appender.getFile());

        // Verify that the output stream created by start() is a ResilientFileOutputStream.
        assertThat("OutputStream should be a ResilientFileOutputStream",
                appender.getOutputStream(),
                Matchers.instanceOf(ResilientFileOutputStream.class));

        // Verify that the file has been created on disk.
        File created = new File(filePath);
        assertTrue("File should exist after start()", created.exists());

        // Clean up.
        appender.stop();
        assertTrue("Unable to delete the created log file", created.delete());
    }
}
