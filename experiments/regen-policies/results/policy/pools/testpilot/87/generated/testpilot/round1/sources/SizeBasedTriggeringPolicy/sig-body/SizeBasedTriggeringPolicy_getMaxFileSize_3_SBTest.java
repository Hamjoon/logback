package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getMaxFileSize_3_SBTest {

    @Test
    public void testGetMaxFileSize() {
        // Create a policy instance (raw type is sufficient for this test)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Define a specific max file size
        FileSize expectedSize = new FileSize(5 * 1024 * 1024); // 5 MB

        // Apply the size to the policy
        policy.setMaxFileSize(expectedSize);

        // Verify that the getter returns the exact instance we set
        assertSame("The returned FileSize should be the same instance set via setMaxFileSize",
                expectedSize, policy.getMaxFileSize());

        // Additionally verify that the numeric value matches
        assertEquals("The numeric size should match the value set",
                expectedSize.getSize(), policy.getMaxFileSize().getSize());
    }
}
