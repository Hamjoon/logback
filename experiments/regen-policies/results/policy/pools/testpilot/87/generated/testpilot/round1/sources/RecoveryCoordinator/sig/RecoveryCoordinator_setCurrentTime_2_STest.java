package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryCoordinator_setCurrentTime_2_STest {

    @Test
    public void testSetCurrentTime() {
        // Create a coordinator and configure a short retry interval for the test
        RecoveryCoordinator rc = new RecoveryCoordinator();
        rc.setRetryInterval(1000L);          // 1 second retry interval

        // Force the current time to a known value and record a failure at that moment
        rc.setCurrentTime(1_000L);           // t = 1000 ms
        rc.recordFailure();                  // lastFailureTime = 1000 ms

        // Move the forced time forward by 500 ms – still within the retry interval
        rc.setCurrentTime(1_500L);           // t = 1500 ms
        assertTrue("Retry should be considered too soon (500 ms elapsed)", rc.isTooSoonToRetry());

        // Move the forced time forward beyond the retry interval
        rc.setCurrentTime(2_500L);           // t = 2500 ms (1500 ms elapsed)
        assertFalse("Retry should no longer be considered too soon (1500 ms elapsed)", rc.isTooSoonToRetry());
    }
}
