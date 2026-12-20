package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

/**
 * Tests for {@link RecoveryCoordinator#setCurrentTime(long)}.
 *
 * The original test tried to call {@code getCurrentTime()}, which is a private
 * method in {@link RecoveryCoordinator}.  To keep the test black‑box while still
 * being able to verify the effect of {@code setCurrentTime}, we use reflection
 * to make the private method accessible.
 */
public class RecoveryCoordinator_setCurrentTime_2_STest {

    @Test
    public void testSetCurrentTime() throws Exception {
        // Arrange: create a fresh coordinator
        RecoveryCoordinator coordinator = new RecoveryCoordinator();

        // Obtain a reference to the private getCurrentTime() method
        Method getCurrentTime = RecoveryCoordinator.class
                .getDeclaredMethod("getCurrentTime");
        getCurrentTime.setAccessible(true);

        // Act: force a specific time
        long forcedTime = 123_456_789L;
        coordinator.setCurrentTime(forcedTime);

        // Assert: getCurrentTime should now return the forced value
        long reportedTime = (Long) getCurrentTime.invoke(coordinator);
        assertEquals("The reported time should match the forced time",
                forcedTime, reportedTime);
        assertThat("Hamcrest matcher should also confirm the forced time",
                reportedTime, Matchers.equalTo(forcedTime));

        // Act again: change the forced time to a different value
        long newForcedTime = 987_654_321L;
        coordinator.setCurrentTime(newForcedTime);

        // Assert: the new forced time is reflected immediately
        long newReportedTime = (Long) getCurrentTime.invoke(coordinator);
        assertEquals("The reported time should update to the new forced time",
                newForcedTime, newReportedTime);
        assertThat("Hamcrest matcher confirms the updated forced time",
                newReportedTime, Matchers.equalTo(newForcedTime));
    }
}
