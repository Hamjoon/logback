package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_toString_3_STest {

    @Test
    public void testToString() {
        // exact byte values
        assertEquals("0 Bytes", new FileSize(0L).toString());
        assertEquals("123 Bytes", new FileSize(123L).toString());

        // exact kilobyte values (multiples of 1024)
        assertEquals("1KB", new FileSize(1024L).toString());
        assertEquals("2KB", new FileSize(2 * 1024L).toString());

        // exact megabyte values (multiples of 1024*1024)
        assertEquals("1MB", new FileSize(1024L * 1024L).toString());
        assertEquals("5MB", new FileSize(5 * 1024L * 1024L).toString());

        // exact gigabyte values (multiples of 1024*1024*1024)
        assertEquals("1GB", new FileSize(1024L * 1024L * 1024L).toString());

        // non‑exact values should be expressed in bytes
        assertEquals("1500 Bytes", new FileSize(1500L).toString());
        assertEquals("1536 Bytes", new FileSize(1536L).toString()); // 1.5 KB but not an exact multiple
    }
}
