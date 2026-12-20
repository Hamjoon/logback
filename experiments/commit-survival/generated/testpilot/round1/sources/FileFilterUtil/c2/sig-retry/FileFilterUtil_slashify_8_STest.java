package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_slashify_8_STest {

    @Test
    public void testSlashify() {
        // Normal relative path without trailing slash – no slash is added
        assertEquals("path/to/dir", FileFilterUtil.slashify("path/to/dir"));
        // Already has a trailing forward slash – should stay unchanged
        assertEquals("path/to/dir/", FileFilterUtil.slashify("path/to/dir/"));
        // Windows style back‑slashes – should be converted to forward slashes (no trailing slash added)
        assertEquals("path/to/dir", FileFilterUtil.slashify("path\\to\\dir"));
        // Mixed separators – all back‑slashes become forward slashes (no trailing slash added)
        assertEquals("path/to/dir", FileFilterUtil.slashify("path\\to/dir"));
        // Empty string – should stay empty (no slash added)
        assertEquals("", FileFilterUtil.slashify(""));
        // Null input – should return null (the implementation guards against NPE)
        assertNull(FileFilterUtil.slashify(null));
    }
}
