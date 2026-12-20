package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: define a pattern that includes date and index tokens
        String pattern = "mylog-%d{yyyy-MM-dd}.%i.log";

        // Use a real Context implementation; ContextBase is a simple concrete class
        Context context = new ContextBase();

        // Act: create the FileNamePattern instance
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);

        // Assert: toString() must return the original pattern unchanged
        assertEquals("FileNamePattern.toString() should return the original pattern",
                     pattern, fileNamePattern.toString());
    }
}
