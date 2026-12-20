package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_SBTest {

    @Test
    public void testGetSize() {
        // Test default constructor – should report size 0
        FileSize defaultSize = new FileSize();
        assertEquals("Default FileSize should have size 0", 0L, defaultSize.getSize());

        // Test string‑based constructor with a plain number (bytes)
        FileSize bytesSize = new FileSize("12345");
        assertEquals("FileSize constructed with \"12345\" should report 12345 bytes", 12345L, bytesSize.getSize());

        // Test string‑based constructor with a unit (kilobytes)
        FileSize kbSize = new FileSize("10KB");
        assertEquals("FileSize constructed with \"10KB\" should report 10 * 1024 bytes", 10L * 1024L, kbSize.getSize());

        // Test string‑based constructor with a unit (megabytes)
        FileSize mbSize = new FileSize("2MB");
        assertEquals("FileSize constructed with \"2MB\" should report 2 * 1024 * 1024 bytes", 2L * 1024L * 1024L, mbSize.getSize());
    }
}
