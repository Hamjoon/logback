package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class RollingCalendar_printPeriodicity_4_SBTest {

    @Test
    public void testPrintPeriodicity() throws Exception {
        // Mock ContextAwareBase to capture the info messages
        ContextAwareBase cab = mock(ContextAwareBase.class);

        // Create a RollingCalendar instance (uses the default constructor)
        RollingCalendar rc = new RollingCalendar();

        // Access the private field that stores the periodicity type
        Field periodicityField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodicityField.setAccessible(true);

        // Iterate over all defined periodicity types and verify the printed message
        for (RollingCalendar.PeriodicityType type : RollingCalendar.PeriodicityType.values()) {
            // Set the periodicity type via reflection
            periodicityField.set(rc, type);

            // Reset the mock between iterations
            reset(cab);

            // Invoke the method under test
            rc.printPeriodicity(cab);

            // Capture the argument passed to addInfo
            ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
            verify(cab, times(1)).addInfo(captor.capture());
            String actualMessage = captor.getValue();

            // Determine the expected message for the current type
            String expectedMessage;
            switch (type) {
                case TOP_OF_MILLISECOND:
                    expectedMessage = "Roll-over every millisecond.";
                    break;
                case TOP_OF_SECOND:
                    expectedMessage = "Roll-over every second.";
                    break;
                case TOP_OF_MINUTE:
                    expectedMessage = "Roll-over every minute.";
                    break;
                case TOP_OF_HOUR:
                    expectedMessage = "Roll-over at the top of every hour.";
                    break;
                case HALF_DAY:
                    expectedMessage = "Roll-over at midday and midnight.";
                    break;
                case TOP_OF_DAY:
                    expectedMessage = "Roll-over at midnight.";
                    break;
                case TOP_OF_WEEK:
                    expectedMessage = "Rollover at the start of week.";
                    break;
                case TOP_OF_MONTH:
                    expectedMessage = "Rollover at start of every month.";
                    break;
                default:
                    expectedMessage = "Unknown periodicity.";
            }

            // Assert that the printed message matches the expectation
            assertEquals("Unexpected message for periodicity type " + type, expectedMessage, actualMessage);
        }
    }
}
