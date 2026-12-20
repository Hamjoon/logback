package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Fixed version of {@code RollingCalendar_isCollisionFree_3_SBTest}.
 *
 * <p>The original test assumed public visibility of several members of {@link RollingCalendar}
 * (constructor, enum, constants). In the actual Logback implementation these members are
 * package‑private or private, so the test is adapted to use reflection and locally defined
 * time constants.</p>
 */
public class RollingCalendar_isCollisionFree_3_SBTest {

    /**
     * Concrete {@link RollingCalendar} that lets us stub the {@code collision(long)} method.
     */
    private static class TestRollingCalendar extends RollingCalendar {
        private final Map<Long, Boolean> collisionMap = new HashMap<>();

        TestRollingCalendar() {
            // The real RollingCalendar requires a date pattern; any valid pattern works for the test.
            super("yyyy-MM-dd");
        }

        void setCollisionResult(long period, boolean result) {
            collisionMap.put(period, result);
        }

        @Override
        protected boolean collision(long period) {
            Boolean r = collisionMap.get(period);
            return r != null ? r : false;
        }
    }

    /**
     * Helper to obtain the {@code PeriodicityType} enum constant by name via reflection.
     */
    private static Object getPeriodicityEnum(String name) throws Exception {
        Class<?> enumClass = Class.forName(
                "ch.qos.logback.core.rolling.helper.RollingCalendar$PeriodicityType");
        @SuppressWarnings("unchecked")
        Object constant = Enum.valueOf((Class<Enum>) enumClass, name);
        return constant;
    }

    @Test
    public void testIsCollisionFree() throws Exception {
        TestRollingCalendar rc = new TestRollingCalendar();

        // Access the private field that stores the periodicity type.
        Field periodicityField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodicityField.setAccessible(true);

        // --------------------------------------------------------------------
        // TOP_OF_HOUR
        // --------------------------------------------------------------------
        periodicityField.set(rc, getPeriodicityEnum("TOP_OF_HOUR"));
        long hourPeriod = 12L * 60L * 60L * 1000L; // 12 hours in milliseconds

        // No collision -> should be true
        rc.setCollisionResult(hourPeriod, false);
        assertTrue("TOP_OF_HOUR with no collision should be collision‑free", rc.isCollisionFree());

        // Collision -> should be false
        rc.setCollisionResult(hourPeriod, true);
        assertFalse("TOP_OF_HOUR with a collision should not be collision‑free", rc.isCollisionFree());

        // --------------------------------------------------------------------
        // TOP_OF_DAY
        // --------------------------------------------------------------------
        periodicityField.set(rc, getPeriodicityEnum("TOP_OF_DAY"));
        long day7   = 7L   * 24L * 60L * 60L * 1000L; // 7 days
        long day31  = 31L  * 24L * 60L * 60L * 1000L; // 31 days
        long day365 = 365L * 24L * 60L * 60L * 1000L; // 365 days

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

        // Second check (31 days) true -> false
        rc.setCollisionResult(day7, false);
        rc.setCollisionResult(day31, true);
        rc.setCollisionResult(day365, false);
        assertFalse("TOP_OF_DAY with a collision on 31‑day check should not be collision‑free", rc.isCollisionFree());

        // Third check (365 days) true -> false
        rc.setCollisionResult(day7, false);
        rc.setCollisionResult(day31, false);
        rc.setCollisionResult(day365, true);
        assertFalse("TOP_OF_DAY with a collision on 365‑day check should not be collision‑free", rc.isCollisionFree());

        // --------------------------------------------------------------------
        // TOP_OF_WEEK
        // --------------------------------------------------------------------
        periodicityField.set(rc, getPeriodicityEnum("TOP_OF_WEEK"));
        long week34  = 34L  * 24L * 60L * 60L * 1000L; // 34 days
        long week366 = 366L * 24L * 60L * 60L * 1000L; // 366 days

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
        periodicityField.set(rc, getPeriodicityEnum("TOP_OF_MONTH"));
        assertTrue("Default case should be collision‑free", rc.isCollisionFree());
    }

    // Simple assertion helpers to avoid static import issues in some environments.
    private static void assertTrue(String msg, boolean condition) {
        org.junit.Assert.assertTrue(msg, condition);
    }

    private static void assertFalse(String msg, boolean condition) {
        org.junit.Assert.assertFalse(msg, condition);
    }
}
