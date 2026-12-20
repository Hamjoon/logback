package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_8_SBTest {

    @Test
    public void testComputeElapsedPeriodsSinceLastClean() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a TimeBasedArchiveRemover instance with a mocked RollingCalendar
        // --------------------------------------------------------------------
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        // inject the mock into the private field 'rc'
        Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(remover, mockRc);

        // --------------------------------------------------------------------
        // Obtain private constants needed for the test via reflection
        // --------------------------------------------------------------------
        Field inactivityTolField = TimeBasedArchiveRemover.class.getDeclaredField("INACTIVITY_TOLERANCE_IN_MILLIS");
        inactivityTolField.setAccessible(true);
        long inactivityTolerance = (Long) inactivityTolField.get(null);

        Field maxInactivityField = TimeBasedArchiveRemover.class.getDeclaredField("MAX_VALUE_FOR_INACTIVITY_PERIODS");
        maxInactivityField.setAccessible(true);
        int maxInactivityPeriods = (Integer) maxInactivityField.get(null);

        Field uninitializedField = TimeBasedArchiveRemover.class.getDeclaredField("UNINITIALIZED");
        uninitializedField.setAccessible(true);
        long UNINITIALIZED = (Long) uninitializedField.get(null);

        // --------------------------------------------------------------------
        // 1) First clean‑up (lastHeartBeat == UNINITIALIZED)
        // --------------------------------------------------------------------
        // Ensure the private field 'lastHeartBeat' is UNINITIALIZED (the default)
        Field hbField = TimeBasedArchiveRemover.class.getDeclaredField("lastHeartBeat");
        hbField.setAccessible(true);
        hbField.setLong(remover, UNINITIALIZED);

        long now = System.currentTimeMillis();

        // a) Normal case – the calendar reports 5 elapsed periods
        Mockito.when(mockRc.periodBarriersCrossed(now, now + inactivityTolerance)).thenReturn(5L);
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        assertEquals("When UNINITIALIZED and calendar returns 5, result should be 5", 5, result);

        // b) Excessive periods – the calendar reports a value larger than the cap
        Mockito.when(mockRc.periodBarriersCrossed(now, now + inactivityTolerance)).thenReturn(20L);
        result = remover.computeElapsedPeriodsSinceLastClean(now);
        assertEquals("Result must be capped at MAX_VALUE_FOR_INACTIVITY_PERIODS",
                maxInactivityPeriods, result);

        // --------------------------------------------------------------------
        // 2) Subsequent clean‑up (lastHeartBeat already set)
        // --------------------------------------------------------------------
        long previousHeartbeat = now - 10_000L; // arbitrary previous heartbeat
        hbField.setLong(remover, previousHeartbeat);

        // Calendar should be asked for the distance between previousHeartbeat and now
        Mockito.when(mockRc.periodBarriersCrossed(previousHeartbeat, now)).thenReturn(3L);
        result = remover.computeElapsedPeriodsSinceLastClean(now);
        assertEquals("When lastHeartBeat is set, result should equal calendar's value", 3, result);
    }
}
