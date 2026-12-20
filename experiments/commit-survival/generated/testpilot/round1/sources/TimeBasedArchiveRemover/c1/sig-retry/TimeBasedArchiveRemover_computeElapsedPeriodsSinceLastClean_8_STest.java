package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_8_STest {

    @Test
    public void testComputeElapsedPeriodsSinceLastClean() throws Exception {
        // Create the remover instance – the constructor requires a FileNamePattern and a RollingCalendar.
        // For the purpose of this test they are not used, so we can safely pass null.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, null);

        // ---- set up the internal period (in milliseconds) ----
        // The field name in Logback 1.2.x is "period"
        Field periodField = TimeBasedArchiveRemover.class.getDeclaredField("period");
        periodField.setAccessible(true);
        long periodInMillis = 1_000L; // 1 second
        periodField.setLong(remover, periodInMillis);

        // ---- obtain the private lastCheck field for inspection ----
        Field lastCheckField = TimeBasedArchiveRemover.class.getDeclaredField("lastCheck");
        lastCheckField.setAccessible(true);

        // ---- 1. First call when lastCheck == 0 ---------------------------------
        lastCheckField.setLong(remover, 0L);
        long now = 5_000L; // 5 seconds after epoch
        int elapsed = remover.computeElapsedPeriodsSinceLastClean(now);
        assertEquals("When lastCheck is zero the method should return 0", 0, elapsed);
        assertEquals("lastCheck must be initialised to the supplied now value", now,
                lastCheckField.getLong(remover));

        // ---- 2. Normal case: several full periods have elapsed -----------------
        long base = 10_000L;               // arbitrary base timestamp
        lastCheckField.setLong(remover, base);
        now = base + 3_500L;               // 3 full periods (3 000 ms) + 500 ms extra
        elapsed = remover.computeElapsedPeriodsSinceLastClean(now);
        assertEquals("Should report three full periods elapsed", 3, elapsed);
        assertEquals("lastCheck must be updated to the current now after a positive result",
                now, lastCheckField.getLong(remover));

        // ---- 3. Edge case: less than one full period elapsed -------------------
        base = now;                       // start from the just‑updated lastCheck
        lastCheckField.setLong(remover, base);
        now = base + 500L;                // only half a period
        elapsed = remover.computeElapsedPeriodsSinceLastClean(now);
        assertEquals("Should report zero when less than one full period elapsed", 0, elapsed);
        assertEquals("lastCheck must stay unchanged when no full period has passed",
                base, lastCheckField.getLong(remover));
    }
}
