package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileFilterUtil_slashify_8_STest {

    @Test(expected = NullPointerException.class)
    public void testSlashifyNull() {
        // The current implementation does not accept null and throws NPE.
        FileFilterUtil.slashify(null);
    }

    @Test
    public void testSlashifyValidPaths() {
        // empty string should become "/"
        assertEquals("/", FileFilterUtil.slashify(""));

        // already slash‑terminated path stays unchanged
        assertEquals("/var/log/", FileFilterUtil.slashify("/var/log/"));
        assertEquals("C:/temp/dir/", FileFilterUtil.slashify("C:/temp/dir/"));

        // path without trailing slash gets one added
        assertEquals("/var/log/", FileFilterUtil.slashify("/var/log"));
        assertEquals("C:/temp/dir/", FileFilterUtil.slashify("C:/temp/dir"));

        // Windows back‑slashes are converted to forward slashes and a trailing slash is added
        assertEquals("C:/temp/dir/", FileFilterUtil.slashify("C:\\temp\\dir"));
        assertEquals("C:/temp/dir/", FileFilterUtil.slashify("C:\\temp\\dir\\"));
    }
}
