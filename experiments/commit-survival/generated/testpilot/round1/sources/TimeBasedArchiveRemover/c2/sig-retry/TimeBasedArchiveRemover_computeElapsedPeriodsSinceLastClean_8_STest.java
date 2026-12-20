package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link TimeBasedArchiveRemover#computeElapsedPeriodsSinceLastClean(long)}.
 *
 * The original test failed because {@code TimeBasedArchiveRemover} does not have a
 * no‑arg constructor and does not expose a {@code setPeriod} method.  To make the test
 * compile and work we:
 *
 * <ul>
 *   <li>create a minimal {@code FileNamePattern} instance (the pattern itself is not
 *       used by the method under test);</li>
 *   <li>provide a {@code RollingCalendar} that returns {@code Periodicity.TOP_OF_SECOND},
 *       whose denominator is 1000 ms (i.e. a 1‑second period);</li>
 *   <li>instantiate {@code TimeBasedArchiveRemover} with those two objects;</li>
 *   <li>override the private {@code period} field via reflection so the remover works
 *       with the desired 1‑second period.</li>
 * </ul>
 *
 * The test then verifies the elapsed‑period calculation for three successive calls.
 */
public class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_8_STest {

    @Test
    public void testComputeElapsedPeriodsSinceLastClean() throws Exception {
        // --------------------------------------------------------------------
        // 1️⃣  Build the minimal objects required by the constructor
        // --------------------------------------------------------------------
        // FileNamePattern – the pattern string is irrelevant for this test.
        FileNamePattern fileNamePattern = new FileNamePattern("", null);

        // RollingCalendar – we only need a concrete instance that returns a
        //                 1‑second periodicity.  The enum {@code TOP_OF_SECOND}
        //                 has a denominator of 1000 ms.
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern) {
            @Override
            public Periodicity getPeriodicity() {
                return Periodicity.TOP_OF_SECOND;
            }
        };

        // --------------------------------------------------------------------
        // 2️⃣  Create the remover and force the period to 1000 ms
        // --------------------------------------------------------------------
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // The class stores the period in a private field called "period".
        // We set it directly via reflection to avoid dealing with internal
        // constructor logic.
        Field periodField = TimeBasedArchiveRemover.class.getDeclaredField("period");
        periodField.setAccessible(true);
        periodField.setLong(remover, 1000L); // 1 second

        // --------------------------------------------------------------------
        // 3️⃣  Perform the three checks described in the original test
        // --------------------------------------------------------------------
        // First call – no previous clean period, should return 0
        int elapsed1 = remover.computeElapsedPeriodsSinceLastClean(5_000L); // 5 s
        assertEquals("First call should report 0 elapsed periods", 0, elapsed1);

        // Second call – 3 s later (8 s total). Expected elapsed = 3
        int elapsed2 = remover.computeElapsedPeriodsSinceLastClean(8_000L); // 8 s
        assertEquals("Second call should report 3 elapsed periods", 3, elapsed2);

        // Third call – still within the same period (8.4 s). Expected elapsed = 0
        int elapsed3 = remover.computeElapsedPeriodsSinceLastClean(8_400L); // 8.4 s
        assertEquals("Third call within same period should report 0 elapsed periods", 0, elapsed3);
    }
}
