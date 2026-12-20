package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.ContextBase;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileAppender#setBufferSize(FileSize)}.
 */
public class FileAppender_setBufferSize_13_STest {

    @Test
    public void testSetBufferSize() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file for the appender to write to
        File tempFile = File.createTempFile("fa-test", ".log");
        tempFile.deleteOnExit();

        // instantiate a FileAppender (type parameter is irrelevant for the test)
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);               // start with a clean file
        appender.start();                         // initialise the output stream

        // sanity check – the appender must be started and have a ResilientFileOutputStream
        assertTrue("Appender should be started", appender.isStarted());

        // obtain the private 'outputStream' field via reflection
        Field osField = FileAppender.class.getDeclaredField("outputStream");
        osField.setAccessible(true);
        Object osObject = osField.get(appender);
        assertNotNull("outputStream should not be null after start()", osObject);
        assertTrue("outputStream should be a ResilientFileOutputStream",
                osObject instanceof ResilientFileOutputStream);
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) osObject;

        // capture the original buffer size for later comparison (via reflection)
        Field rfosBufferField = ResilientFileOutputStream.class.getDeclaredField("bufferSize");
        rfosBufferField.setAccessible(true);
        long originalSize = ((Number) rfosBufferField.get(rfos)).longValue();

        // ----- act -----------------------------------------------------------
        // set a new buffer size (e.g., 2 KiB)
        FileSize newSize = new FileSize(2L * 1024L);
        appender.setBufferSize(newSize);

        // ----- assert --------------------------------------------------------
        // 1. The appender's private bufferSize field reflects the new value
        Field appenderBufferField = FileAppender.class.getDeclaredField("bufferSize");
        appenderBufferField.setAccessible(true);
        FileSize appenderBufferSize = (FileSize) appenderBufferField.get(appender);
        assertEquals("Appender's bufferSize field should be the new value",
                newSize, appenderBufferSize);

        // 2. The underlying ResilientFileOutputStream has been updated
        long rfosBufferSize = ((Number) rfosBufferField.get(rfos)).longValue();
        assertEquals("ResilientFileOutputStream buffer size should be updated",
                newSize.getSize(), rfosBufferSize);

        // 3. The buffer size really changed (sanity)
        assertNotEquals("Buffer size should have changed from the original",
                originalSize, rfosBufferSize);

        // clean up
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());
        tempFile.delete();
    }
}
