package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FileSize_valueOf_2_SBTest {

    @Test
    public void testValueOf() {
        // valid inputs without unit (bytes)
        FileSize sizeBytes = FileSize.valueOf("123");
        assertEquals(123L, sizeBytes.getSize());

        // valid inputs with KB (case‑insensitive)
        FileSize sizeKB = FileSize.valueOf("10KB");
        assertEquals(10L * 1024L, sizeKB.getSize());

        // valid inputs with MB (lower case)
        FileSize sizeMB = FileSize.valueOf("5mb");
        assertEquals(5L * 1024L * 1024L, sizeMB.getSize());

        // valid inputs with GB (mixed case)
        FileSize sizeGB = FileSize.valueOf("2Gb");
        assertEquals(2L * 1024L * 1024L * 1024L, sizeGB.getSize());

        // additional case‑insensitivity check
        FileSize sizeKbMixed = FileSize.valueOf("7Kb");
        assertEquals(7L * 1024L, sizeKbMixed.getSize());

        // invalid format should throw IllegalArgumentException
        try {
            FileSize.valueOf("not_a_number");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // unexpected unit should throw IllegalStateException
        try {
            FileSize.valueOf("10tb");
            fail("Expected IllegalStateException for unsupported unit");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
