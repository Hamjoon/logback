package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link RollingCalendar#printPeriodicity(ContextAwareBase)}.
 * The test verifies that the method logs a message that correctly reflects the
 * periodicity that was previously computed from a date pattern.
 */
public class RollingCalendar_printPeriodicity_4_STest {

    @Test
    public void testPrintPeriodicity() {
        // Arrange: create a RollingCalendar and compute a daily periodicity
        RollingCalendar rc = new RollingCalendar();
        int computed = rc.computeCheckPeriod("yyyy-MM-dd"); // daily pattern
        // The expected constant for daily roll‑over is TOP_OF_DAY (value 3)
        assertEquals(RollingCalendar.TOP_OF_DAY, computed);

        // Mock a ContextAwareBase to capture the log message
        ContextAwareBase cab = Mockito.mock(ContextAwareBase.class);

        // Act: invoke the method under test
        rc.printPeriodicity(cab);

        // Assert: verify that addInfo was called with a message that mentions "daily"
        verify(cab).addInfo(argThat(new ArgumentMatcher<String>() {
            @Override
            public boolean matches(String msg) {
                return msg != null && msg.toLowerCase().contains("daily");
            }

            @Override
            public String toString() {
                return "a message containing the word \"daily\" (case‑insensitive)";
            }
        }));
    }
}
