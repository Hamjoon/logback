package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.assertTrue;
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
        // Arrange: create a RollingCalendar with a daily pattern.
        // The constructor that accepts a pattern, a TimeZone and a Locale is the
        // one provided by the current Logback version.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd",
                                                TimeZone.getDefault(),
                                                Locale.getDefault());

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
