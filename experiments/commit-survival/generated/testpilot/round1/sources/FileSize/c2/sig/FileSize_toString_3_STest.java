package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_toString_3_STest {

    @Test
    public void testToString() {
        // simple byte value
        FileSize bytes = FileSize.valueOf("123B");
        assertEquals("123B", bytes.toString());

        // exact kilobyte
        FileSize kilobytes = FileSize.valueOf("1KB");
        assertEquals("1KB", kilobytes.toString());

        // exact megabyte
        FileSize megabytes = FileSize.valueOf("10MB");
        assertEquals("10MB", megabytes.toString());

        // exact gigabyte
        FileSize gigabytes = FileSize.valueOf("2GB");
        assertEquals("2GB", gigabytes.toString());
    }
}
