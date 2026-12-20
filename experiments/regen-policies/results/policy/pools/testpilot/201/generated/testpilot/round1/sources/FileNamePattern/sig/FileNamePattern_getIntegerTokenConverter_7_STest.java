package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_getIntegerTokenConverter_7_STest {

    @Test
    public void testGetIntegerTokenConverter() {
        // Prepare a Logback context (required by FileNamePattern)
        Context context = new ContextBase();

        // 1. Pattern that contains an integer token (%i)
        FileNamePattern patternWithInt = new FileNamePattern("log-%i.txt", context);
        FileNamePattern.IntegerTokenConverter intConverter = patternWithInt.getIntegerTokenConverter();

        // The converter should be discovered
        assertNotNull("IntegerTokenConverter should be non‑null for pattern containing %i", intConverter);
        // It should be of the expected inner type
        assertTrue("Converter should be instance of FileNamePattern.IntegerTokenConverter",
                intConverter instanceof FileNamePattern.IntegerTokenConverter);
        // Verify that it extracts the integer correctly
        Integer extracted = intConverter.convert("log-42.txt");
        assertEquals("Converter should extract the integer token 42", Integer.valueOf(42), extracted);

        // 2. Pattern that does NOT contain an integer token
        FileNamePattern patternWithoutInt = new FileNamePattern("log.txt", context);
        FileNamePattern.IntegerTokenConverter missingConverter = patternWithoutInt.getIntegerTokenConverter();

        // The method should return null when no %i token is present
        assertNull("IntegerTokenConverter should be null for pattern without %i", missingConverter);
    }
}
