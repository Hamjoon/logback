package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_convertMultipleArguments_9_STest {

    @Test
    public void testConvertMultipleArguments() {
        // Arrange: a pattern without any conversion specifiers.
        FileNamePattern fileNamePattern = new FileNamePattern("static-file.log", new ContextBase());

        // Act: invoke convertMultipleArguments with a variety of arguments.
        String result = fileNamePattern.convertMultipleArguments("first", 42, null, new Object());

        // Assert: the result should be exactly the original pattern, unchanged.
        assertEquals("static-file.log", result);
    }
}
