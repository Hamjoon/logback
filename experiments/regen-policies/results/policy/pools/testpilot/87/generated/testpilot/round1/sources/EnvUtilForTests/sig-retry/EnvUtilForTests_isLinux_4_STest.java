package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link EnvUtilForTests#isLinux()}.
 */
public class EnvUtilForTests_isLinux_4_STest {

    @Test
    public void testIsLinux() {
        // Preserve the original property to avoid side‑effects on other tests.
        String originalOsName = System.getProperty("os.name");

        try {
            // 1. Typical Linux name – should return true.
            System.setProperty("os.name", "Linux");
            assertTrue("Expected isLinux() to be true for \"Linux\"", EnvUtilForTests.isLinux());

            // 2. Mixed‑case Linux name – the current implementation is case‑sensitive,
            //    so it should return false.
            System.setProperty("os.name", "LiNuX");
            assertFalse("Expected isLinux() to be false for \"LiNuX\" (case‑sensitive check)", EnvUtilForTests.isLinux());

            // 3. Non‑Linux OS – should return false.
            System.setProperty("os.name", "Mac OS X");
            assertFalse("Expected isLinux() to be false for \"Mac OS X\"", EnvUtilForTests.isLinux());

            // 4. Null OS name – should safely return false.
            System.clearProperty("os.name");
            assertFalse("Expected isLinux() to be false when os.name is not set", EnvUtilForTests.isLinux());

        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
