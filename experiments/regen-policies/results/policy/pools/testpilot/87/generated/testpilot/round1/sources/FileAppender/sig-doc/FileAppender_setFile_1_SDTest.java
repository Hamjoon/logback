package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link FileAppender#setFile(String)}.
 */
public class FileAppender_setFile_1_SDTest {

    @Test
    public void testSetFile() throws Exception {
        // Arrange: create a temporary file name (the file itself need not exist yet)
        File temp = File.createTempFile("logback-test", ".log");
        // Delete it so that the appender will create it on start()
        assertTrue(temp.delete());

        String filePath = temp.getAbsolutePath();

        // Act: configure the appender
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(filePath);
        appender.start();

        // Assert: the getter reflects the value passed to setFile
        assertEquals("File property should be stored", filePath, appender.getFile());

        // The underlying output stream should be a ResilientFileOutputStream pointing to the same file
        assertTrue("OutputStream should be a ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) appender.getOutputStream();
        assertEquals("ResilientFileOutputStream should reference the same file",
                new File(filePath).getAbsoluteFile(),
                rfos.getFile().getAbsoluteFile());

        // The file should now exist on the filesystem
        assertTrue("File should be created after appender start", new File(filePath).exists());

        // Clean‑up
        appender.stop();
        assertTrue("File should be deletable after test", new File(filePath).delete());
    }
}
