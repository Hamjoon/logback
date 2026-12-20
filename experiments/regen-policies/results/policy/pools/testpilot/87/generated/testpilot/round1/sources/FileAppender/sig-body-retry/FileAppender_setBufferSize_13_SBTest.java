package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_setBufferSize_13_SBTest {

    @Test
    public void testSetBufferSizeWithNonNullValue() throws Exception {
        // create a FileAppender instance (generic type is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Verify that a non‑null FileSize is stored correctly
        FileSize size = new FileSize(2048L); // 2 KB
        appender.setBufferSize(size);

        Field bufferSizeField = FileAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        FileSize storedSize = (FileSize) bufferSizeField.get(appender);
        assertSame(
                "The bufferSize field should reference the same FileSize instance that was set",
                size,
                storedSize
        );
    }

    @Test
    public void testSetBufferSizeWithNullThrowsNPE() {
        // create a FileAppender instance (generic type is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Verify that passing null to setBufferSize results in a NullPointerException
        NullPointerException thrown = assertThrows(
                NullPointerException.class,
                () -> appender.setBufferSize(null)
        );
        assertEquals(
                "bufferSize must not be null",
                thrown.getMessage()
        );
    }
}
