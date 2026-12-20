package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Arrange: create a context required by FileNamePattern
        Context context = new ContextBase();

        // Two instances with the same pattern should have identical hash codes
        FileNamePattern patternA1 = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", context);
        FileNamePattern patternA2 = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", context);
        assertEquals("Hash codes must be equal for equal patterns", patternA1.hashCode(), patternA2.hashCode());

        // Consistency: repeated calls must return the same value
        int firstHash = patternA1.hashCode();
        assertEquals("Hash code must be consistent across invocations", firstHash, patternA1.hashCode());

        // Different patterns should (very likely) produce different hash codes
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);
        // Not a strict requirement of hashCode contract, but useful as a sanity check
        assertNotEquals("Different patterns should yield different hash codes", patternA1.hashCode(), patternB.hashCode());
    }
}
