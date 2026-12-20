package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#getMaxFileSize()}.
 */
public class SizeBasedTriggeringPolicy_getMaxFileSize_3_STest {

    @Test
    public void testGetMaxFileSize() {
        // Create a policy instance (raw type is sufficient for this test)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify that the default max file size is non‑null (Logback defines a default)
        FileSize defaultSize = policy.getMaxFileSize();
        assertNotNull("Default maxFileSize should not be null", defaultSize);

        // Set a custom max file size and verify the getter returns the same instance
        FileSize customSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(customSize);

        // The getter should return exactly the instance we set
        assertThat("Getter should return the custom FileSize instance",
                policy.getMaxFileSize(), Matchers.sameInstance(customSize));
    }
}
