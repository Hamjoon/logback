// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

// ch.qos.logback.core.util.FileSize
// public String toString()
public class FileSize_toString_3_STest {

    @Test
    public void testToString() {
        // zero bytes
        FileSize zero = new FileSize(0L);
        assertEquals("0", zero.toString());

        // single byte
        FileSize one = new FileSize(1L);
        assertEquals("1", one.toString());

        // exactly one kilobyte
        FileSize kb = new FileSize(1024L);
        assertEquals("1024", kb.toString());

        // ten megabytes
        long tenMb = 10L * 1024L * 1024L;
        FileSize mb = new FileSize(tenMb);
        assertEquals(Long.toString(tenMb), mb.toString());

        // two gigabytes
        long twoGb = 2L * 1024L * 1024L * 1024L;
        FileSize gb = new FileSize(twoGb);
        assertEquals(Long.toString(twoGb), gb.toString());
    }
}
