package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern.DateTokenConverter;
import org.junit.Test;

import static org.junit.Assert.*;

public class FileNamePattern_getPrimaryDateTokenConverter_6_SBTest {

    @Test
    public void testGetPrimaryDateTokenConverter() {
        // Arrange – a pattern that contains a date token (primary) and an index token
        Context context = new ContextBase();
        FileNamePattern patternWithDate = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);

        // Act
        DateTokenConverter<Object> primary = patternWithDate.getPrimaryDateTokenConverter();

        // Assert – the primary date token converter should be found and marked as primary
        assertNotNull("Primary DateTokenConverter should not be null", primary);
        assertTrue("The found DateTokenConverter must be primary", primary.isPrimary());

        // Arrange – a pattern that does NOT contain any date token
        FileNamePattern patternWithoutDate = new FileNamePattern("log-%i.log", context);

        // Act
        DateTokenConverter<Object> none = patternWithoutDate.getPrimaryDateTokenConverter();

        // Assert – no date token converter should be returned
        assertNull("Primary DateTokenConverter should be null when pattern has no date token", none);
    }
}
