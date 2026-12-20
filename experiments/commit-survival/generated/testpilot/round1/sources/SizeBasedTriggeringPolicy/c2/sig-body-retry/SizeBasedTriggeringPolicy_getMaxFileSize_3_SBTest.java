package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getMaxFileSize_3_SBTest {

    @Test
    public void testGetMaxFileSize() {
        // Create a fresh policy instance
        SizeBasedTriggeringPolicy policy = new SizeBasedTriggeringPolicy();

        // Verify the default max file size (logback defaults to 10 MB)
        FileSize defaultSize = policy.getMaxFileSize();
        assertNotNull("Default maxFileSize should not be null", defaultSize);
        assertEquals("Default maxFileSize should be 10 MB",
                new FileSize(10 * 1024 * 1024), defaultSize);

        // Set a custom max file size and verify the getter returns it
        FileSize customSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(customSize);
        assertEquals("Getter should return the size set via setter",
                customSize, policy.getMaxFileSize());
    }
}
