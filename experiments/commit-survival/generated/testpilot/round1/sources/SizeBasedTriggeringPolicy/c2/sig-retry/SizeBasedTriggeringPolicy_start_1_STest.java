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
        // 2) Policy with a null maxFileSize should still start
        //    because the setter ignores null and the default size is used.
        // -------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policyWithoutSize = new SizeBasedTriggeringPolicy<>();
        // deliberately clear the size – the setter accepts null but ignores it,
        // leaving the default (10 MiB) in place.
        policyWithoutSize.setMaxFileSize(null);
        policyWithoutSize.start();

        assertTrue("Policy should be started when maxFileSize is null because a default size is used",
                policyWithoutSize.isStarted());

        // Optional sanity check: the effective maxFileSize must not be null.
        assertNotNull("Effective maxFileSize should not be null after start",
                policyWithoutSize.getMaxFileSize());
    }
}
