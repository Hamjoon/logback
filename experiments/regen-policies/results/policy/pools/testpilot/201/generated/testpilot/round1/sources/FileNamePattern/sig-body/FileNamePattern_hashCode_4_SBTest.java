package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Arrange: create a context and three FileNamePattern instances
        Context context = new ContextBase();

        FileNamePattern patternA = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        FileNamePattern patternC = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);

        // Act & Assert:

        // 1. hashCode is consistent for the same instance
        int hashAFirst = patternA.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations",
                hashAFirst, patternA.hashCode());

        // 2. Two instances with identical pattern strings produce the same hashCode
        assertEquals("Instances with the same pattern must have identical hashCodes",
                patternA.hashCode(), patternB.hashCode());

        // 3. Instances with different pattern strings should (very likely) have different hashCodes
        //    (collision is theoretically possible but extremely unlikely for these strings)
        assertNotEquals("Different patterns should yield different hashCodes",
                patternA.hashCode(), patternC.hashCode());
    }
}
