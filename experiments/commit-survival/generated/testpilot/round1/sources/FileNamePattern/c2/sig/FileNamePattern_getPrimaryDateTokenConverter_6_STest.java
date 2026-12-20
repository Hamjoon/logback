package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileNamePattern_getPrimaryDateTokenConverter_6_STest {

    @Test
    public void testGetPrimaryDateTokenConverter() throws Exception {
        // Context required by FileNamePattern
        ContextBase context = new ContextBase();

        // 1. Pattern that contains a date token – we expect a non‑null converter
        FileNamePattern patternWithDate = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);
        FileNamePattern.DateTokenConverter dateConverter = patternWithDate.getPrimaryDateTokenConverter();

        assertNotNull("Primary date token converter should be present", dateConverter);

        // Verify that the internal date pattern matches the one we supplied.
        // The field is private, so we reach it via reflection.
        Field datePatternField = dateConverter.getClass().getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        String actualDatePattern = (String) datePatternField.get(dateConverter);
        assertEquals("yyyy-MM-dd", actualDatePattern);

        // 2. Pattern that does NOT contain a date token – we expect null
        FileNamePattern patternWithoutDate = new FileNamePattern("log-%i.log", context);
        assertNull("Primary date token converter should be null when no date token is present",
                patternWithoutDate.getPrimaryDateTokenConverter());
    }
}
