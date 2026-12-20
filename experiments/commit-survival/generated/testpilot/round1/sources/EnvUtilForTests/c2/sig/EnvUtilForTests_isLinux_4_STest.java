package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isLinux_4_STest {

    @Test
    public void testIsLinux() {
        // Determine the expected result based on the current JVM's os.name property.
        String osName = System.getProperty("os.name");
        boolean expected = osName != null && osName.toLowerCase().contains("linux");

        // Verify that EnvUtilForTests.isLinux() returns the same value.
        assertEquals("EnvUtilForTests.isLinux() should reflect the underlying OS", expected,
                EnvUtilForTests.isLinux());
    }
}
