package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class FormatInfo_setLeftPad_3_SBTest {

    @Test
    public void testSetLeftPad() throws Exception {
        // Arrange: create a fresh FormatInfo instance
        FormatInfo info = new FormatInfo();

        // Use reflection to access the private 'leftPad' field
        Field leftPadField = FormatInfo.class.getDeclaredField("leftPad");
        leftPadField.setAccessible(true);

        // Assert the default value (the actual default in Logback is true)
        assertEquals(Boolean.TRUE, leftPadField.get(info));

        // Act & Assert: set to true and verify
        info.setLeftPad(true);
        assertEquals(Boolean.TRUE, leftPadField.get(info));

        // Act & Assert: set back to false and verify
        info.setLeftPad(false);
        assertEquals(Boolean.FALSE, leftPadField.get(info));
    }
}
