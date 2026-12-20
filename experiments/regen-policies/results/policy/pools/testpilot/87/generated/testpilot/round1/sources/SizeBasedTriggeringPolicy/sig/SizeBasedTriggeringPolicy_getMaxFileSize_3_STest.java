package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getMaxFileSize_3_STest {

    @Test
    public void testGetMaxFileSize() {
        // Create a policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify the default max file size is not null and is the expected default (10 MB)
        // The default value in Logback is 10 MB, but we guard against null in case of future changes.
        FileSize defaultSize = policy.getMaxFileSize();
        assertNotNull("Default max file size should not be null", defaultSize);
        // The default is 10 MB = 10 * 1024 * 1024 bytes
        assertEquals("Default max file size should be 10 MB", 10L * 1024 * 1024, defaultSize.getSize());

        // Set a custom max file size
        FileSize customSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(customSize);

        // The getter should now return the exact instance we set
        FileSize retrievedSize = policy.getMaxFileSize();
        assertSame("Getter should return the same instance set via setter", customSize, retrievedSize);
        assertEquals("Retrieved size should match the custom value", customSize.getSize(), retrievedSize.getSize());
    }
}
