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

        // unknown unit – should raise IllegalStateException
        try {
            FileSize.valueOf("10xy");
            fail("Expected IllegalStateException for unknown unit");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
