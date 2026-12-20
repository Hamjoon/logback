package ch.qos.logback.core.util;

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

        // string constructor with different units – use the provided factory method
        FileSize tenKB = FileSize.valueOf("10KB");
        assertEquals(10L * 1024L, tenKB.getSize());

        FileSize oneMB = FileSize.valueOf("1MB");
        assertEquals(1L * 1024L * 1024L, oneMB.getSize());

        FileSize twoGB = FileSize.valueOf("2GB");
        assertEquals(2L * 1024L * 1024L * 1024L, twoGB.getSize());
    }
}
