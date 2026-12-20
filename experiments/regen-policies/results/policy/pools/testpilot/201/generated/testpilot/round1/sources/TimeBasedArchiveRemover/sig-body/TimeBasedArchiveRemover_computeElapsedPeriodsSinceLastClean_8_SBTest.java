package ch.qos.logback.core.rolling.helper;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedArchiveRemover#computeElapsedPeriodsSinceLastClean(long)}.
 * The test covers both the “first clean‑up” path (when {@code lastHeartBeat}
 * is {@code UNINITIALIZED}) and the regular path (when a previous heartbeat
 * is recorded).
 */
public class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_8_SBTest {

    /**
     * A thin subclass that exposes the protected fields of {@link TimeBasedArchiveRemover}
     * so that the test can manipulate them.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
        void setRc(RollingCalendar rc) {
            this.rc = rc;
        }

        void setLastHeartBeat(long hb) {
            this.lastHeartBeat = hb;
        }
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastClean() {
        // -----------------------------------------------------------------
        // Arrange – common objects
        // -----------------------------------------------------------------
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover();
        remover.setRc(mockRc);

        // -----------------------------------------------------------------
        // 1️⃣ First‑clean‑up branch (lastHeartBeat == UNINITIALIZED)
        // -----------------------------------------------------------------
        long now = 10_000L; // arbitrary “current” time in ms

        // The method adds INACTIVITY_TOLERANCE_IN_MILLIS to the current time.
        // In Logback the constant is 1000 ms; we use the same value here.
        long nowPlusTolerance = now + 1_000L;

        // Simulate a large number of crossed period barriers so that the
        // result is capped by MAX_VALUE_FOR_INACTIVITY_PERIODS (10).
        Mockito.when(mockRc.periodBarriersCrossed(now, nowPlusTolerance))
               .thenReturn(12L); // > MAX_VALUE_FOR_INACTIVITY_PERIODS

        int firstResult = remover.computeElapsedPeriodsSinceLastClean(now);
        // The method should cap the value at the defined maximum (10).
        assertEquals(10, firstResult);

        // -----------------------------------------------------------------
        // 2️⃣ Regular branch (lastHeartBeat already set)
        // -----------------------------------------------------------------
        long previousHeartbeat = 5_000L;
        remover.setLastHeartBeat(previousHeartbeat);

        long later = 15_000L; // a later moment in time
        Mockito.when(mockRc.periodBarriersCrossed(previousHeartbeat, later))
               .thenReturn(3L); // any non‑zero value is acceptable

        int secondResult = remover.computeElapsedPeriodsSinceLastClean(later);
        assertEquals(3, secondResult);
    }
}
