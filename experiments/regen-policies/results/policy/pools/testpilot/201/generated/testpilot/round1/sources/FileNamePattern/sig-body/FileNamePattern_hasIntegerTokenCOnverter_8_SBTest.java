package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class FileNamePattern_hasIntegerTokenCOnverter_8_SBTest {

    @Test
    public void testHasIntegerTokenCOnverter() {
        // Arrange – a context required by FileNamePattern
        Context context = new ContextBase();

        // Pattern that contains the integer token (%i)
        FileNamePattern patternWithInt = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);
        // Pattern that does NOT contain the integer token
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);

        // Act & Assert
        assertTrue("Pattern with %i should report an integer token converter",
                patternWithInt.hasIntegerTokenCOnverter());

        assertFalse("Pattern without %i should not report an integer token converter",
                patternWithoutInt.hasIntegerTokenCOnverter());
    }
}
