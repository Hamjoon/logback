package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.TimeZone;
import java.util.Locale;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link RollingCalendar#computePeriodicityType()}.
 *
 * <p>The original test failed because the {@code RollingCalendar} API has changed:
 * <ul>
 *   <li>The nested {@code PeriodicityType} enum is no longer public, so it cannot be imported directly.</li>
 *   <li>{@code RollingCalendar} no longer has a no‑arg constructor nor the {@code setContext},
 *       {@code setDatePattern} methods used in the original test.</li>
 *   <li>Instead a constructor that accepts the date pattern (and optionally a {@link TimeZone}
 *       and {@link Locale}) must be used.</li>
 * </ul>
 *
 * <p>This version adapts to the new API by:
 * <ul>
 *   <li>Creating a new {@code RollingCalendar} instance with the pattern supplied to the constructor.</li>
 *   <li>Comparing the {@code name()} of the returned {@code PeriodicityType} enum with the expected
 *       string representation, avoiding direct reference to the (non‑public) enum type.</li>
 * </ul>
 */
public class RollingCalendar_computePeriodicityType_2_SBTest {

    @Test
    public void testComputePeriodicityType() {
        // Each test case consists of a date pattern and the expected enum name.
        Object[][] cases = {
                // pattern                     expected enum name
                {"yyyy-MM-dd_HH-mm", "TOP_OF_MINUTE"},
                {"yyyy-MM-dd_HH",    "TOP_OF_HOUR"},
                {"yyyy-MM-dd",       "TOP_OF_DAY"},
                {"yyyy-ww",          "TOP_OF_WEEK"},
                {"yyyy-MM",          "TOP_OF_MONTH"},
                {"yyyy",             "ERRONEOUS"}
        };

        for (Object[] c : cases) {
            String pattern = (String) c[0];
            String expectedEnumName = (String) c[1];

            // RollingCalendar now requires the pattern (and optionally TZ/Locale) in its constructor.
            RollingCalendar rc = new RollingCalendar(pattern, TimeZone.getDefault(), Locale.getDefault());

            // The computePeriodicityType method returns the (non‑public) enum.
            Object actualEnum = rc.computePeriodicityType();

            // Guard against a null return (should never happen, but makes the test clearer).
            assertEquals(
                    "Pattern \"" + pattern + "\" should yield enum " + expectedEnumName,
                    expectedEnumName,
                    actualEnum != null ? actualEnum.toString() : null
            );
        }
    }
}
