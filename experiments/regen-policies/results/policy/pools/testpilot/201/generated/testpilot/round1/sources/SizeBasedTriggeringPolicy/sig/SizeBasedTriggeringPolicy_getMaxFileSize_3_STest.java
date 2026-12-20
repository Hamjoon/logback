package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getMaxFileSize_3_STest {

    @Test
    public void testGetMaxFileSize() {
        // Create a policy instance (raw type is acceptable for the test)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify the default is non‑null (Logback defines a default of 10 MB)
        FileSize defaultSize = policy.getMaxFileSize();
        assertNotNull("Default max file size should not be null", defaultSize);

        // Set a custom max file size
        long customBytes = 12_345L; // 12 KB + 345 B
        FileSize customSize = new FileSize(customBytes);
        policy.setMaxFileSize(customSize);

        // Retrieve the size via the getter and verify it matches the value we set
        FileSize retrievedSize = policy.getMaxFileSize();
        assertEquals("Retrieved size should match the one set via setMaxFileSize",
                     customSize, retrievedSize);
        assertEquals("Retrieved size in bytes should be equal to the custom value",
                     customBytes, retrievedSize.getSize());
    }
}
