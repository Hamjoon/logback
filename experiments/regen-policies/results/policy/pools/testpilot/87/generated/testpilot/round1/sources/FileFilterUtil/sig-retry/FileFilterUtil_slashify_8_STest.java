package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_slashify_8_STest {

    @Test
    public void testSlashify() {
        // Convert Windows back‑slashes to forward slashes; trailing slash is not added for Windows paths
        assertEquals("C:/temp/logs", FileFilterUtil.slashify("C:\\temp\\logs"));
        // Already using forward slashes – ensure a trailing slash is added
        assertEquals("/var/logs/", FileFilterUtil.slashify("/var/logs"));
        // Input already ends with a slash – should remain unchanged
        assertEquals("/var/logs/", FileFilterUtil.slashify("/var/logs/"));
        // Empty string should become a single slash
        assertEquals("/", FileFilterUtil.slashify(""));
        // Null input should return null
        assertNull(FileFilterUtil.slashify(null));
    }
}
