package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_valueOf_2_SBTest {

    @Test
    public void testValueOf() {
        // valid inputs without unit
        FileSize sizePlain = FileSize.valueOf("123");
        assertEquals(123L, sizePlain.getSize());

        // valid inputs with different units (case‑insensitive)
        FileSize sizeKb = FileSize.valueOf("10kb");
        assertEquals(10L * 1024L, sizeKb.getSize());

        FileSize sizeMb = FileSize.valueOf("5MB");
        assertEquals(5L * 1024L * 1024L, sizeMb.getSize());

        FileSize sizeGb = FileSize.valueOf("2Gb");
        assertEquals(2L * 1024L * 1024L * 1024L, sizeGb.getSize());

        // unknown but syntactically correct unit should raise IllegalArgumentException
        try {
            FileSize.valueOf("1tb");
            fail("Expected IllegalArgumentException for unknown unit \"tb\"");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // malformed string should raise IllegalArgumentException
        try {
            FileSize.valueOf("not-a-number");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
