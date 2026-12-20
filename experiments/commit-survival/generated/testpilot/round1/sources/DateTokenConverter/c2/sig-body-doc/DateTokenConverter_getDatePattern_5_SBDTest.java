package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class DateTokenConverter_getDatePattern_5_SBDTest {

    @Test
    public void testGetDatePattern() throws Exception {
        // Arrange: create the converter and inject a known date pattern via reflection
        DateTokenConverter converter = new DateTokenConverter();
        Field datePatternField = DateTokenConverter.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        String expectedPattern = "yyyy-MM-dd_HH";
        datePatternField.set(converter, expectedPattern);

        // Act: retrieve the pattern using the public getter
        String actualPattern = converter.getDatePattern();

        // Assert: the returned pattern matches the one we injected
        assertEquals("The getDatePattern() method should return the injected pattern",
                     expectedPattern, actualPattern);
    }
}
