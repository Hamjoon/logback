package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_valueOf_2_SBTest {

    @Test
    public void testValueOf() {
        // valid inputs – no unit (bytes)
        assertEquals(10L, FileSize.valueOf("10").getSize());

        // valid inputs – kilobytes (case‑insensitive)
        assertEquals(10L * 1024, FileSize.valueOf("10kb").getSize());
        assertEquals(10L * 1024, FileSize.valueOf("10KB").getSize());

        // valid inputs – megabytes
        assertEquals(10L * 1024 * 1024, FileSize.valueOf("10mb").getSize());

        // valid inputs – gigabytes (case‑insensitive)
        assertEquals(10L * 1024 * 1024 * 1024, FileSize.valueOf("10GB").getSize());

        // invalid format – should raise IllegalArgumentException
        try {
            FileSize.valueOf("not_a_number");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // unknown unit – should raise IllegalArgumentException (the actual behavior)
        try {
            FileSize.valueOf("10xy");
            fail("Expected IllegalArgumentException for unknown unit");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
