package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getMaxFileSize_3_STest {

    @Test
    public void testGetMaxFileSize() {
        // Create a SizeBasedTriggeringPolicy instance for any type (Object is sufficient)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Define a known file size and configure the policy with it
        FileSize expectedSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(expectedSize);

        // Verify that getMaxFileSize returns the exact FileSize instance that was set
        FileSize actualSize = policy.getMaxFileSize();
        assertEquals("The max file size returned by getMaxFileSize() should match the value set via setMaxFileSize()", 
                     expectedSize, actualSize);
    }
}
