package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_setBufferSize_13_SBTest {

    @Test
    public void testSetBufferSize() throws Exception {
        // Arrange: create a FileAppender instance and a new FileSize value
        FileAppender<Object> appender = new FileAppender<>();
        // FileSize does not have a String constructor; use the factory method instead
        FileSize newSize = FileSize.valueOf("10KB");

        // Act: set the buffer size
        appender.setBufferSize(newSize);

        // Assert: the private field 'bufferSize' now holds the value we set
        Field bufferSizeField = FileAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        Object fieldValue = bufferSizeField.get(appender);
        assertNotNull("bufferSize field should not be null after setting", fieldValue);
        assertTrue("bufferSize field should be of type FileSize", fieldValue instanceof FileSize);
        assertEquals("bufferSize field should match the value passed to setBufferSize",
                newSize, fieldValue);
    }
}
