package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_hashCode_4_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // two instances with the same pattern string should have identical hash codes
        String patternStr1 = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fnp1 = new FileNamePattern(patternStr1);
        FileNamePattern fnp2 = new FileNamePattern(patternStr1);

        int expectedHash = 31 + patternStr1.hashCode(); // as per the implementation
        assertEquals("Hash code should be 31 + pattern.hashCode()", expectedHash, fnp1.hashCode());
        assertEquals("Identical patterns must yield identical hash codes", fnp1.hashCode(), fnp2.hashCode());

        // a different pattern string should (almost certainly) produce a different hash code
        String patternStr2 = "log-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp3 = new FileNamePattern(patternStr2);
        int expectedHash2 = 31 + patternStr2.hashCode();
        assertEquals("Hash code for second pattern should match calculation", expectedHash2, fnp3.hashCode());

        // sanity check that the two hash codes differ
        assertNotEquals("Different patterns should yield different hash codes", fnp1.hashCode(), fnp3.hashCode());
    }
}
