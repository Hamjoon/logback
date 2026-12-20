package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_getDatePattern_5_SBTest {

    @Test
    public void testGetDatePattern() {
        // Create a fresh instance
        TimestampModel model = new TimestampModel();

        // By default the pattern should be null (no value configured)
        assertNull("Default datePattern should be null", model.getDatePattern());

        // Define a concrete pattern and set it via the public setter
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        model.setDatePattern(expectedPattern);

        // The getter must return exactly the value that was set
        assertEquals("Getter should return the pattern set via setter",
                     expectedPattern, model.getDatePattern());
    }
}
