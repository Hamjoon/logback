package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RollingCalendar_printPeriodicity_4_SBTest {

    @Test
    public void testPrintPeriodicity() throws Exception {
        // Mock ContextAwareBase to capture the info messages
        ContextAwareBase cab = Mockito.mock(ContextAwareBase.class);

        // Create a RollingCalendar instance (the constructor does not matter for this test)
        RollingCalendar rc = new RollingCalendar();

        // Access the private/protected field that stores the periodicity type
        Field periodicityField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodicityField.setAccessible(true);

        // Helper to test a single periodicity value
        class Checker {
            void check(RollingCalendar.PeriodicityType type, String expectedMessage) throws Exception {
                periodicityField.set(rc, type);
                rc.printPeriodicity(cab);
                Mockito.verify(cab).addInfo(expectedMessage);
                Mockito.reset(cab);
            }
        }
        Checker checker = new Checker();

        // Verify each branch of the switch statement
        checker.check(RollingCalendar.PeriodicityType.TOP_OF_MILLISECOND,
                "Roll-over every millisecond.");
        checker.check(RollingCalendar.PeriodicityType.TOP_OF_SECOND,
                "Roll-over every second.");
        checker.check(RollingCalendar.PeriodicityType.TOP_OF_MINUTE,
                "Roll-over every minute.");
        checker.check(RollingCalendar.PeriodicityType.TOP_OF_HOUR,
                "Roll-over at the top of every hour.");
        checker.check(RollingCalendar.PeriodicityType.HALF_DAY,
                "Roll-over at midday and midnight.");
        checker.check(RollingCalendar.PeriodicityType.TOP_OF_DAY,
                "Roll-over at midnight.");
        checker.check(RollingCalendar.PeriodicityType.TOP_OF_WEEK,
                "Rollover at the start of week.");
        checker.check(RollingCalendar.PeriodicityType.TOP_OF_MONTH,
                "Rollover at start of every month.");

        // Finally, test the default (unknown) case by setting a null or an unexpected value.
        // Since the enum cannot be null, we use reflection to set an invalid value.
        periodicityField.set(rc, null);
        rc.printPeriodicity(cab);
        Mockito.verify(cab).addInfo("Unknown periodicity.");
    }
}
