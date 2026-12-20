package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code computeElapsedPeriodsSinceLastClean} method of
 * {@link TimeBasedArchiveRemover}. The test covers both branches:
 * <ul>
 *   <li>when {@code lastHeartBeat} is {@code UNINITIALIZED}</li>
 *   <li>when {@code lastHeartBeat} has been set to a previous timestamp</li>
 * </ul>
 */
public class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_8_SBTest {

    @Test
    public void testComputeElapsedPeriodsSinceLastClean() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a TimeBasedArchiveRemover instance and inject a mocked
        // RollingCalendar so we can control the return value of
        // periodBarriersCrossed(...).
        // -----------------------------------------------------------------
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Mock RollingCalendar
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        // inject the mock into the remover (field name is "rc")
        Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(remover, mockRc);

        // -----------------------------------------------------------------
        // Helper to access private static constants via reflection
        // -----------------------------------------------------------------
        Field uninitializedField = TimeBasedArchiveRemover.class.getDeclaredField("UNINITIALIZED");
        uninitializedField.setAccessible(true);
        long UNINITIALIZED = (Long) uninitializedField.get(null);

        Field maxInactivityField = TimeBasedArchiveRemover.class.getDeclaredField("MAX_VALUE_FOR_INACTIVITY_PERIODS");
        maxInactivityField.setAccessible(true);
        int MAX_VALUE_FOR_INACTIVITY_PERIODS = (Integer) maxInactivityField.get(null);

        // -----------------------------------------------------------------
        // 1) Scenario: lastHeartBeat == UNINITIALIZED
        // -----------------------------------------------------------------
        // Ensure the internal lastHeartBeat is UNINITIALIZED
        Field lastHeartBeatField = TimeBasedArchiveRemover.class.getDeclaredField("lastHeartBeat");
        lastHeartBeatField.setAccessible(true);
        lastHeartBeatField.setLong(remover, UNINITIALIZED);

        long now = System.currentTimeMillis();

        // The method will call rc.periodBarriersCrossed(now, now+INACTIVITY_TOLERANCE_IN_MILLIS)
        // We let it return a value larger than the max constant to verify the min() logic.
        int returnedPeriods = MAX_VALUE_FOR_INACTIVITY_PERIODS + 10;
        Mockito.when(mockRc.periodBarriersCrossed(now, now + getInactivityTolerance(remover)))
               .thenReturn((long) returnedPeriods);

        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // Expected value is the min between the mocked return and the max constant
        int expected = Math.min(returnedPeriods, MAX_VALUE_FOR_INACTIVITY_PERIODS);
        assertEquals("When lastHeartBeat is UNINITIALIZED the result should be capped by MAX_VALUE_FOR_INACTIVITY_PERIODS",
                     expected, result);

        // -----------------------------------------------------------------
        // 2) Scenario: lastHeartBeat has a previous value
        // -----------------------------------------------------------------
        long previousHeartBeat = now - 86_400_000L; // one day earlier
        lastHeartBeatField.setLong(remover, previousHeartBeat);

        // Mock the call rc.periodBarriersCrossed(previousHeartBeat, now) to return 3
        Mockito.when(mockRc.periodBarriersCrossed(previousHeartBeat, now))
               .thenReturn(3L);

        int result2 = remover.computeElapsedPeriodsSinceLastClean(now);
        assertEquals("When lastHeartBeat is set, the method should return the value from periodBarriersCrossed",
                     3, result2);
    }

    /**
     * Retrieves the private static constant {@code INACTIVITY_TOLERANCE_IN_MILLIS}
     * from {@link TimeBasedArchiveRemover} via reflection.
     */
    private static long getInactivityTolerance(TimeBasedArchiveRemover remover) throws Exception {
        Field f = TimeBasedArchiveRemover.class.getDeclaredField("INACTIVITY_TOLERANCE_IN_MILLIS");
        f.setAccessible(true);
        return (Long) f.get(null);
    }
}
