package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isWindows_10_STest {

    @Test
    public void testIsWindows() {
        // Determine the expected result based on the current JVM's os.name property.
        String osName = System.getProperty("os.name");
        boolean expected = osName != null && osName.toLowerCase().contains("win");

        // Call the method under test.
        boolean actual = EnvUtil.isWindows();

        // Verify that the method returns the expected value.
        assertEquals("EnvUtil.isWindows() should reflect the underlying OS name", expected, actual);
    }
}
