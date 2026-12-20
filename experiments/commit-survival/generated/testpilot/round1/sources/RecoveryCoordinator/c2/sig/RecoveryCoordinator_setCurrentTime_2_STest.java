package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link RecoveryCoordinator#setCurrentTime(long)}.
 */
public class RecoveryCoordinator_setCurrentTime_2_STest {

    @Test
    public void testSetCurrentTime() {
        // Arrange: create a fresh coordinator
        RecoveryCoordinator coordinator = new RecoveryCoordinator();

        // Act: force a specific time
        long forcedTime = 123_456_789L;
        coordinator.setCurrentTime(forcedTime);

        // Assert: getCurrentTime should now return the forced value
        long reportedTime = coordinator.getCurrentTime();
        assertEquals("The reported time should match the forced time", forcedTime, reportedTime);
        assertThat("Hamcrest matcher should also confirm the forced time", reportedTime,
                Matchers.equalTo(forcedTime));

        // Act again: change the forced time to a different value
        long newForcedTime = 987_654_321L;
        coordinator.setCurrentTime(newForcedTime);

        // Assert: the new forced time is reflected immediately
        long newReportedTime = coordinator.getCurrentTime();
        assertEquals("The reported time should update to the new forced time", newForcedTime, newReportedTime);
        assertThat("Hamcrest matcher confirms the updated forced time", newReportedTime,
                Matchers.equalTo(newForcedTime));
    }
}
