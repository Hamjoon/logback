package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_getPeriodicityType_1_SBTest {

    @Test
    public void testGetPeriodicityType() {
        // A date pattern that contains only year, month and day should resolve to TOP_OF_DAY
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        Object actual = rc.getPeriodicityType();   // avoid direct reference to the (possibly non‑public) enum type
        assertNotNull("Periodicity type should not be null", actual);
        assertEquals("TOP_OF_DAY", actual.toString());
    }
}
