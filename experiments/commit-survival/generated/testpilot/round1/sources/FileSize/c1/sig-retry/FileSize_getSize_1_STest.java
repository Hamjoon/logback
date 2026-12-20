package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_STest {

    @Test
    public void testGetSize() {
        // 1. Direct long constructor
        FileSize fromLong = new FileSize(12345L);
        assertEquals("Size set via long constructor should be returned unchanged",
                12345L, fromLong.getSize());

        // 2. Direct long constructor with zero
        FileSize fromZero = new FileSize(0L);
        assertEquals("Zero size should be returned unchanged",
                0L, fromZero.getSize());

        // 3. String parsing with upper‑case unit
        FileSize fromStringKB = FileSize.valueOf("1KB");
        assertEquals("1KB should be parsed as 1024 bytes",
                1024L, fromStringKB.getSize());

        // 4. String parsing with lower‑case unit
        FileSize fromStringMb = FileSize.valueOf("2mb");
        assertEquals("2mb should be parsed as 2 * 1024 * 1024 bytes",
                2L * 1024 * 1024, fromStringMb.getSize());

        // 5. String with spaces and mixed case
        FileSize fromStringGb = FileSize.valueOf(" 3 Gb ");
        assertEquals("3 Gb (with spaces) should be parsed as 3 * 1024^3 bytes",
                3L * 1024 * 1024 * 1024, fromStringGb.getSize());
    }
}
