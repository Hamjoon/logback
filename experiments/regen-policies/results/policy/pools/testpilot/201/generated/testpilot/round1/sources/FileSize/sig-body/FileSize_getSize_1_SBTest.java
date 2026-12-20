package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_getSize_1_SBTest {

    @Test
    public void testGetSize() {
        // 1. Default constructor should initialise size to 0
        FileSize defaultSize = new FileSize();
        assertEquals("Default size should be 0", 0L, defaultSize.getSize());

        // 2. Setting size explicitly via setSize should be reflected by getSize
        FileSize explicitSize = new FileSize();
        explicitSize.setSize(12345L);
        assertEquals("Explicitly set size should be returned", 12345L, explicitSize.getSize());

        // 3. String‑based constructor should correctly parse size literals (e.g., 10KB = 10 * 1024)
        FileSize parsedSize = new FileSize("10KB");
        assertEquals("Parsed size for '10KB' should be 10240", 10L * 1024L, parsedSize.getSize());
    }
}
