package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_setBufferSize_13_SBTest {

    @Test
    public void testSetBufferSize() throws Exception {
        // Arrange: create a FileAppender instance and a FileSize to set
        FileAppender<Object> appender = new FileAppender<>();
        FileSize size = new FileSize(4096L); // 4 KiB

        // Act: invoke the method under test
        appender.setBufferSize(size);

        // Assert: the private field 'bufferSize' must now reference the same FileSize instance
        Field bufferSizeField = FileAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        Object actual = bufferSizeField.get(appender);
        assertSame("bufferSize field should reference the FileSize instance passed to setBufferSize",
                size, actual);
    }
}
