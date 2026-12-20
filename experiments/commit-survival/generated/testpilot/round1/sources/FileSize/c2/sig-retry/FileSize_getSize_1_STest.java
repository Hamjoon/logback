package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_STest {

    @Test
    public void testGetSize() {
        // Test parsing of kilobytes
        FileSize sizeKb = new FileSize();
        sizeKb.setSize("10KB");
        assertEquals("10KB should be parsed to 10 * 1024 bytes", 10L * 1024L, sizeKb.getSize());

        // Test parsing of megabytes
        FileSize sizeMb = new FileSize();
        sizeMb.setSize("2MB");
        assertEquals("2MB should be parsed to 2 * 1024 * 1024 bytes", 2L * 1024L * 1024L, sizeMb.getSize());

        // Test parsing of bytes (no suffix)
        FileSize sizeBytes = new FileSize();
        sizeBytes.setSize("123");
        assertEquals("Plain number should be interpreted as bytes", 123L, sizeBytes.getSize());

        // Test that the default constructor yields a size of 0
        FileSize defaultSize = new FileSize();
        assertEquals("Default FileSize should have size 0", 0L, defaultSize.getSize());
    }
}
