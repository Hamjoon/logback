package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_hasIntegerTokenCOnverter_8_SBTest {

    @Test
    public void testHasIntegerTokenCOnverter() {
        // Arrange: a Logback context (can be a simple ContextBase)
        Context context = new ContextBase();

        // Pattern that contains the integer token %i
        FileNamePattern patternWithInt = new FileNamePattern("log-%i.txt", context);
        // Pattern that does NOT contain the integer token %i
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);

        // Act & Assert
        assertTrue("Pattern with %i should report having an IntegerTokenConverter",
                patternWithInt.hasIntegerTokenCOnverter());

        assertFalse("Pattern without %i should report NOT having an IntegerTokenConverter",
                patternWithoutInt.hasIntegerTokenCOnverter());
    }
}
