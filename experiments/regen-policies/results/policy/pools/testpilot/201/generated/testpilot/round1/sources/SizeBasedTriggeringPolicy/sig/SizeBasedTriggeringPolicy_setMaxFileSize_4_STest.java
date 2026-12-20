package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setMaxFileSize_4_STest {

    @Test
    public void testSetMaxFileSize() {
        // Create a policy instance (raw type is sufficient for this test)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify the default maxFileSize is non‑null (logback defines a default)
        assertNotNull("Default maxFileSize should not be null", policy.getMaxFileSize());

        // Define a new size (e.g., 5 MB)
        FileSize newSize = new FileSize(5 * 1024 * 1024L); // 5 MB

        // Apply the new size via the setter under test
        policy.setMaxFileSize(newSize);

        // The getter should now return the exact instance we set
        assertSame("setMaxFileSize should store the exact FileSize instance", newSize, policy.getMaxFileSize());

        // Additionally, the numeric value should match
        assertEquals("Stored size should equal the value we set", newSize.getSize(), policy.getMaxFileSize().getSize());
    }
}
