package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#hashCode()}.
 */
public class FileNamePattern_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Arrange: create a mock Context (FileNamePattern needs a Context but does not use it for hashCode)
        Context mockContext = Mockito.mock(Context.class);

        // Two instances with the same pattern string
        String patternStr = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fnp1 = new FileNamePattern(patternStr, mockContext);
        FileNamePattern fnp2 = new FileNamePattern(patternStr, mockContext);

        // Expected hash code according to the implementation:
        // result = 31 * 1 + pattern.hashCode()
        int expectedHash = 31 + (patternStr == null ? 0 : patternStr.hashCode());

        // Act & Assert: hashCode matches the expected calculation
        assertEquals("Hash code should match the calculated value", expectedHash, fnp1.hashCode());

        // Consistency: two objects with the same pattern must have the same hash code
        assertEquals("Objects with identical patterns must have identical hash codes", fnp1.hashCode(), fnp2.hashCode());

        // Different pattern should (almost certainly) produce a different hash code
        FileNamePattern fnpDifferent = new FileNamePattern("different-pattern.log", mockContext);
        assertNotEquals("Different patterns should yield different hash codes", fnp1.hashCode(), fnpDifferent.hashCode());
    }
}
