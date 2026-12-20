package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class FileNamePattern_getIntegerTokenConverter_7_STest {

    @Test
    public void testGetIntegerTokenConverter() throws Exception {
        // Prepare a Logback context (required by FileNamePattern)
        Context context = new ContextBase();

        // 1. Pattern that contains an integer token (%i)
        FileNamePattern patternWithInt = new FileNamePattern("log-%i.txt", context);
        Object intConverter = patternWithInt.getIntegerTokenConverter();

        // The converter should be discovered
        assertNotNull("IntegerTokenConverter should be non‑null for pattern containing %i", intConverter);

        // Verify that it extracts the integer correctly via reflection
        Method convertMethod = intConverter.getClass().getMethod("convert", String.class);
        Object extracted = convertMethod.invoke(intConverter, "log-42.txt");
        assertEquals("Converter should extract the integer token 42",
                Integer.valueOf(42), extracted);

        // 2. Pattern that does NOT contain an integer token
        FileNamePattern patternWithoutInt = new FileNamePattern("log.txt", context);
        Object missingConverter = patternWithoutInt.getIntegerTokenConverter();

        // The method should return null when no %i token is present
        assertNull("IntegerTokenConverter should be null for pattern without %i", missingConverter);
    }
}
