package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_setBufferSize_13_STest {

    @Test
    public void testSetBufferSize() throws Exception {
        // Arrange: create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Use a known size – 32 KB (32 * 1024 = 32768 bytes)
        FileSize size = FileSize.valueOf("32KB");

        // Act: invoke the method under test
        appender.setBufferSize(size);

        // Assert: the protected field 'bufferSize' must now contain the integer value of the size
        Field bufferSizeField = FileAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        int actualBufferSize = (int) bufferSizeField.get(appender);

        assertEquals("bufferSize should be set to the value supplied via FileSize",
                (int) size.getSize(), actualBufferSize);
    }
}
