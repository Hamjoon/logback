package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class RollingCalendar_printPeriodicity_4_STest {

    @Test
    public void testPrintPeriodicity() {
        // Arrange: create a mock ContextAwareBase to capture log messages
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Create a RollingCalendar and configure it with a daily date pattern.
        // The pattern "yyyy-MM-dd" should resolve to a TOP_OF_DAY periodicity.
        RollingCalendar rc = new RollingCalendar();
        rc.setDatePattern("yyyy-MM-dd");

        // Act: invoke the method under test
        rc.printPeriodicity(mockCab);

        // Assert: verify that an informational message containing the expected
        // wording was sent to the ContextAwareBase. The exact wording of the
        // periodicity (e.g., TOP_OF_DAY) is implementation‑specific, so we only
        // assert that the message mentions the phrase "Will use periodical rolling".
        Mockito.verify(mockCab).addInfo(Mockito.argThat(
                msg -> msg != null && msg.contains("Will use periodical rolling")
        ));
    }
}
