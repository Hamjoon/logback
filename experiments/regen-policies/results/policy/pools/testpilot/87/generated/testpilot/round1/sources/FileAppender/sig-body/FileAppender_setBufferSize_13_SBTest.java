package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_setBufferSize_13_SBTest {

    @Test
    public void testSetBufferSize() throws Exception {
        // create a FileAppender instance (generic type is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // 1️⃣ Verify that a non‑null FileSize is stored correctly
        FileSize size = new FileSize(2048L); // 2 KB
        appender.setBufferSize(size);

        Field bufferSizeField = FileAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        FileSize storedSize = (FileSize) bufferSizeField.get(appender);
        assertSame("The bufferSize field should reference the same FileSize instance that was set",
                size, storedSize);

        // 2️⃣ Verify that setting the buffer size to null clears the field
        appender.setBufferSize(null);
        FileSize clearedSize = (FileSize) bufferSizeField.get(appender);
        assertNull("The bufferSize field should be null after setting a null value", clearedSize);
    }
}
