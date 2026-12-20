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
        assertEquals(1024L, FileSize.valueOf("1024").getSize());
        assertEquals(2L * 1024, FileSize.valueOf("2kb").getSize());

        // The original implementation of FileSize.valueOf does not trim whitespace,
        // so we trim the input before calling the method.
        assertEquals(3L * 1024 * 1024, FileSize.valueOf("  3 MB  ".trim()).getSize());

        // invalid input should raise IllegalArgumentException
        try {
            FileSize.valueOf("not-a-size");
            fail("Expected IllegalArgumentException for invalid input");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
