package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RollingCalendar_printPeriodicity_4_STest {

    @Test
    public void testPrintPeriodicity() {
        // Arrange: create a mock ContextAwareBase to capture log messages
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Create a RollingCalendar and configure it with a daily pattern.
        // The pattern "'.'yyyy-MM-dd" should resolve to TOP_OF_DAY periodicity.
        RollingCalendar rc = new RollingCalendar();
        rc.setDatePattern("'.'yyyy-MM-dd");

        // Act: invoke the method under test
        rc.printPeriodicity(mockCab);

        // Assert: verify that addInfo was called exactly once with a message that mentions "day"
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mockCab, Mockito.times(1)).addInfo(captor.capture());
        String loggedMessage = captor.getValue();

        // The exact wording may vary between Logback versions, so we check for key substrings.
        assertThat(loggedMessage, allOf(
                containsStringIgnoringCase("day"),
                containsString("Will roll over")
        ));

        // Ensure no other interactions with the mock
        Mockito.verifyNoMoreInteractions(mockCab);
    }
}
