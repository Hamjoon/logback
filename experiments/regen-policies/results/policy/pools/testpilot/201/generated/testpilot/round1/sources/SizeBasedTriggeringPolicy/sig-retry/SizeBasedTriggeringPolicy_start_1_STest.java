package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#start()}.
 *
 * The behaviour of {@code SizeBasedTriggeringPolicy} changed in newer
 * Logback versions: if {@code maxFileSize} is {@code null} the policy
 * now falls back to the default size (10 MB) and starts successfully.
 * This test reflects that current contract.
 */
public class SizeBasedTriggeringPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: a proper maxFileSize is set – the policy should start.
        // -----------------------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policyWithSize = new SizeBasedTriggeringPolicy<>();
        // Explicitly set a sensible size (the default is already non‑null,
        // but we set it to make the intent clear).
        policyWithSize.setMaxFileSize(new FileSize(1L));
        policyWithSize.start();
        assertTrue("Policy should be started when maxFileSize is non‑null",
                policyWithSize.isStarted());

        // -----------------------------------------------------------------
        // Scenario 2: maxFileSize is null – the policy now falls back to the
        // default size and should still start.
        // -----------------------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policyWithoutSize = new SizeBasedTriggeringPolicy<>();
        // Use reflection to inject a null value for the private field.
        Field maxFileSizeField = SizeBasedTriggeringPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        maxFileSizeField.set(policyWithoutSize, null);
        policyWithoutSize.start();

        // The policy should be started even though we injected a null value.
        assertTrue("Policy should be started when maxFileSize is null (fallback to default)",
                policyWithoutSize.isStarted());

        // Verify that a non‑null maxFileSize has been restored (default 10 MB).
        FileSize effectiveSize = policyWithoutSize.getMaxFileSize();
        assertNotNull("Effective maxFileSize should not be null after start()", effectiveSize);
        // The default size in Logback is 10 MB.
        FileSize expectedDefault = new FileSize(10L * 1024 * 1024);
        assertEquals("Effective maxFileSize should be the default 10 MB",
                expectedDefault.getSize(), effectiveSize.getSize());
    }
}
