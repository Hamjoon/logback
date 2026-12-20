// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// ch.qos.logback.core.util.Duration
// public static Duration buildByDays(double value)
public class Duration_buildByDays_5_STest {

    @Test
    public void testBuildByDays() {
        // 1 day = 24 * 60 * 60 * 1000 = 86_400_000 ms
        Duration oneDay = Duration.buildByDays(1.0);
        assertNotNull(oneDay);
        assertEquals(86_400_000L, oneDay.getMilliseconds());

        // 0.5 day = 12 * 60 * 60 * 1000 = 43_200_000 ms
        Duration halfDay = Duration.buildByDays(0.5);
        assertNotNull(halfDay);
        assertEquals(43_200_000L, halfDay.getMilliseconds());

        // 1.5 days = 1 day + 0.5 day = 129_600_000 ms
        Duration oneAndHalfDay = Duration.buildByDays(1.5);
        assertNotNull(oneAndHalfDay);
        assertEquals(129_600_000L, oneAndHalfDay.getMilliseconds());

        // Negative value should produce negative milliseconds
        Duration negativeTwoDays = Duration.buildByDays(-2.0);
        assertNotNull(negativeTwoDays);
        assertEquals(-172_800_000L, negativeTwoDays.getMilliseconds());

        // Zero days should result in zero milliseconds
        Duration zeroDays = Duration.buildByDays(0.0);
        assertNotNull(zeroDays);
        assertEquals(0L, zeroDays.getMilliseconds());
    }
}
