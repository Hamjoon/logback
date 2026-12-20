package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_STest {

    @Test
    public void testGetSize() {
        // 1. Direct long constructor
        FileSize fromLong = new FileSize(12345L);
        assertEquals("Size set via long constructor should be returned unchanged", 12345L, fromLong.getSize());

        // 2. Default constructor + setSize(long)
        FileSize fromSetter = new FileSize();
        fromSetter.setSize(0L);
        assertEquals("Size set via setSize(long) should be returned unchanged", 0L, fromSetter.getSize());

        // 3. String constructor with upper‑case unit
        FileSize fromStringKB = new FileSize("1KB");
        assertEquals("1KB should be parsed as 1024 bytes", 1024L, fromStringKB.getSize());

        // 4. String constructor with lower‑case unit
        FileSize fromStringMb = new FileSize("2mb");
        assertEquals("2mb should be parsed as 2 * 1024 * 1024 bytes", 2L * 1024 * 1024, fromStringMb.getSize());

        // 5. String with spaces and mixed case
        FileSize fromStringGb = new FileSize(" 3 Gb ");
        assertEquals("3 Gb (with spaces) should be parsed as 3 * 1024^3 bytes",
                3L * 1024 * 1024 * 1024, fromStringGb.getSize());
    }
}
