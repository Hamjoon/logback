package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class FileNamePattern_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a FileNamePattern with a typical rolling pattern
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        Context context = new ContextBase();               // provide the required Context
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Act: retrieve the string representation
        String result = fileNamePattern.toString();

        // Assert: the result should be exactly the original pattern
        assertEquals("FileNamePattern.toString() should return the original pattern",
                     pattern, result);
    }
}
