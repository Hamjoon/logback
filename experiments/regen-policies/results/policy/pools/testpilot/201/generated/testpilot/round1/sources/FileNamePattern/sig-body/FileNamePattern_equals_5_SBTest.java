package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_equals_5_SBTest {

    @Test
    public void testEquals() {
        // Arrange
        Context context = new ContextBase();
        FileNamePattern patternA = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        FileNamePattern patternC = new FileNamePattern("different.txt", context);
        Object notAPattern = "just a string";

        // Act & Assert

        // Reflexive: object must be equal to itself
        assertTrue("Object should be equal to itself", patternA.equals(patternA));

        // Null comparison: must return false
        assertFalse("Object should not be equal to null", patternA.equals(null));

        // Different class comparison: must return false
        assertFalse("Object should not be equal to an instance of another class", patternA.equals(notAPattern));

        // Same pattern string: must be equal
        assertTrue("Objects with the same pattern should be equal", patternA.equals(patternB));
        // Symmetry check
        assertTrue("Symmetry: second object should also consider them equal", patternB.equals(patternA));

        // Different pattern string: must not be equal
        assertFalse("Objects with different patterns should not be equal", patternA.equals(patternC));
    }
}
