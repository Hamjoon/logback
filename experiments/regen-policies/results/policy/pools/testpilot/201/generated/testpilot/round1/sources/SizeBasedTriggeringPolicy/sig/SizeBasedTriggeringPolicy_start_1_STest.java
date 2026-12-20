package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#start()}.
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
        assertTrue("Policy should be started when maxFileSize is non‑null", policyWithSize.isStarted());

        // -----------------------------------------------------------------
        // Scenario 2: maxFileSize is null – the policy must not start.
        // -----------------------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policyWithoutSize = new SizeBasedTriggeringPolicy<>();
        // Use reflection to inject a null value for the private field.
        Field maxFileSizeField = SizeBasedTriggeringPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        maxFileSizeField.set(policyWithoutSize, null);
        policyWithoutSize.start();
        assertFalse("Policy should NOT be started when maxFileSize is null", policyWithoutSize.isStarted());
    }
}
