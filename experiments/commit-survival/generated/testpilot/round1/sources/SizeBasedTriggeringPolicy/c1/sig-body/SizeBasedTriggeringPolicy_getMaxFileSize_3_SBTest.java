package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getMaxFileSize_3_SBTest {

    @Test
    public void testGetMaxFileSize() {
        // Create a SizeBasedTriggeringPolicy instance (raw type to avoid generic boilerplate)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Define a specific max file size and configure the policy
        FileSize expectedSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(expectedSize);

        // Retrieve the max file size via the getter and verify it matches the configured value
        FileSize actualSize = policy.getMaxFileSize();
        assertNotNull("The returned FileSize should not be null", actualSize);
        assertEquals("The max file size returned by getMaxFileSize() should match the value set via setMaxFileSize()", 
                     expectedSize, actualSize);
    }
}
