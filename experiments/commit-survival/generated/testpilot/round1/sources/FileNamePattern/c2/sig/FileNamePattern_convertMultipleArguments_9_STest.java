package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePattern_convertMultipleArguments_9_STest {

    @Test
    public void testConvertMultipleArguments() {
        // Arrange: create a Logback context and a FileNamePattern that contains
        // two conversion words – a date (%d) and an integer index (%i).
        Context context = new ContextBase();
        String pattern = "%d{yyyy-MM-dd}_%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Use a deterministic date (the epoch) and a known index value.
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 GMT
        int index = 7;

        // Act: invoke the method under test.
        String result = fileNamePattern.convertMultipleArguments(epoch, index);

        // Assert: the result should match the expected file name.
        assertEquals("1970-01-01_7.log", result);
    }
}
