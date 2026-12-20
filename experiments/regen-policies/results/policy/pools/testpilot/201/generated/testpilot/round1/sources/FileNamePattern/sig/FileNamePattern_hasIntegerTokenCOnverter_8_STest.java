package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_hasIntegerTokenCOnverter_8_STest {

    @Test
    public void testHasIntegerTokenCOnverter() {
        // Arrange: a context required by FileNamePattern
        Context context = new ContextBase();

        // Pattern that contains the integer token %i
        FileNamePattern patternWithInt = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", context);
        // Pattern that does NOT contain the integer token
        FileNamePattern patternWithoutInt = new FileNamePattern("%d{yyyy-MM-dd}.log", context);
        // Pattern that contains a similar token but not the integer token (e.g., %I is not valid)
        FileNamePattern patternWithUpperI = new FileNamePattern("%d{yyyy-MM-dd}.%I.log", context);

        // Act & Assert
        assertTrue("Pattern with %i should report having an integer token converter",
                patternWithInt.hasIntegerTokenCOnverter());

        assertFalse("Pattern without %i should report not having an integer token converter",
                patternWithoutInt.hasIntegerTokenCOnverter());

        assertFalse("Pattern with %I (uppercase) should not be considered an integer token converter",
                patternWithUpperI.hasIntegerTokenCOnverter());
    }
}
