package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FileSize_toString_3_SBTest {

    @Test
    public void testToString() {
        // Bytes (including zero)
        assertEquals("0 Bytes", new FileSize(0L).toString());
        assertEquals("500 Bytes", new FileSize(500L).toString());

        // Kilobytes
        assertEquals("1 KB", new FileSize(1024L).toString());               // exactly 1 KB
        assertEquals("1 KB", new FileSize(1500L).toString());               // truncates to 1 KB
        assertEquals("2 KB", new FileSize(2 * 1024L).toString());           // exactly 2 KB

        // Megabytes
        assertEquals("1 MB", new FileSize(1024L * 1024L).toString());       // exactly 1 MB
        assertEquals("1 MB", new FileSize(1_500_000L).toString());          // truncates to 1 MB
        assertEquals("3 MB", new FileSize(3 * 1024L * 1024L).toString());   // exactly 3 MB

        // Gigabytes
        assertEquals("1 GB", new FileSize(1024L * 1024L * 1024L).toString()); // exactly 1 GB
        assertEquals("2 GB", new FileSize(2L * 1024L * 1024L * 1024L).toString()); // exactly 2 GB
        // A size that falls into GB after integer division
        assertEquals("1 GB", new FileSize(1_500_000_000L).toString());
    }
}
