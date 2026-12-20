package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_toString_3_SBTest {

    @Test
    public void testToString() {
        // 1. Bytes (size < 1 KB)
        FileSize bytes = new FileSize(500L);
        assertEquals("500 Bytes", bytes.toString());

        // 2. Kilobytes (size >= 1 KB but < 1 MB)
        // 1500 bytes -> 1 KB (integer division)
        FileSize kilobytes = new FileSize(1500L);
        assertEquals("1 KB", kilobytes.toString());

        // 3. Megabytes (size >= 1 MB but < 1 GB)
        // 2 * 1024 * 1024 bytes -> 2 MB
        long twoMB = 2L * 1024 * 1024;
        FileSize megabytes = new FileSize(twoMB);
        assertEquals("2 MB", megabytes.toString());

        // 4. Gigabytes (size >= 1 GB)
        // 3 * 1024 * 1024 * 1024 bytes -> 3 GB
        long threeGB = 3L * 1024 * 1024 * 1024;
        FileSize gigabytes = new FileSize(threeGB);
        assertEquals("3 GB", gigabytes.toString());
    }
}
