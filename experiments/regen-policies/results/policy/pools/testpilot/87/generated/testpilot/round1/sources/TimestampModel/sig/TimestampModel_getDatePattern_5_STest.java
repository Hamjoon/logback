package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_getDatePattern_5_STest {

    @Test
    public void testGetDatePattern() {
        // Arrange: create a TimestampModel instance and set a known pattern
        TimestampModel model = new TimestampModel();
        String expectedPattern = "dd/MM/yyyy HH:mm:ss";
        model.setDatePattern(expectedPattern);

        // Act: retrieve the pattern via the getter
        String actualPattern = model.getDatePattern();

        // Assert: the getter should return the exact pattern that was set
        assertEquals("The date pattern returned by getDatePattern() should match the value set via setDatePattern()", 
                     expectedPattern, actualPattern);
    }
}
