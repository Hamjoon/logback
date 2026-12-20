package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_start_1_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) Policy with a valid maxFileSize should start
        // -------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policyWithSize = new SizeBasedTriggeringPolicy<>();
        // explicitly set a positive size (the default is already non‑null,
        // but we set it to make the intent crystal clear)
        policyWithSize.setMaxFileSize(new FileSize(5 * 1024 * 1024)); // 5 MiB
        policyWithSize.start();

        assertTrue("Policy should be started when maxFileSize is set",
                policyWithSize.isStarted());

        // -------------------------------------------------
        // 2) Policy with a null maxFileSize should NOT start
        // -------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policyWithoutSize = new SizeBasedTriggeringPolicy<>();
        // deliberately clear the size – the setter accepts null
        policyWithoutSize.setMaxFileSize(null);
        policyWithoutSize.start();

        assertFalse("Policy should NOT be started when maxFileSize is null",
                policyWithoutSize.isStarted());
    }
}
