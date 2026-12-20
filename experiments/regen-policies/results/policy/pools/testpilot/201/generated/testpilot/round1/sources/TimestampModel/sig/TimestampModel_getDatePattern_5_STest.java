package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_getDatePattern_5_STest {

    @Test
    public void testGetDatePattern() {
        // Arrange: create a TimestampModel and define a custom date pattern
        TimestampModel timestampModel = new TimestampModel();
        String expectedPattern = "dd/MMM/yyyy:HH:mm:ss Z";

        // Act: set the custom pattern and retrieve it via the getter
        timestampModel.setDatePattern(expectedPattern);
        String actualPattern = timestampModel.getDatePattern();

        // Assert: the getter should return the pattern that was set
        assertEquals("The date pattern returned by getDatePattern() should match the one set via setDatePattern()", 
                     expectedPattern, actualPattern);
    }
}
