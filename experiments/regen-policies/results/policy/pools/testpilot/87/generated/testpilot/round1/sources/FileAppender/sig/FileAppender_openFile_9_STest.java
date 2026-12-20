package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextBase;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileAppender#openFile(String)}.
 */
public class FileAppender_openFile_9_STest {

    @Test
    public void testOpenFile() throws Exception {
        // Create a temporary directory and a nested file path that does not yet exist
        Path tempDir = Files.createTempDirectory("logback-test-");
        Path nestedFile = tempDir.resolve("subdir").resolve("test.log");

        // Ensure the nested directory does not exist before the call
        assertFalse("Pre‑condition: subdir must not exist", Files.exists(nestedFile.getParent()));

        // Initialise the appender
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        // Use simple settings – no buffering, no appending, not prudent mode
        appender.setAppend(false);
        appender.setBufferedIO(false);
        appender.setPrudent(false);

        // Invoke the method under test
        appender.openFile(nestedFile.toString());

        // Verify that the directory hierarchy has been created
        assertTrue("The parent directory should have been created", Files.isDirectory(nestedFile.getParent()));
        // Verify that the file itself now exists
        assertTrue("The log file should have been created", Files.isRegularFile(nestedFile));

        // Verify that the appender's output stream is a ResilientFileOutputStream pointing to the same file
        OutputStream os = appender.getOutputStream();
        assertNotNull("OutputStream must not be null after openFile", os);
        assertTrue("OutputStream should be a ResilientFileOutputStream", os instanceof ResilientFileOutputStream);
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) os;
        assertEquals("ResilientFileOutputStream should reference the correct file",
                nestedFile.toString(), rfos.getFile());

        // Write a simple line and flush, then verify the content on disk
        String testMessage = "Hello‑Logback";
        os.write(testMessage.getBytes("UTF-8"));
        os.flush();

        String fileContent = new String(Files.readAllBytes(nestedFile), "UTF-8");
        assertEquals("File content should match what was written", testMessage, fileContent);

        // Clean‑up: close the appender and delete temporary files
        appender.stop(); // stops and closes the output stream
        FileUtil.deleteFileOrDir(tempDir.toFile());
    }
}
