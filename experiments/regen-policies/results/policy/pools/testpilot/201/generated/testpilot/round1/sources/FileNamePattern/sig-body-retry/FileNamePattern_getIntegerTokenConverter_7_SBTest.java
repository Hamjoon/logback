package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_getIntegerTokenConverter_7_SBTest {

    @Test
    public void testGetIntegerTokenConverter() {
        // Context required by FileNamePattern
        Context context = new ContextBase();

        // Pattern that contains an integer token (%i)
        FileNamePattern patternWithInt = new FileNamePattern("log-%i.txt", context);
        // No explicit start() needed; token converters are initialized lazily
        assertNotNull(
                "IntegerTokenConverter should be present when pattern contains %i",
                patternWithInt.getIntegerTokenConverter()
        );

        // Pattern that does NOT contain an integer token
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        // No explicit start() needed
        assertNull(
                "IntegerTokenConverter should be null when pattern does not contain %i",
                patternWithoutInt.getIntegerTokenConverter()
        );
    }
}
