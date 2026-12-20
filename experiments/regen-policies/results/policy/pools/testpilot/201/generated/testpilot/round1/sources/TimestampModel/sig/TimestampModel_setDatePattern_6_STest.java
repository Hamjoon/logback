package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setDatePattern_6_STest {

    @Test
    public void testSetDatePattern() {
        TimestampModel model = new TimestampModel();

        // initially no pattern is set
        assertNull("Date pattern should be null before any call to setDatePattern", model.getDatePattern());

        // set a typical pattern and verify
        String pattern1 = "yyyy-MM-dd HH:mm:ss,SSS";
        model.setDatePattern(pattern1);
        assertEquals("Date pattern should be stored correctly", pattern1, model.getDatePattern());

        // change to a different pattern and verify
        String pattern2 = "dd/MMM/yyyy:HH:mm:ss Z";
        model.setDatePattern(pattern2);
        assertEquals("Date pattern should be updated correctly", pattern2, model.getDatePattern());

        // set to null and verify that the pattern is cleared
        model.setDatePattern(null);
        assertNull("Date pattern should be null after setting null", model.getDatePattern());
    }
}
