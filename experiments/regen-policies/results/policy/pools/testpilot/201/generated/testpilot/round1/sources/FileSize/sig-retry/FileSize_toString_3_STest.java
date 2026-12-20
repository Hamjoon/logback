package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

// ch.qos.logback.core.util.FileSize
// public String toString()
public class FileSize_toString_3_STest {

    @Test
    public void testToString() {
        // zero bytes
        FileSize zero = new FileSize(0L);
        assertEquals("0 Bytes", zero.toString());

        // single byte
        FileSize one = new FileSize(1L);
        assertEquals("1 Bytes", one.toString());

        // exactly one kilobyte
        FileSize kb = new FileSize(1024L);
        assertEquals("1 KB", kb.toString());

        // ten megabytes
        long tenMb = 10L * 1024L * 1024L;
        FileSize mb = new FileSize(tenMb);
        assertEquals("10 MB", mb.toString());

        // two gigabytes
        long twoGb = 2L * 1024L * 1024L * 1024L;
        FileSize gb = new FileSize(twoGb);
        assertEquals("2 GB", gb.toString());
    }
}
