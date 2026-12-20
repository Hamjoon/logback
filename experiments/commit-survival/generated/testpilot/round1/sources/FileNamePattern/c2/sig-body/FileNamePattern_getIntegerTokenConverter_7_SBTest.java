package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_getIntegerTokenConverter_7_SBTest {

    @Test
    public void testGetIntegerTokenConverter() {
        // Arrange – a pattern that contains an integer token (%i)
        Context ctx = new ContextBase();
        FileNamePattern patternWithInt = new FileNamePattern("log-%i.log", ctx);

        // Act
        FileNamePattern.IntegerTokenConverter intConv = patternWithInt.getIntegerTokenConverter();

        // Assert – the integer token converter should be found
        assertNotNull("IntegerTokenConverter should be present when pattern contains %i", intConv);
        assertTrue("Returned converter must be an instance of IntegerTokenConverter",
                intConv instanceof FileNamePattern.IntegerTokenConverter);

        // Arrange – a pattern that does NOT contain an integer token
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.log", ctx);

        // Act
        FileNamePattern.IntegerTokenConverter missingIntConv = patternWithoutInt.getIntegerTokenConverter();

        // Assert – no integer token converter should be found
        assertNull("IntegerTokenConverter should be null when pattern does not contain %i", missingIntConv);
    }
}
