package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_toString_3_STest {

    @Test
    public void testToString() {
        // size less than 1KB should be expressed in bytes
        assertEquals("500B", new FileSize(500L).toString());

        // size exactly 1KB should be expressed in KB
        assertEquals("1KB", new FileSize(1024L).toString());

        // size not divisible by 1024 should stay in bytes even if > 1KB
        assertEquals("1500B", new FileSize(1500L).toString());

        // size exactly 1MB should be expressed in MB
        assertEquals("1MB", new FileSize(1024L * 1024L).toString());

        // size exactly 1GB should be expressed in GB
        assertEquals("1GB", new FileSize(1024L * 1024L * 1024L).toString());

        // size larger than 1MB but not divisible by 1024 should stay in bytes
        long notDivisible = (1024L * 1024L) + 500L; // 1MB + 500B
        assertEquals(notDivisible + "B", new FileSize(notDivisible).toString());
    }
}
