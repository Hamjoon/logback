package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link FileNamePattern#convertMultipleArguments(Object[])}.
 */
public class FileNamePattern_convertMultipleArguments_9_STest {

    @Test
    public void testConvertMultipleArguments() {
        // Arrange: create a pattern that expects a date and an integer argument
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("%d{yyyy-MM-dd}_%i.log", context);

        // The date 0L corresponds to 1970-01-01 in UTC; the integer is 5
        Object[] args = new Object[] { new Date(0L), Integer.valueOf(5) };

        // Act: convert the arguments using the pattern
        String result = fileNamePattern.convertMultipleArguments(args);

        // Assert: the result should match the expected formatted file name
        assertEquals("1970-01-01_5.log", result);
    }
}
