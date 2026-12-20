package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Two instances representing the same size must have identical hash codes
        FileSize sizeA1 = FileSize.valueOf("1KB");
        FileSize sizeA2 = FileSize.valueOf("1KB");
        assertEquals("Equal FileSize objects should have the same hashCode", sizeA1.hashCode(), sizeA2.hashCode());

        // The hash code of a given instance must be stable across multiple invocations
        int firstHash = sizeA1.hashCode();
        assertEquals("hashCode should be stable", firstHash, sizeA1.hashCode());

        // Different sizes should (very likely) produce different hash codes
        FileSize sizeB = FileSize.valueOf("2KB");
        assertNotEquals("Different FileSize objects should have different hashCodes", sizeA1.hashCode(), sizeB.hashCode());
    }
}
