package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setMaxFileSize_4_STest {

    @Test
    public void testSetMaxFileSize() {
        // create a policy instance (raw type to avoid generic boilerplate)
        SizeBasedTriggeringPolicy<?> policy = new SizeBasedTriggeringPolicy<>();

        // verify the default maxFileSize is non‑null
        FileSize defaultSize = policy.getMaxFileSize();
        assertNotNull("Default maxFileSize should not be null", defaultSize);

        // define a new size (5 MB) and set it
        FileSize newSize = new FileSize(5L * 1024 * 1024);
        policy.setMaxFileSize(newSize);

        // the getter must return the exact instance we set
        assertSame("setMaxFileSize should store the provided FileSize instance",
                newSize, policy.getMaxFileSize());

        // start the policy to ensure the value survives lifecycle changes
        policy.start();
        assertTrue("Policy should be started", policy.isStarted());
        assertSame("maxFileSize after start must be the same instance set earlier",
                newSize, policy.getMaxFileSize());

        // clean up
        policy.stop();
        assertFalse("Policy should be stopped", policy.isStarted());
    }
}
