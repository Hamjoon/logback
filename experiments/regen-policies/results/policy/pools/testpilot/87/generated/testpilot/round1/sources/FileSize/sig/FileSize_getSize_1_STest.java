package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_STest {

    @Test
    public void testGetSize() {
        // Direct construction with a known size
        long expectedSize = 12345L;
        FileSize direct = new FileSize(expectedSize);
        assertEquals("Directly constructed FileSize should return the same size",
                     expectedSize, direct.getSize());

        // Construction via the valueOf parser with a unit suffix
        FileSize parsed = FileSize.valueOf("1KB");
        assertEquals("Parsed FileSize of '1KB' should equal 1024 bytes",
                     1024L, parsed.getSize());

        // Another parser test with megabytes
        FileSize parsedMb = FileSize.valueOf("2MB");
        assertEquals("Parsed FileSize of '2MB' should equal 2 * 1024 * 1024 bytes",
                     2L * 1024L * 1024L, parsedMb.getSize());
    }
}
