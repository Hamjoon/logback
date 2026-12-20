package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Locale;
import java.util.TimeZone;

/**
 * Tests the {@link RollingCalendar#getPeriodicityType()} method.
 *
 * The original test used a no‑arg constructor and a {@code setDatePattern}
 * method that are not present in the current {@code RollingCalendar} API.
 * It also referenced {@code RollingCalendar.PeriodicityType}, which in this
 * version of Logback is a top‑level enum {@code PeriodicityType} in the same
 * package.  The test has been updated to:
 *
 * <ul>
 *   <li>instantiate {@code RollingCalendar} with the pattern, time‑zone and locale
 *       required by the available constructors;</li>
 *   <li>use the package‑private {@code PeriodicityType} enum directly;</li>
 *   <li>remove the now‑non‑existent {@code setDatePattern} call.</li>
 * </ul>
 */
public class RollingCalendar_getPeriodicityType_1_STest {

    @Test
    public void testGetPeriodicityType() {
        // each entry: {datePattern, expected PeriodicityType}
        Object[][] cases = {
                {"yyyy-MM-dd", PeriodicityType.TOP_OF_DAY},
                {"yyyy-MM-dd_HH", PeriodicityType.TOP_OF_HOUR},
                {"yyyy-MM-dd_HH-mm", PeriodicityType.TOP_OF_MINUTE},
                {"yyyy-ww", PeriodicityType.TOP_OF_WEEK},
                {"yyyy-MM", PeriodicityType.TOP_OF_MONTH}
        };

        for (Object[] c : cases) {
            String pattern = (String) c[0];
            PeriodicityType expected = (PeriodicityType) c[1];

            // RollingCalendar requires the pattern, a TimeZone and a Locale.
            RollingCalendar rc = new RollingCalendar(pattern,
                                                    TimeZone.getDefault(),
                                                    Locale.getDefault());

            PeriodicityType actual = rc.getPeriodicityType();

            assertEquals("Pattern \"" + pattern + "\" should yield " + expected,
                         expected, actual);
        }
    }
}
