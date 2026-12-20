package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

/**
 * Tests for {@link TimeUtil#computeStartOfNextMonth(long)}.
 */
public class TimeUtil_computeStartOfNextMonth_6_STest {

    @Test
    public void testComputeStartOfNextMonth() {
        // Case 1: a regular month (March -> April)
        long nowMarch = Instant.parse("2021-03-15T10:30:45.123Z").toEpochMilli();
        long expectedAprilStart = Instant.parse("2021-04-01T00:00:00Z").toEpochMilli();
        assertEquals("Start of next month for a date in March should be 1‑Apr 00:00 UTC",
                expectedAprilStart, TimeUtil.computeStartOfNextMonth(nowMarch));

        // Case 2: end of year (December -> January of next year)
        long nowDec = Instant.parse("2020-12-31T23:59:59.999Z").toEpochMilli();
        long expectedJanStart = Instant.parse("2021-01-01T00:00:00Z").toEpochMilli();
        assertEquals("Start of next month for a date at year‑end should be 1‑Jan 00:00 UTC",
                expectedJanStart, TimeUtil.computeStartOfNextMonth(nowDec));
    }
}
