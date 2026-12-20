package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_start_1_STest {

    @Test
    public void testStart() {
        // Create a policy instance and configure a valid max file size
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(new FileSize(1024L)); // 1 KB

        // Invoke the method under test
        policy.start();

        // Verify that the policy reports itself as started
        assertTrue("Policy should be started after a valid maxFileSize is set", policy.isStarted());
    }
}
