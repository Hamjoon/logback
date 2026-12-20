package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DateTokenConverter_getDatePattern_5_SBTest {

    @Test
    public void testGetDatePattern() throws Exception {
        // Arrange: create a DateTokenConverter and inject a known pattern via reflection
        DateTokenConverter converter = new DateTokenConverter();
        Field datePatternField = DateTokenConverter.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        String expectedPattern = "yyyy/MM/dd HH:mm:ss";
        datePatternField.set(converter, expectedPattern);

        // Act: retrieve the pattern using the public getter
        String actualPattern = converter.getDatePattern();

        // Assert: the returned pattern matches the injected value
        assertEquals("The getter should return the pattern that was set internally",
                     expectedPattern, actualPattern);
    }
}
