package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextSecond_1_SBTest {

    @Test
    public void testComputeStartOfNextSecond() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1) When the supplied instant is exactly on a second boundary,
            // the result should be exactly 1000 ms later.
            long nowExact = 1_600_000_000_000L; // divisible by 1000
            long expectedExact = nowExact + 1_000L;
            assertEquals("Exact‑second case failed",
                    expectedExact,
                    TimeUtil.computeStartOfNextSecond(nowExact));

            // 2) When the supplied instant is somewhere inside a second,
            // the result should be the start of the following second.
            long now = 1_600_000_000_123L; // 123 ms into the second
            Calendar cal = Calendar.getInstance(); // uses the forced UTC zone
            cal.setTimeInMillis(now);
            cal.set(Calendar.MILLISECOND, 0);
            cal.add(Calendar.SECOND, 1);
            long expected = cal.getTimeInMillis();

            assertEquals("Mid‑second case failed",
                    expected,
                    TimeUtil.computeStartOfNextSecond(now));
        } finally {
            // Restore the original time‑zone to avoid side effects on other tests
            TimeZone.setDefault(originalZone);
        }
    }
}
