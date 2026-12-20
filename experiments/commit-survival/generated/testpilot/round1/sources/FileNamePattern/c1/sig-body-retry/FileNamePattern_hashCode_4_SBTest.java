package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class FileNamePattern_hashCode_4_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a simple Context required by the FileNamePattern constructor
        Context context = new ContextBase();

        // pattern with date and index placeholders
        String pattern1 = "log-%d{yyyy-MM-dd}.%i.txt";
        FileNamePattern fnp1 = new FileNamePattern(pattern1, context);
        int expectedHash1 = 31 + pattern1.hashCode();
        assertEquals("Hash code should be 31 + pattern.hashCode()", expectedHash1, fnp1.hashCode());

        // same pattern should produce the same hash code (consistency)
        FileNamePattern fnp1Copy = new FileNamePattern(pattern1, context);
        assertEquals("Hash code must be consistent for equal patterns", fnp1.hashCode(), fnp1Copy.hashCode());

        // a different pattern should (almost certainly) produce a different hash code
        String pattern2 = "different-pattern-%i.log";
        FileNamePattern fnp2 = new FileNamePattern(pattern2, context);
        int expectedHash2 = 31 + pattern2.hashCode();
        assertEquals("Hash code for second pattern", expectedHash2, fnp2.hashCode());

        assertNotEquals("Different patterns should yield different hash codes", fnp1.hashCode(), fnp2.hashCode());

        // Re‑invoke hashCode to ensure it remains stable
        int firstCall = fnp1.hashCode();
        int secondCall = fnp1.hashCode();
        assertEquals("hashCode must be stable across multiple invocations", firstCall, secondCall);
    }
}
