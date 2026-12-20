package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_setBufferSize_13_SBTest {

    @Test
    public void testSetBufferSize() throws Exception {
        // Arrange: create a FileAppender instance and a FileSize value
        FileAppender<Object> appender = new FileAppender<>();
        FileSize expectedSize = new FileSize(12345L); // 12 345 bytes

        // Act: invoke the method under test
        appender.setBufferSize(expectedSize);

        // Assert: the private field 'bufferSize' must now hold the same instance
        Field bufferSizeField = FileAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        FileSize actualSize = (FileSize) bufferSizeField.get(appender);

        assertEquals("bufferSize field should be set to the value passed to setBufferSize",
                expectedSize, actualSize);
    }
}
