package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange – create a simple Logback context
        Context context = new ContextBase();

        // First pattern with a date token and an index token
        String pattern1 = "log-%d{yyyy-MM-dd}.%i.txt";
        FileNamePattern fileNamePattern1 = new FileNamePattern(pattern1, context);

        // Second pattern with a different arrangement (still contains tokens)
        String pattern2 = "archive-%i-%d{yyyyMMdd}.log";
        FileNamePattern fileNamePattern2 = new FileNamePattern(pattern2, context);

        // Act & Assert – toString() should return the original pattern string unchanged
        assertEquals("toString() should return the original pattern for pattern1",
                     pattern1, fileNamePattern1.toString());

        assertEquals("toString() should return the original pattern for pattern2",
                     pattern2, fileNamePattern2.toString());
    }
}
