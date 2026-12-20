package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_getIntegerTokenConverter_7_SBTest {

    @Test
    public void testGetIntegerTokenConverter() {
        // Arrange – a context required by FileNamePattern
        Context context = new ContextBase();

        // Pattern that contains the integer token %i
        FileNamePattern patternWithInt = new FileNamePattern("log-%i.txt", context);
        patternWithInt.start(); // initialise the internal converter chain

        // Act & Assert – the integer token converter should be found
        assertNotNull("IntegerTokenConverter should be present when %i is in the pattern",
                patternWithInt.getIntegerTokenConverter());
        assertTrue("Returned converter must be an instance of FileNamePattern.IntegerTokenConverter",
                patternWithInt.getIntegerTokenConverter() instanceof FileNamePattern.IntegerTokenConverter);

        // Pattern that does NOT contain the integer token %i
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        patternWithoutInt.start(); // initialise the internal converter chain

        // Act & Assert – the method should return null when no %i token exists
        assertNull("IntegerTokenConverter should be null when pattern lacks %i",
                patternWithoutInt.getIntegerTokenConverter());
    }
}
