package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryCoordinator_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // Arrange
        RecoveryCoordinator rc = new RecoveryCoordinator();
        rc.setRetryInterval(1000L); // 1 second retry interval

        long now = System.currentTimeMillis();

        // Act & Assert – case 1: the last failure was only 500 ms ago → too soon
        rc.setLastFailure(now - 500L);
        assertTrue("isTooSoon() should return true when the elapsed time is less than the retry interval",
                rc.isTooSoon());

        // Act & Assert – case 2: the last failure was 1500 ms ago → not too soon
        rc.setLastFailure(now - 1500L);
        assertFalse("isTooSoon() should return false when the elapsed time exceeds the retry interval",
                rc.isTooSoon());
    }
}
