package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class FileNamePattern_equals_5_STest {

    @Test
    public void testEquals() {
        // Arrange – create a shared context
        Context ctx = new ContextBase();

        // Two instances with the same pattern string
        FileNamePattern patternA = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", ctx);
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", ctx);

        // An instance with a different pattern string
        FileNamePattern patternC = new FileNamePattern("log-%d{yyyy-MM-dd}.log", ctx);

        // Act & Assert – equality contract
        // Reflexive
        assertTrue(patternA.equals(patternA));

        // Symmetric and consistent for equal objects
        assertTrue(patternA.equals(patternB));
        assertTrue(patternB.equals(patternA));

        // Different pattern → not equal
        assertFalse(patternA.equals(patternC));
        assertFalse(patternC.equals(patternA));

        // Comparison with null → not equal
        assertFalse(patternA.equals(null));

        // Comparison with an unrelated type → not equal
        assertFalse(patternA.equals("some string"));
    }
}
