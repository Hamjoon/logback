package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileNamePattern_getPrimaryDateTokenConverter_6_STest {

    @Test
    public void testGetPrimaryDateTokenConverter() {
        // Arrange – a pattern that contains a date token
        Context context = new ContextBase();
        FileNamePattern patternWithDate = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);

        // Act – obtain the primary date token converter
        Converter<Object> primary = patternWithDate.getPrimaryDateTokenConverter();

        // Assert – the converter must be present and must hold the expected date pattern
        assertNotNull("Primary date token converter should not be null when pattern contains %d", primary);
        try {
            Field datePatternField = primary.getClass().getDeclaredField("datePattern");
            datePatternField.setAccessible(true);
            String actualDatePattern = (String) datePatternField.get(primary);
            assertEquals("yyyy-MM-dd", actualDatePattern);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect datePattern field of the converter: " + e);
        }

        // Arrange – a pattern that does NOT contain a date token
        FileNamePattern patternWithoutDate = new FileNamePattern("log-%i.log", context);

        // Act & Assert – the method should return null
        assertNull("Primary date token converter should be null when pattern lacks %d",
                patternWithoutDate.getPrimaryDateTokenConverter());
    }
}
