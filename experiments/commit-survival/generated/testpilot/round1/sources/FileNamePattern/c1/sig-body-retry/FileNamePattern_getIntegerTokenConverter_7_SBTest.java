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
        // No explicit start() call – the constructor already prepares the converter chain

        // Act & Assert – the integer token converter should be found
        assertNotNull(
                "IntegerTokenConverter should be present when %i is in the pattern",
                patternWithInt.getIntegerTokenConverter()
        );
        // The concrete class is package‑private, so we verify its simple name instead of using instanceof
        assertEquals(
                "Returned converter must be an instance of FileNamePattern.IntegerTokenConverter",
                "IntegerTokenConverter",
                patternWithInt.getIntegerTokenConverter().getClass().getSimpleName()
        );

        // Pattern that does NOT contain the integer token %i
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        // No explicit start() call needed here either

        // Act & Assert – the method should return null when no %i token exists
        assertNull(
                "IntegerTokenConverter should be null when pattern lacks %i",
                patternWithoutInt.getIntegerTokenConverter()
        );
    }
}
