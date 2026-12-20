package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setDatePattern_6_STest {

    @Test
    public void testSetDatePattern() {
        // Arrange: create a fresh TimestampModel instance
        TimestampModel model = new TimestampModel();

        // Act: set a specific date pattern
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        model.setDatePattern(expectedPattern);

        // Assert: the model should return the same pattern via its getter
        // (TimestampModel provides a getDatePattern() accessor in the Logback source)
        assertEquals("The date pattern should be stored and returned unchanged",
                     expectedPattern, model.getDatePattern());
    }
}
