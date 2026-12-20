package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_convertInt_11_SBTest {

    @Test
    public void testConvertInt() {
        // Arrange: create a FileNamePattern that contains the %i conversion token
        String patternStr = "test-%i.log";
        ContextBase context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern(patternStr, context);
        fileNamePattern.setContext(context);
        // No need to call start() – FileNamePattern does not implement LifeCycle in this version

        // Act & Assert: verify that convertInt formats the integer correctly
        assertEquals("test-0.log", fileNamePattern.convertInt(0));
        assertEquals("test-7.log", fileNamePattern.convertInt(7));
        assertEquals("test-123.log", fileNamePattern.convertInt(123));
    }
}
