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

        // Assert: the protected field 'bufferSize' must now contain the value supplied via FileSize.
        // The field type changed between Logback versions (int vs FileSize), so we handle both.
        Field bufferSizeField = FileAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        Object fieldValue = bufferSizeField.get(appender);

        if (fieldValue instanceof Number) {
            // Old Logback versions store the size as an int/Integer.
            int actualBufferSize = ((Number) fieldValue).intValue();
            assertEquals("bufferSize should be set to the integer value of the supplied FileSize",
                    (int) size.getSize(), actualBufferSize);
        } else if (fieldValue instanceof FileSize) {
            // Newer Logback versions store the size as a FileSize instance.
            long actualSize = ((FileSize) fieldValue).getSize();
            assertEquals("bufferSize should be set to the value of the supplied FileSize",
                    size.getSize(), actualSize);
        } else {
            fail("Unexpected type for bufferSize field: " + (fieldValue != null ? fieldValue.getClass() : "null"));
        }
    }
}
