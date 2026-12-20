package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests the {@code computeElapsedPeriodsSinceLastClean} method of
 * {@link TimeBasedArchiveRemover}. The test covers both the
 * {@code UNINITIALIZED} (first‑clean) path and the regular path where a
 * previous heartbeat is present.
 *
 * Only a single {@code @Test} method is used as required.
 */
public class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_8_SBTest {

    @Test
    public void testComputeElapsedPeriodsSinceLastClean() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a TimeBasedArchiveRemover instance and inject a mock
        // RollingCalendar (rc) so we can control the return values of
        // periodBarriersCrossed(...).
        // -----------------------------------------------------------------
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, mockRc);

        // -----------------------------------------------------------------
        // Access the private static constants that influence the logic.
        // They are defined in the class as:
        //   static final long UNINITIALIZED = -1L;
        //   static final long INACTIVITY_TOLERANCE_IN_MILLIS = ...;
        //   static final int  MAX_VALUE_FOR_INACTIVITY_PERIODS = ...;
        // -----------------------------------------------------------------
        long UNINITIALIZED = (Long) getStaticField(TimeBasedArchiveRemover.class, "UNINITIALIZED");
        long INACTIVITY_TOLERANCE_IN_MILLIS = (Long) getStaticField(TimeBasedArchiveRemover.class,
                "INACTIVITY_TOLERANCE_IN_MILLIS");
        int MAX_VALUE_FOR_INACTIVITY_PERIODS = (Integer) getStaticField(TimeBasedArchiveRemover.class,
                "MAX_VALUE_FOR_INACTIVITY_PERIODS");

        // -----------------------------------------------------------------
        // 1) First‑clean scenario (lastHeartBeat == UNINITIALIZED)
        // -----------------------------------------------------------------
        setPrivateField(remover, "lastHeartBeat", UNINITIALIZED);

        long now = System.currentTimeMillis();

        // Simulate a huge number of periods crossed; the method should cap it
        // at MAX_VALUE_FOR_INACTIVITY_PERIODS.
        when(mockRc.periodBarriersCrossed(eq(now), eq(now + INACTIVITY_TOLERANCE_IN_MILLIS)))
                .thenReturn((long) MAX_VALUE_FOR_INACTIVITY_PERIODS + 100L);

        int resultFirst = remover.computeElapsedPeriodsSinceLastClean(now);
        assertEquals("When UNINITIALIZED, result must be capped at MAX_VALUE_FOR_INACTIVITY_PERIODS",
                MAX_VALUE_FOR_INACTIVITY_PERIODS, resultFirst);

        verify(mockRc, times(1))
                .periodBarriersCrossed(eq(now), eq(now + INACTIVITY_TOLERANCE_IN_MILLIS));

        // -----------------------------------------------------------------
        // 2) Normal scenario (lastHeartBeat already set)
        // -----------------------------------------------------------------
        long previousHeartBeat = now - 5_000L; // 5 seconds ago
        setPrivateField(remover, "lastHeartBeat", previousHeartBeat);

        // For this call we expect the method to forward the exact value returned
        // by periodBarriersCrossed without any capping.
        when(mockRc.periodBarriersCrossed(eq(previousHeartBeat), eq(now)))
                .thenReturn(3L);

        int resultNormal = remover.computeElapsedPeriodsSinceLastClean(now);
        assertEquals("When lastHeartBeat is set, the exact period count should be returned", 3, resultNormal);

        verify(mockRc, times(1))
                .periodBarriersCrossed(eq(previousHeartBeat), eq(now));
    }

    // -----------------------------------------------------------------
    // Helper utilities for reflective field access
    // -----------------------------------------------------------------
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getStaticField(Class<?> clazz, String fieldName) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(null);
    }
}
