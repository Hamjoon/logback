package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class RollingCalendar_printPeriodicity_4_SBTest {

    @Test
    public void testPrintPeriodicity() throws Exception {
        // Mock the ContextAwareBase that receives the log messages
        ContextAwareBase cab = Mockito.mock(ContextAwareBase.class);

        // Create a RollingCalendar instance that we will manipulate via reflection
        RollingCalendar rc = new RollingCalendar();

        // Access the private field that stores the periodicity type
        Field periodicityField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodicityField.setAccessible(true);

        // Iterate over every defined PeriodicityType and verify the correct message is logged
        for (RollingCalendar.PeriodicityType type : RollingCalendar.PeriodicityType.values()) {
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

    // Helper that maps a PeriodicityType to the message produced by printPeriodicity
    private static String expectedMessageFor(RollingCalendar.PeriodicityType type) {
        switch (type) {
            case TOP_OF_MILLISECOND:
                return "Roll-over every millisecond.";
            case TOP_OF_SECOND:
                return "Roll-over every second.";
            case TOP_OF_MINUTE:
                return "Roll-over every minute.";
            case TOP_OF_HOUR:
                return "Roll-over at the top of every hour.";
            case HALF_DAY:
                return "Roll-over at midday and midnight.";
            case TOP_OF_DAY:
                return "Roll-over at midnight.";
            case TOP_OF_WEEK:
                return "Rollover at the start of week.";
            case TOP_OF_MONTH:
                return "Rollover at start of every month.";
            default:
                return "Unknown periodicity.";
        }
    }
}
