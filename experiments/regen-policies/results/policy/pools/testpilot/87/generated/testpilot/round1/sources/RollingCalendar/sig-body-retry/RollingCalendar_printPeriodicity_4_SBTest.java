package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Fixed version of {@code RollingCalendar_printPeriodicity_4_SBTest}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code RollingCalendar} does not expose a public no‑arg constructor – it requires a date pattern.</li>
 *   <li>The {@code PeriodicityType} enum is package‑private (or otherwise not directly visible), so the test
 *       could not reference {@code RollingCalendar.PeriodicityType} directly.</li>
 * </ul>
 *
 * <p>This version:
 * <ol>
 *   <li>Instantiates {@code RollingCalendar} with a dummy pattern.</li>
 *   <li>Obtains the {@code PeriodicityType} enum via reflection.</li>
 *   <li>Uses reflection to set the private {@code periodicityType} field.</li>
 *   <li>Maps enum constants to the expected log messages using the enum name (no direct reference to the type).</li>
 * </ol>
 *
 * <p>The behaviour of {@code RollingCalendar#printPeriodicity} is unchanged; the test only adapts to the
 * visibility constraints of the production code.
 */
public class RollingCalendar_printPeriodicity_4_SBTest {

    @Test
    public void testPrintPeriodicity() throws Exception {
        // Mock the ContextAwareBase that receives the log messages
        ContextAwareBase cab = Mockito.mock(ContextAwareBase.class);

        // RollingCalendar requires a date pattern – any valid pattern works for the test
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // Access the private field that stores the periodicity type
        Field periodicityField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodicityField.setAccessible(true);

        // Obtain the (possibly non‑public) PeriodicityType enum via reflection
        Class<?> periodicityEnumClass = Class.forName(
                "ch.qos.logback.core.rolling.helper.RollingCalendar$PeriodicityType");

        // Iterate over every defined PeriodicityType and verify the correct message is logged
        Object[] enumConstants = periodicityEnumClass.getEnumConstants();
        for (Object type : enumConstants) {
            // Set the periodicity type for this iteration
            periodicityField.set(rc, type);

            // Reset the mock to clear previous interactions
            Mockito.reset(cab);

            // Invoke the method under test
            rc.printPeriodicity(cab);

            // Verify that the expected message was sent to the ContextAwareBase
            String expectedMessage = expectedMessageFor(type);
            Mockito.verify(cab).addInfo(expectedMessage);
        }

        // Additionally verify the default/unknown case by setting the field to null
        periodicityField.set(rc, null);
        Mockito.reset(cab);
        rc.printPeriodicity(cab);
        Mockito.verify(cab).addInfo("Unknown periodicity.");
    }

    /**
     * Maps a {@code PeriodicityType} enum constant (obtained via reflection) to the message
     * produced by {@link RollingCalendar#printPeriodicity}.
     *
     * @param type an enum constant of {@code RollingCalendar$PeriodicityType}
     * @return the expected log message
     */
    private static String expectedMessageFor(Object type) {
        // The enum constant's {@code name()} matches the original enum identifiers
        String name = type.toString(); // enum's toString() returns its name
        switch (name) {
            case "TOP_OF_MILLISECOND":
                return "Roll-over every millisecond.";
            case "TOP_OF_SECOND":
                return "Roll-over every second.";
            case "TOP_OF_MINUTE":
                return "Roll-over every minute.";
            case "TOP_OF_HOUR":
                return "Roll-over at the top of every hour.";
            case "HALF_DAY":
                return "Roll-over at midday and midnight.";
            case "TOP_OF_DAY":
                return "Roll-over at midnight.";
            case "TOP_OF_WEEK":
                return "Rollover at the start of week.";
            case "TOP_OF_MONTH":
                return "Rollover at start of every month.";
            default:
                return "Unknown periodicity.";
        }
    }
}
