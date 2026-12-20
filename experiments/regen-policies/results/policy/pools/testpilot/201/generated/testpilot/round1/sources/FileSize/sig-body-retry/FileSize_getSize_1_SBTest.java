package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_SBTest {

    @Test
    public void testGetSize() {
        // 1. Explicitly construct a FileSize with 0 should represent the default size
        FileSize defaultSize = new FileSize(0L);
        assertEquals("Default size should be 0", 0L, defaultSize.getSize());

        // 2. Construct a FileSize with an explicit value and verify it is returned correctly
        FileSize explicitSize = new FileSize(12345L);
        assertEquals("Explicitly set size should be returned", 12345L, explicitSize.getSize());

        // 3. Use the static parsing helper to convert a size literal (e.g., "10KB") to bytes,
        //    then construct a FileSize from that value and verify the result.
        long parsedBytes = FileSize.toFileSize("10KB");
        FileSize parsedSize = new FileSize(parsedBytes);
        assertEquals("Parsed size for '10KB' should be 10240", 10L * 1024L, parsedSize.getSize());
    }
}
