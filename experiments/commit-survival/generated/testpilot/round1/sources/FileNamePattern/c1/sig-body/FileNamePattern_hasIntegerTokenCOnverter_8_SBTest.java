package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_hasIntegerTokenCOnverter_8_SBTest {

    @Test
    public void testHasIntegerTokenCOnverter() {
        // Arrange: create a context required by FileNamePattern
        Context context = new ContextBase();

        // Case 1: pattern contains an integer token (%i) – should return true
        FileNamePattern patternWithInt = new FileNamePattern("log-%i.txt", context);
        assertTrue("Pattern with %i should report having an IntegerTokenConverter",
                patternWithInt.hasIntegerTokenCOnverter());

        // Case 2: pattern does NOT contain an integer token – should return false
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        assertFalse("Pattern without %i should report NOT having an IntegerTokenConverter",
                patternWithoutInt.hasIntegerTokenCOnverter());
    }
}
