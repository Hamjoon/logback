package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_equals_5_SBTest {

    @Test
    public void testEquals() {
        // Arrange: create a simple context (required by FileNamePattern ctor)
        Context ctx = new ContextBase();

        // Two patterns with the same pattern string
        FileNamePattern p1 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);
        FileNamePattern p2 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);

        // A pattern with a different pattern string
        FileNamePattern p3 = new FileNamePattern("log-%d{yyyy-MM}.txt", ctx);

        // Act & Assert
        // Reflexive
        assertTrue(p1.equals(p1));

        // Symmetric & consistent for equal objects
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // Different pattern strings -> not equal
        assertFalse(p1.equals(p3));
        assertFalse(p3.equals(p1));

        // Comparison with null -> false
        assertFalse(p1.equals(null));

        // Comparison with different class -> false
        assertFalse(p1.equals("some string"));
    }
}
