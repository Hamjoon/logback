package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_getPrimaryDateTokenConverter_6_STest {

    @Test
    public void testGetPrimaryDateTokenConverter() {
        // Arrange: create a simple Context implementation
        Context context = new ContextBase();

        // 1) Pattern that contains a date token – we expect a non‑null converter
        String patternWithDate = "log-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePatternWithDate = new FileNamePattern(patternWithDate, context);

        // Act
        FileNamePattern.DateTokenConverter<Object> primaryConverter =
                fileNamePatternWithDate.getPrimaryDateTokenConverter();

        // Assert
        assertNotNull("Primary DateTokenConverter should not be null when pattern contains %d", primaryConverter);
        // The DateTokenConverter exposes the effective date pattern via getEffectiveDatePattern()
        assertEquals("yyyy-MM-dd", primaryConverter.getEffectiveDatePattern());

        // 2) Pattern that does NOT contain a date token – we expect null
        String patternWithoutDate = "log-%i.log";
        FileNamePattern fileNamePatternWithoutDate = new FileNamePattern(patternWithoutDate, context);

        // Act
        FileNamePattern.DateTokenConverter<Object> noConverter =
                fileNamePatternWithoutDate.getPrimaryDateTokenConverter();

        // Assert
        assertNull("Primary DateTokenConverter should be null when pattern lacks %d", noConverter);
    }
}
