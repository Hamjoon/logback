package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_equals_5_STest {

    @Test
    public void testEquals() {
        // Arrange: create a common Context and several FileNamePattern instances
        Context context = new ContextBase();

        FileNamePattern patternA = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);
        FileNamePattern patternDifferent = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);

        // Act & Assert: verify the contract of equals()
        // 1. Reflexive
        assertTrue("Object should be equal to itself", patternA.equals(patternA));

        // 2. Symmetric for equal objects
        assertTrue("Objects with identical pattern strings should be equal (A == B)", patternA.equals(patternB));
        assertTrue("Objects with identical pattern strings should be equal (B == A)", patternB.equals(patternA));

        // 3. Consistent inequality for different patterns
        assertFalse("Objects with different pattern strings should not be equal", patternA.equals(patternDifferent));

        // 4. Null comparison
        assertFalse("Object should not be equal to null", patternA.equals(null));

        // 5. Different type comparison
        assertFalse("Object should not be equal to an instance of a different class", patternA.equals("some string"));
    }
}
