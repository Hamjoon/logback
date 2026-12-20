package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.RollingCalendar.PeriodicityType;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class RollingCalendar_isCollisionFree_3_SBTest {

    /**
     * Helper subclass that allows us to control the result of {@code collision(long)}.
     */
    private static class TestRollingCalendar extends RollingCalendar {
        private final Map<Long, Boolean> collisionResults = new HashMap<>();

        void setCollisionResult(long period, boolean result) {
            collisionResults.put(period, result);
        }

        @Override
        protected boolean collision(long period) {
            // Return the stubbed value if present, otherwise default to false (no collision)
            Boolean r = collisionResults.get(period);
            return r != null ? r : false;
        }
    }

    @Test
    public void testIsCollisionFree() throws Exception {
        // -----------------------------------------------------------------
        // 1) TOP_OF_HOUR – no collision → true
        // -----------------------------------------------------------------
        TestRollingCalendar rcHourNoCollision = new TestRollingCalendar();
        setPeriodicity(rcHourNoCollision, PeriodicityType.TOP_OF_HOUR);
        // 12 * MILLIS_IN_ONE_HOUR
        long twelveHours = 12L * 60L * 60L * 1000L;
        rcHourNoCollision.setCollisionResult(twelveHours, false);
        assertTrue("TOP_OF_HOUR should be collision‑free when collision() returns false",
                rcHourNoCollision.isCollisionFree());

        // -----------------------------------------------------------------
        // 2) TOP_OF_HOUR – collision occurs → false
        // -----------------------------------------------------------------
        TestRollingCalendar rcHourCollision = new TestRollingCalendar();
        setPeriodicity(rcHourCollision, PeriodicityType.TOP_OF_HOUR);
        rcHourCollision.setCollisionResult(twelveHours, true);
        assertFalse("TOP_OF_HOUR should NOT be collision‑free when collision() returns true",
                rcHourCollision.isCollisionFree());

        // -----------------------------------------------------------------
        // 3) TOP_OF_DAY – all checks false → true
        // -----------------------------------------------------------------
        TestRollingCalendar rcDayAllClear = new TestRollingCalendar();
        setPeriodicity(rcDayAllClear, PeriodicityType.TOP_OF_DAY);
        long weekInDays = 7L * 24L * 60L * 60L * 1000L;          // 7 days
        long monthInDays = 31L * 24L * 60L * 60L * 1000L;        // 31 days
        long yearInDays = 365L * 24L * 60L * 60L * 1000L;        // 365 days
        rcDayAllClear.setCollisionResult(weekInDays, false);
        rcDayAllClear.setCollisionResult(monthInDays, false);
        rcDayAllClear.setCollisionResult(yearInDays, false);
        assertTrue("TOP_OF_DAY should be collision‑free when all collision() checks are false",
                rcDayAllClear.isCollisionFree());

        // -----------------------------------------------------------------
        // 4) TOP_OF_DAY – first check true → false
        // -----------------------------------------------------------------
        TestRollingCalendar rcDayFirstCollision = new TestRollingCalendar();
        setPeriodicity(rcDayFirstCollision, PeriodicityType.TOP_OF_DAY);
        rcDayFirstCollision.setCollisionResult(weekInDays, true);   // first check fails
        rcDayFirstCollision.setCollisionResult(monthInDays, false);
        rcDayFirstCollision.setCollisionResult(yearInDays, false);
        assertFalse("TOP_OF_DAY should NOT be collision‑free when the first collision() check returns true",
                rcDayFirstCollision.isCollisionFree());

        // -----------------------------------------------------------------
        // 5) TOP_OF_WEEK – all checks false → true
        // -----------------------------------------------------------------
        TestRollingCalendar rcWeekAllClear = new TestRollingCalendar();
        setPeriodicity(rcWeekAllClear, PeriodicityType.TOP_OF_WEEK);
        long thirtyFourDays = 34L * 24L * 60L * 60L * 1000L;
        long threeSixtySixDays = 366L * 24L * 60L * 60L * 1000L;
        rcWeekAllClear.setCollisionResult(thirtyFourDays, false);
        rcWeekAllClear.setCollisionResult(threeSixtySixDays, false);
        assertTrue("TOP_OF_WEEK should be collision‑free when both collision() checks are false",
                rcWeekAllClear.isCollisionFree());

        // -----------------------------------------------------------------
        // 6) TOP_OF_WEEK – second check true → false
        // -----------------------------------------------------------------
        TestRollingCalendar rcWeekSecondCollision = new TestRollingCalendar();
        setPeriodicity(rcWeekSecondCollision, PeriodicityType.TOP_OF_WEEK);
        rcWeekSecondCollision.setCollisionResult(thirtyFourDays, false);
        rcWeekSecondCollision.setCollisionResult(threeSixtySixDays, true);
        assertFalse("TOP_OF_WEEK should NOT be collision‑free when the second collision() check returns true",
                rcWeekSecondCollision.isCollisionFree());
    }

    /**
     * Utility to set the private {@code periodicityType} field of {@link RollingCalendar}.
     */
    private static void setPeriodicity(RollingCalendar rc, PeriodicityType type) throws Exception {
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, type);
    }
}
