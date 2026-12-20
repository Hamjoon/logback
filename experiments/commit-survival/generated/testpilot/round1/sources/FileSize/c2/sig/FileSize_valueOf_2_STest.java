package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_valueOf_2_STest {

    @Test
    public void testValueOf() {
        // valid inputs
        assertEquals(10L * 1024, FileSize.valueOf("10KB").getSize());
        assertEquals(5L * 1024 * 1024, FileSize.valueOf("5MB").getSize());
        assertEquals(1L * 1024 * 1024 * 1024, FileSize.valueOf("1GB").getSize());
        assertEquals(123L, FileSize.valueOf("123").getSize());
        assertEquals(2L * 1024, FileSize.valueOf("2kb").getSize()); // case‑insensitive
        assertEquals(4L * 1024 * 1024, FileSize.valueOf(" 4 MB ").getSize()); // trimmed whitespace

        // invalid input should raise IllegalArgumentException
        try {
            FileSize.valueOf("invalid");
            fail("Expected IllegalArgumentException for invalid input");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
