package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_STest {

    @Test
    public void testGetSize() {
        // direct long constructor
        FileSize zero = new FileSize(0L);
        assertEquals(0L, zero.getSize());

        FileSize arbitrary = new FileSize(12345L);
        assertEquals(12345L, arbitrary.getSize());

        // string constructor with different units
        FileSize tenKB = new FileSize("10KB");
        assertEquals(10L * 1024L, tenKB.getSize());

        FileSize oneMB = new FileSize("1MB");
        assertEquals(1L * 1024L * 1024L, oneMB.getSize());

        FileSize twoGB = new FileSize("2GB");
        assertEquals(2L * 1024L * 1024L * 1024L, twoGB.getSize());
    }
}
