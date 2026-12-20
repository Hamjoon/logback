package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FileSize_valueOf_2_SBTest {

    @Test
    public void testValueOf() {
        // valid inputs without unit
        FileSize noUnit = FileSize.valueOf("123");
        assertEquals(123L, noUnit.getSize());

        // valid inputs with KB (case‑insensitive)
        FileSize kb = FileSize.valueOf("10kb");
        assertEquals(10L * 1024L, kb.getSize());

        // valid inputs with MB (case‑insensitive)
        FileSize mb = FileSize.valueOf("5MB");
        assertEquals(5L * 1024L * 1024L, mb.getSize());

        // valid inputs with GB (case‑insensitive)
        FileSize gb = FileSize.valueOf("2Gb");
        assertEquals(2L * 1024L * 1024L * 1024L, gb.getSize());

        // invalid unit – should throw IllegalArgumentException (implementation treats it as malformed)
        try {
            FileSize.valueOf("10tb");
            fail("Expected IllegalArgumentException for unexpected unit");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not in the expected format"));
        }

        // malformed string – should throw IllegalArgumentException
        try {
            FileSize.valueOf("abc");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not in the expected format"));
        }
    }
}
