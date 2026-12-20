package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileSize_valueOf_2_STest {

    @Test
    public void testValueOf() {
        // simple numeric value (bytes)
        FileSize bytes = FileSize.valueOf("123");
        assertEquals(123L, bytes.getSize());

        // upper‑case units
        FileSize kb = FileSize.valueOf("10KB");
        assertEquals(10L * 1024L, kb.getSize());

        FileSize mb = FileSize.valueOf("5MB");
        assertEquals(5L * 1024L * 1024L, mb.getSize());

        FileSize gb = FileSize.valueOf("1GB");
        assertEquals(1L * 1024L * 1024L * 1024L, gb.getSize());

        // lower‑case units (whitespace trimmed before parsing)
        FileSize lowerKb = FileSize.valueOf("2kb");
        assertEquals(2L * 1024L, lowerKb.getSize());

        // mixed case units (whitespace trimmed before parsing)
        FileSize mixed = FileSize.valueOf("7mB");
        assertEquals(7L * 1024L * 1024L, mixed.getSize());

        // single‑letter units
        FileSize singleK = FileSize.valueOf("3K");
        assertEquals(3L * 1024L, singleK.getSize());

        FileSize singleM = FileSize.valueOf("4m");
        assertEquals(4L * 1024L * 1024L, singleM.getSize());

        // invalid format should throw IllegalArgumentException
        try {
            FileSize.valueOf("invalidSize");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            // expected path
            assertThat(e.getMessage(), containsString("Invalid file size"));
        }
    }
}
