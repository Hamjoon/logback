package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#equals(Object)}.
 *
 * The test verifies:
 * <ul>
 *   <li>Reflexivity – an instance equals itself.</li>
 *   <li>Symmetry and transitivity for two distinct instances with the same pattern.</li>
 *   <li>Inequality when the pattern differs.</li>
 *   <li>Proper handling of {@code null} and objects of other types.</li>
 * </ul>
 */
public class FileNamePattern_equals_5_STest {

    @Test
    public void testEquals() {
        // Arrange – create a mock Context (the actual Context is not used in equals)
        Context mockContext = Mockito.mock(Context.class);

        // Two instances with the same pattern string
        FileNamePattern patternA = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", mockContext);
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", mockContext);

        // An instance with a different pattern string
        FileNamePattern patternC = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);

        // Act & Assert
        // Reflexivity
        assertTrue("An object must be equal to itself", patternA.equals(patternA));

        // Symmetry / transitivity – two distinct objects with identical pattern strings
        assertTrue("Objects with identical pattern strings should be equal", patternA.equals(patternB));
        assertTrue("Equality must be symmetric", patternB.equals(patternA));

        // Inequality – different pattern strings
        assertFalse("Objects with different pattern strings must not be equal", patternA.equals(patternC));
        assertFalse("Inequality must be symmetric", patternC.equals(patternA));

        // Null comparison
        assertFalse("Object must not be equal to null", patternA.equals(null));

        // Different type comparison
        assertFalse("Object must not be equal to an instance of another class", patternA.equals("some string"));
    }
}
