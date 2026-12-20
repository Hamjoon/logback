package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class RollingCalendar_isCollisionFree_3_SBTest {

    /**
     * A concrete RollingCalendar that allows us to control the result of {@code collision(long)}.
     */
    private static class TestRollingCalendar extends RollingCalendar {
        private final Map<Long, Boolean> collisionMap = new HashMap<>();

        void setCollisionResult(long period, boolean result) {
            collisionMap.put(period, result);
        }

        @Override
        protected boolean collision(long period) {
            // Return the stubbed value if present, otherwise default to false (no collision).
            Boolean r = collisionMap.get(period);
            return r != null ? r : false;
        }
    }

    @Test
    public void testIsCollisionFree() throws Exception {
        TestRollingCalendar rc = new TestRollingCalendar();

        // Helper to set the private enum field 'periodicityType'.
        Field periodicityField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodicityField.setAccessible(true);

        // --------------------------------------------------------------------
        // TOP_OF_HOUR
        // --------------------------------------------------------------------
        periodicityField.set(rc, RollingCalendar.PeriodicityType.TOP_OF_HOUR);
        long hourPeriod = 12L * RollingCalendar.MILLIS_IN_ONE_HOUR;

        // No collision -> should be true
        rc.setCollisionResult(hourPeriod, false);
        assertTrue("TOP_OF_HOUR with no collision should be collision‑free", rc.isCollisionFree());

        // Collision -> should be false
        rc.setCollisionResult(hourPeriod, true);
        assertFalse("TOP_OF_HOUR with a collision should not be collision‑free", rc.isCollisionFree());

        // --------------------------------------------------------------------
        // TOP_OF_DAY
        // --------------------------------------------------------------------
        periodicityField.set(rc, RollingCalendar.PeriodicityType.TOP_OF_DAY);
        long day7 = 7L * RollingCalendar.MILLIS_IN_ONE_DAY;
        long day31 = 31L * RollingCalendar.MILLIS_IN_ONE_DAY;
        long day365 = 365L * RollingCalendar.MILLIS_IN_ONE_DAY;

        // All collisions false -> true
        rc.setCollisionResult(day7, false);
        rc.setCollisionResult(day31, false);
        rc.setCollisionResult(day365, false);
        assertTrue("TOP_OF_DAY with all collisions false should be collision‑free", rc.isCollisionFree());

        // First check (7 days) true -> false
        rc.setCollisionResult(day7, true);
        rc.setCollisionResult(day31, false);
        rc.setCollisionResult(day365, false);
        assertFalse("TOP_OF_DAY with a collision on 7‑day check should not be collision‑free", rc.isCollisionFree());

        // Reset first to false, second true -> false
        rc.setCollisionResult(day7, false);
        rc.setCollisionResult(day31, true);
        rc.setCollisionResult(day365, false);
        assertFalse("TOP_OF_DAY with a collision on 31‑day check should not be collision‑free", rc.isCollisionFree());

        // Reset first two to false, third true -> false
        rc.setCollisionResult(day7, false);
        rc.setCollisionResult(day31, false);
        rc.setCollisionResult(day365, true);
        assertFalse("TOP_OF_DAY with a collision on 365‑day check should not be collision‑free", rc.isCollisionFree());

        // --------------------------------------------------------------------
        // TOP_OF_WEEK
        // --------------------------------------------------------------------
        periodicityField.set(rc, RollingCalendar.PeriodicityType.TOP_OF_WEEK);
        long week34 = 34L * RollingCalendar.MILLIS_IN_ONE_DAY;
        long week366 = 366L * RollingCalendar.MILLIS_IN_ONE_DAY;

        // All collisions false -> true
        rc.setCollisionResult(week34, false);
        rc.setCollisionResult(week366, false);
        assertTrue("TOP_OF_WEEK with all collisions false should be collision‑free", rc.isCollisionFree());

        // First check true -> false
        rc.setCollisionResult(week34, true);
        rc.setCollisionResult(week366, false);
        assertFalse("TOP_OF_WEEK with a collision on 34‑day check should not be collision‑free", rc.isCollisionFree());

        // Second check true -> false
        rc.setCollisionResult(week34, false);
        rc.setCollisionResult(week366, true);
        assertFalse("TOP_OF_WEEK with a collision on 366‑day check should not be collision‑free", rc.isCollisionFree());

        // --------------------------------------------------------------------
        // Default (any other type) – should always be true
        // --------------------------------------------------------------------
        periodicityField.set(rc, RollingCalendar.PeriodicityType.TOP_OF_MONTH); // assuming such a value exists
        assertTrue("Default case should be collision‑free", rc.isCollisionFree());
    }
}
