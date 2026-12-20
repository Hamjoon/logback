package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_toString_3_SBTest {

    @Test
    public void testToString() {
        // 0 bytes
        FileSize zero = new FileSize(0L);
        assertEquals("0 Bytes", zero.toString());

        // less than 1 KB
        FileSize fiveHundred = new FileSize(500L);
        assertEquals("500 Bytes", fiveHundred.toString());

        // exactly 1 KB
        FileSize oneKB = new FileSize(1024L);
        assertEquals("1 KB", oneKB.toString());

        // non‑exact KB (should truncate to whole KB)
        FileSize oneAndHalfKB = new FileSize(1500L);
        assertEquals("1 KB", oneAndHalfKB.toString());

        // exactly 1 MB
        FileSize oneMB = new FileSize(1024L * 1024L);
        assertEquals("1 MB", oneMB.toString());

        // non‑exact MB (should truncate to whole MB)
        FileSize oneAndHalfMB = new FileSize(1024L * 1024L + 500L);
        assertEquals("1 MB", oneAndHalfMB.toString());

        // exactly 1 GB
        FileSize oneGB = new FileSize(1024L * 1024L * 1024L);
        assertEquals("1 GB", oneGB.toString());

        // non‑exact GB (should truncate to whole GB)
        FileSize oneAndHalfGB = new FileSize(1024L * 1024L * 1024L + 123456L);
        assertEquals("1 GB", oneAndHalfGB.toString());
    }
}
