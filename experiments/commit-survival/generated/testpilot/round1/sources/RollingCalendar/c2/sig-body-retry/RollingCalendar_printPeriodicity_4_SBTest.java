package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_printPeriodicity_4_SBTest {

    @Test
    public void testPrintPeriodicity() throws Exception {
        // Mock ContextAwareBase to capture the info messages
        ContextAwareBase cab = Mockito.mock(ContextAwareBase.class);

        // RollingCalendar does not have a no‑arg constructor.
        // Use the simplest available constructor (String pattern) – the pattern value is irrelevant for this test.
        RollingCalendar rc = new RollingCalendar("dummy-pattern");

        // Access the field that stores the periodicity type (its exact name may differ between Logback versions)
        Field periodicityField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodicityField.setAccessible(true);
        Class<?> enumClass = periodicityField.getType(); // the enum type used for periodicity

        // Helper to test a single periodicity value
        class Checker {
            void check(String enumConstantName, String expectedMessage) throws Exception {
                Object enumConstant = Enum.valueOf((Class<Enum>) enumClass, enumConstantName);
                periodicityField.set(rc, enumConstant);
                rc.printPeriodicity(cab);
                Mockito.verify(cab).addInfo(expectedMessage);
                Mockito.reset(cab);
            }
        }
        Checker checker = new Checker();

        // Verify each branch of the switch statement
        checker.check("TOP_OF_MILLISECOND", "Roll-over every millisecond.");
        checker.check("TOP_OF_SECOND", "Roll-over every second.");
        checker.check("TOP_OF_MINUTE", "Roll-over every minute.");
        checker.check("TOP_OF_HOUR", "Roll-over at the top of every hour.");
        checker.check("HALF_DAY", "Roll-over at midday and midnight.");
        checker.check("TOP_OF_DAY", "Roll-over at midnight.");
        checker.check("TOP_OF_WEEK", "Rollover at the start of week.");
        checker.check("TOP_OF_MONTH", "Rollover at start of every month.");

        // Finally, test the default (unknown) case by setting an invalid value (null)
        periodicityField.set(rc, null);
        rc.printPeriodicity(cab);
        Mockito.verify(cab).addInfo("Unknown periodicity.");
    }
}
