package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_SBTest {

    @Test
    public void testGetSize() {
        // Test constructor with explicit zero – should report size 0
        FileSize defaultSize = new FileSize(0L);
        assertEquals("Default FileSize should have size 0", 0L, defaultSize.getSize());

        // Test parsing a plain number (bytes) via the valueOf factory method
        FileSize bytesSize = FileSize.valueOf("12345");
        assertEquals("FileSize constructed with \"12345\" should report 12345 bytes", 12345L, bytesSize.getSize());

        // Test parsing a value with kilobyte unit
        FileSize kbSize = FileSize.valueOf("10KB");
        assertEquals("FileSize constructed with \"10KB\" should report 10 * 1024 bytes", 10L * 1024L, kbSize.getSize());

        // Test parsing a value with megabyte unit
        FileSize mbSize = FileSize.valueOf("2MB");
        assertEquals("FileSize constructed with \"2MB\" should report 2 * 1024 * 1024 bytes", 2L * 1024L * 1024L, mbSize.getSize());
    }
}
