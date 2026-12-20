package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create a context and a pattern string
        Context context = new ContextBase();
        String pattern = "log-%d{yyyy-MM-dd}-%i.txt";

        // Act: instantiate FileNamePattern and invoke toString()
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);
        String result = fileNamePattern.toString();

        // Assert: toString() must return the original pattern unchanged
        assertEquals("FileNamePattern.toString() should return the original pattern",
                     pattern, result);
    }
}
