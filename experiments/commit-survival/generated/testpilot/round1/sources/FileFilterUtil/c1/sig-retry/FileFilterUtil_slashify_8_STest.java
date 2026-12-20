package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_slashify_8_STest {

    @Test
    public void testSlashify() {
        // Normal path without trailing slash – only separators are normalised
        assertEquals("foo/bar", FileFilterUtil.slashify("foo/bar"));
        // Path already ending with a slash should stay unchanged
        assertEquals("foo/bar/", FileFilterUtil.slashify("foo/bar/"));
        // Windows style back‑slashes should be converted to forward slashes
        assertEquals("foo/bar", FileFilterUtil.slashify("foo\\bar"));
        // Mixed separators
        assertEquals("foo/bar/baz", FileFilterUtil.slashify("foo\\bar/baz"));
        // Empty string should become just a slash (as per Logback's implementation)
        assertEquals("/", FileFilterUtil.slashify(""));
        // Null input should return null (as per Logback's implementation)
        assertNull(FileFilterUtil.slashify(null));
    }
}
