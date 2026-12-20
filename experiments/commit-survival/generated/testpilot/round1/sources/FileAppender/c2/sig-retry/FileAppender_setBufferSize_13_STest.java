package ch.qos.logback.core;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.ResilientFileOutputStream;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_setBufferSize_13_STest {

    @Test
    public void testSetBufferSize() throws IOException, NoSuchFieldException, IllegalAccessException {
        // create a temporary file for the appender to write to
        File temp = File.createTempFile("logback-test", ".log");
        temp.deleteOnExit();

        // instantiate the appender and configure it
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(temp.getAbsolutePath());

        // start the appender – this creates a ResilientFileOutputStream internally
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // verify the default buffer size (logback's default is 8KB)
        int defaultSize = appender.getBufferSize();
        assertEquals("Default buffer size should be 8KB", 8192, defaultSize);

        // change the buffer size
        FileSize newSize = new FileSize(16384L); // 16KB
        appender.setBufferSize(newSize);

        // the appender's getter must reflect the new value
        assertEquals("Appender's bufferSize field must be updated",
                16384, appender.getBufferSize());

        // the underlying ResilientFileOutputStream must also have been updated
        // get the output stream created by the appender
        OutputStream os = appender.getOutputStream();
        assertNotNull("OutputStream should not be null after start", os);
        assertTrue("OutputStream should be a ResilientFileOutputStream",
                os instanceof ResilientFileOutputStream);

        // use reflection to read the private 'bufferSize' field of ResilientFileOutputStream
        Field bufferSizeField = ResilientFileOutputStream.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        int actualBufferSize = (int) bufferSizeField.get(os);

        assertEquals("ResilientFileOutputStream must receive the new buffer size",
                16384, actualBufferSize);

        // clean up
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());
    }
}
