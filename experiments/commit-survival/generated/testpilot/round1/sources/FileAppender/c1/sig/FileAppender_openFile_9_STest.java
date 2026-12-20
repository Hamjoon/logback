package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the {@code openFile(String)} method of {@link FileAppender}.
 */
public class FileAppender_openFile_9_STest {

    @Test
    public void testOpenFile() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a temporary file path (the file itself does not need to exist yet)
        File tempFile = File.createTempFile("logback-test-", ".log");
        // Delete it so that openFile will create a fresh file
        assertTrue("Unable to delete temporary file before test", tempFile.delete());

        // Instantiate a FileAppender (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();
        // A minimal context is required for the appender to work correctly
        appender.setContext(new ContextBase());

        // ----- act -----------------------------------------------------------
        // The method under test – it should create the file and initialise the output stream
        appender.openFile(tempFile.getAbsolutePath());

        // ----- assert ---------------------------------------------------------
        // 1. The file must now exist
        assertTrue("File should have been created by openFile()", tempFile.exists());

        // 2. The appender's output stream must be a ResilientFileOutputStream
        Field outputStreamField = FileAppender.class.getSuperclass().getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object outputStream = outputStreamField.get(appender);
        assertNotNull("outputStream should not be null after openFile()", outputStream);
        assertTrue("outputStream should be an instance of ResilientFileOutputStream",
                outputStream instanceof ResilientFileOutputStream);

        // 3. The ResilientFileOutputStream should be bound to the same file we passed
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) outputStream;
        assertEquals("ResilientFileOutputStream should reference the correct file",
                tempFile.getAbsolutePath(), rfos.getFile().getAbsolutePath());

        // ----- cleanup --------------------------------------------------------
        // Close the appender to release resources and delete the temporary file
        appender.stop();
        assertTrue("Unable to delete temporary file after test", tempFile.delete());
    }
}
