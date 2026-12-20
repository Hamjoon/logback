package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link TimeBasedArchiveRemover#computeElapsedPeriodsSinceLastClean(long)}.
 */
public class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_8_STest {

    @Test
    public void testComputeElapsedPeriodsSinceLastClean() throws Exception {
        // The constructor of TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar.
        // For the purpose of this test only the internal fields `period` and `lastCleanPeriod`
        // are relevant, therefore we can safely pass null for both arguments.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, null);

        // Use a known period (1 hour) so that the arithmetic is easy to reason about.
        long oneHour = 60L * 60L * 1000L;
        setPrivateField(remover, "period", oneHour);

        // --------------------------------------------------------------------
        // 1. When lastCleanPeriod has never been set (-1) the method must return 0.
        // --------------------------------------------------------------------
        setPrivateField(remover, "lastCleanPeriod", -1L);
        assertEquals("When lastCleanPeriod == -1 the result must be 0",
                0, remover.computeElapsedPeriodsSinceLastClean(System.currentTimeMillis()));

        // --------------------------------------------------------------------
        // 2. Exactly one period elapsed since the last clean.
        // --------------------------------------------------------------------
        long now = System.currentTimeMillis();
        setPrivateField(remover, "lastCleanPeriod", now - oneHour);
        assertEquals("Exactly one period elapsed",
                1, remover.computeElapsedPeriodsSinceLastClean(now));

        // --------------------------------------------------------------------
        // 3. Multiple periods elapsed (3 periods in this case).
        // --------------------------------------------------------------------
        setPrivateField(remover, "lastCleanPeriod", now);
        assertEquals("Three periods elapsed",
                3, remover.computeElapsedPeriodsSinceLastClean(now + 3 * oneHour));

        // --------------------------------------------------------------------
        // 4. The supplied time is earlier than the last clean period – should yield 0.
        // --------------------------------------------------------------------
        setPrivateField(remover, "lastCleanPeriod", now + oneHour);
        assertEquals("Now earlier than lastCleanPeriod must yield 0",
                0, remover.computeElapsedPeriodsSinceLastClean(now));
    }

    /**
     * Utility that sets a private (or package‑private) field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the new value
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
