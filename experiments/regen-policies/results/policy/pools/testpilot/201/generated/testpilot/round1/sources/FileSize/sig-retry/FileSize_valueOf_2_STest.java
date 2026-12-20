package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_valueOf_2_STest {

    @Test
    public void testValueOf() {
        // valid inputs – no suffix (bytes)
        assertEquals(10L, FileSize.valueOf("10").getSize());

        // valid inputs – kilobytes (case‑insensitive, with/without space)
        assertEquals(10L * 1024, FileSize.valueOf("10KB").getSize());
        assertEquals(10L * 1024, FileSize.valueOf("10kb").getSize());
        assertEquals(10L * 1024, FileSize.valueOf("10K").getSize());
        assertEquals(10L * 1024, FileSize.valueOf("10k").getSize());

        // valid inputs – megabytes (case‑insensitive, with space)
        assertEquals(10L * 1024 * 1024, FileSize.valueOf("10 MB").getSize());
        assertEquals(10L * 1024 * 1024, FileSize.valueOf("10mb").getSize());
        assertEquals(10L * 1024 * 1024, FileSize.valueOf("10M").getSize());

        // valid inputs – gigabytes (case‑insensitive)
        assertEquals(10L * 1024 * 1024 * 1024, FileSize.valueOf("10G").getSize());
        assertEquals(10L * 1024 * 1024 * 1024, FileSize.valueOf("10g").getSize());

        // invalid input – should throw IllegalArgumentException
        try {
            FileSize.valueOf("not_a_number");
            fail("Expected IllegalArgumentException for invalid input");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
