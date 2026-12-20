package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_SBTest {

    @Test
    public void testGetSize() {
        // Test a non‑zero size
        long expectedSize = 123456789L;
        FileSize fileSize = new FileSize(expectedSize);
        assertEquals("FileSize#getSize() should return the size passed to the constructor",
                     expectedSize, fileSize.getSize());

        // Test the default constructor (size should be zero)
        FileSize defaultFileSize = new FileSize();
        assertEquals("FileSize#getSize() should return 0 for the default constructor",
                     0L, defaultFileSize.getSize());
    }
}
