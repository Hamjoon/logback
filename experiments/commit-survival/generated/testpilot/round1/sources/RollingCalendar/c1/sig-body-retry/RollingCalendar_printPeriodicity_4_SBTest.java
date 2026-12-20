package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tests the {@link RollingCalendar#printPeriodicity(ContextAwareBase)} method.
 * The test iterates over all known {@code PeriodicityType} enum values,
 * injects each one into a fresh {@code RollingCalendar} instance via reflection,
 * invokes {@code printPeriodicity} and verifies that the correct message is
 * logged through {@code ContextAwareBase#addInfo(String)}.
 */
public class RollingCalendar_printPeriodicity_4_SBTest {

    @Test
    public void testPrintPeriodicity() throws Exception {
        // Mapping from enum constant to the exact message that should be logged.
        Map<PeriodicityType, String> expectedMessages = new EnumMap<>(PeriodicityType.class);
        expectedMessages.put(PeriodicityType.TOP_OF_MILLISECOND,
                "Roll-over every millisecond.");
        expectedMessages.put(PeriodicityType.TOP_OF_SECOND,
                "Roll-over every second.");
        expectedMessages.put(PeriodicityType.TOP_OF_MINUTE,
                "Roll-over every minute.");
        expectedMessages.put(PeriodicityType.TOP_OF_HOUR,
                "Roll-over at the top of every hour.");
        expectedMessages.put(PeriodicityType.HALF_DAY,
                "Roll-over at midday and midnight.");
        expectedMessages.put(PeriodicityType.TOP_OF_DAY,
                "Roll-over at midnight.");
        expectedMessages.put(PeriodicityType.TOP_OF_WEEK,
                "Rollover at the start of week.");
        expectedMessages.put(PeriodicityType.TOP_OF_MONTH,
                "Rollover at start of every month.");

        // Access the private field that stores the periodicity type.
        Field periodicityField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodicityField.setAccessible(true);

        // Mock the ContextAwareBase that receives the log messages.
        ContextAwareBase cab = Mockito.mock(ContextAwareBase.class);

        // Iterate over each enum constant, inject it, invoke the method and verify.
        for (PeriodicityType enumConstant : PeriodicityType.values()) {
            // RollingCalendar does not have a no‑arg constructor; use the constructor that
            // accepts a TimeZone (the most common one in the actual Logback source).
            RollingCalendar rc = new RollingCalendar(TimeZone.getDefault());

            // Inject the enum constant into the private field.
            periodicityField.set(rc, enumConstant);

            // Reset mock interactions before each call.
            Mockito.reset(cab);

            // Call the method under test.
            rc.printPeriodicity(cab);

            String expected = expectedMessages.get(enumConstant);
            // If the enum constant is not in our map, the method would log "Unknown periodicity."
            if (expected == null) {
                expected = "Unknown periodicity.";
            }

            // Verify that exactly one call with the expected message was made.
            Mockito.verify(cab).addInfo(expected);
            Mockito.verifyNoMoreInteractions(cab);
        }
    }
}
