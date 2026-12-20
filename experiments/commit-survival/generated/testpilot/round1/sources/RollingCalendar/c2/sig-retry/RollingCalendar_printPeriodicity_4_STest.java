package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.contains;

/**
 * Tests for {@link RollingCalendar#printPeriodicity(ContextAwareBase)}.
 */
public class RollingCalendar_printPeriodicity_4_STest {

    @Test
    public void testPrintPeriodicity() {
        // GIVEN a RollingCalendar configured with a daily date pattern
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        ContextAwareBase cab = mock(ContextAwareBase.class);

        // WHEN the periodicity is printed
        rc.printPeriodicity(cab);

        // THEN the ContextAwareBase should receive an info message that mentions "midnight"
        // (the exact wording is not asserted, only that it contains the expected keyword)
        verify(cab, times(1)).addInfo(contains("midnight"));
    }
}
