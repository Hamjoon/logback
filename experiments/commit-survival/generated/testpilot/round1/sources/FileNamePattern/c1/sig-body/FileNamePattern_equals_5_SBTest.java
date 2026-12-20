package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class FileNamePattern_equals_5_SBTest {

    @Test
    public void testEquals() {
        // Arrange: create a mock Context required by FileNamePattern
        Context mockContext = Mockito.mock(Context.class);

        // Two instances with the same pattern string
        FileNamePattern patternA = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);

        // An instance with a different pattern string
        FileNamePattern patternC = new FileNamePattern("log-%d{yyyy-MM-dd}.log", mockContext);

        // Act & Assert

        // Reflexivity
        assertTrue("Object should be equal to itself", patternA.equals(patternA));

        // Symmetry & consistency for equal objects
        assertTrue("Objects with identical pattern strings should be equal", patternA.equals(patternB));
        assertTrue("Symmetric check", patternB.equals(patternA));

        // Inequality with different pattern
        assertFalse("Objects with different pattern strings should not be equal", patternA.equals(patternC));

        // Inequality with null
        assertFalse("Object should not be equal to null", patternA.equals(null));

        // Inequality with object of another class
        assertFalse("Object should not be equal to an instance of a different class", patternA.equals("some string"));
    }
}
