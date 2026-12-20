package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class FileNamePattern_hashCode_4_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Prepare a minimal Logback context required by the FileNamePattern constructor
        Context context = new ContextBase();

        // two instances with the same pattern string should have identical hash codes
        String patternStr1 = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fnp1 = new FileNamePattern(patternStr1, context);
        FileNamePattern fnp2 = new FileNamePattern(patternStr1, context);

        int expectedHash = patternStr1.hashCode(); // actual implementation uses only the pattern's hashCode
        assertEquals("Hash code should be pattern.hashCode()", expectedHash, fnp1.hashCode());
        assertEquals("Identical patterns must yield identical hash codes",
                fnp1.hashCode(), fnp2.hashCode());

        // a different pattern string should (almost certainly) produce a different hash code
        String patternStr2 = "log-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp3 = new FileNamePattern(patternStr2, context);
        int expectedHash2 = patternStr2.hashCode();
        assertEquals("Hash code for second pattern should match calculation",
                expectedHash2, fnp3.hashCode());

        // sanity check that the two hash codes differ
        assertNotEquals("Different patterns should yield different hash codes",
                fnp1.hashCode(), fnp3.hashCode());
    }
}
