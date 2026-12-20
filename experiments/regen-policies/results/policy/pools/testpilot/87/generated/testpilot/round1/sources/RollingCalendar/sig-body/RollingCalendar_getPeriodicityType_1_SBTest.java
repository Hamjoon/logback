package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.RollingCalendar.PeriodicityType;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests for {@link RollingCalendar#getPeriodicityType()}.
 * The test creates {@link RollingCalendar} instances with various date patterns
 * and verifies that the computed {@link PeriodicityType} matches the expected
 * value.
 */
public class RollingCalendar_getPeriodicityType_1_SBTest {

    @Test
    public void testGetPeriodicityType() {
        // Map of date pattern -> expected PeriodicityType
        Map<String, PeriodicityType> expectations = new LinkedHashMap<String, PeriodicityType>();
        expectations.put("yyyy", PeriodicityType.INFINITE);          // no time component -> infinite
        expectations.put("yyyy-MM", PeriodicityType.MONTHLY);
        expectations.put("yyyy-ww", PeriodicityType.WEEKLY);
        expectations.put("yyyy-MM-dd", PeriodicityType.DAILY);
        expectations.put("yyyy-MM-dd_HH", PeriodicityType.HOURLY);
        expectations.put("yyyy-MM-dd_HH-mm", PeriodicityType.MINUTELY);
        expectations.put("yyyy-MM-dd_HH-mm-ss", PeriodicityType.SECONDLY);

        for (Map.Entry<String, PeriodicityType> entry : expectations.entrySet()) {
            String pattern = entry.getKey();
            PeriodicityType expected = entry.getValue();

            RollingCalendar rc = new RollingCalendar(pattern);
            PeriodicityType actual = rc.getPeriodicityType();

            assertEquals(
                "Pattern \"" + pattern + "\" should yield " + expected + " but got " + actual,
                expected,
                actual
            );
        }
    }
}
