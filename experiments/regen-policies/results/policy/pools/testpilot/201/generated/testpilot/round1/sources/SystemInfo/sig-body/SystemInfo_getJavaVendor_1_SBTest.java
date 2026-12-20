package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SystemInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemInfo_getJavaVendor_1_SBTest {

    @Test
    public void testGetJavaVendor() {
        // Preserve the original property value to avoid side‑effects.
        String original = System.getProperty("java.vendor");
        try {
            // 1. Verify the method returns the value we set.
            System.setProperty("java.vendor", "TestVendor");
            assertEquals("TestVendor", SystemInfo.getJavaVendor());

            // 2. Verify the method returns null when the property is absent.
            System.clearProperty("java.vendor");
            assertNull(SystemInfo.getJavaVendor());
        } finally {
            // Restore the original property (or clear it if it was not set).
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }
}
