package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getMaxFileSize_3_SBTest {

    @Test
    public void testGetMaxFileSize() {
        // Create a SizeBasedTriggeringPolicy instance (generic type can be Object)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Define an expected FileSize (e.g., 5 MB)
        FileSize expected = new FileSize(5 * 1024 * 1024L); // 5 MB in bytes

        // Set the maxFileSize on the policy
        policy.setMaxFileSize(expected);

        // Retrieve the maxFileSize via the getter
        FileSize actual = policy.getMaxFileSize();

        // Verify that the getter returns the same FileSize instance that was set
        assertSame("The returned FileSize should be the same instance that was set", expected, actual);
        // Additionally, verify logical equality
        assertEquals("The returned FileSize should be equal to the expected value", expected, actual);
    }
}
