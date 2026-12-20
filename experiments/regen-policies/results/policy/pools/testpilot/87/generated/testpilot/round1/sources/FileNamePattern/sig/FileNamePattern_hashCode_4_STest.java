package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_hashCode_4_STest {

    @Test
    public void testHashCode() throws ScanException {
        // Arrange: create a context required by FileNamePattern
        Context context = new ContextBase();

        // Two instances with the same pattern should have identical hash codes
        FileNamePattern patternA1 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        FileNamePattern patternA2 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        assertEquals("Hash codes must be equal for equal patterns", patternA1.hashCode(), patternA2.hashCode());

        // The hash code must be stable across multiple invocations
        int firstHash = patternA1.hashCode();
        assertEquals("Hash code should be stable", firstHash, patternA1.hashCode());

        // Instances with different patterns should (very likely) produce different hash codes
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);
        // Using assertNotEquals from JUnit 4 (available via assertNotEquals in JUnit 4.11+)
        // If not available, fall back to a simple inequality check.
        assertTrue("Different patterns should yield different hash codes",
                patternA1.hashCode() != patternB.hashCode());
    }
}
