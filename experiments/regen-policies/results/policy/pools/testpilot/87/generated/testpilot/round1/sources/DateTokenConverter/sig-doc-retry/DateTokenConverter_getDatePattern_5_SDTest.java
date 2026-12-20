package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_SDTest {

    @Test
    public void testGetDatePattern() {
        // Arrange: create a DateTokenConverter with a custom pattern
        DateTokenConverter converter = new DateTokenConverter();
        String customPattern = "yyyy-MM-dd_HH-mm-ss";
        converter.setOptionList(Collections.singletonList(customPattern));

        // Act: start the converter (initialises internal state) and retrieve the pattern
        converter.start();
        String retrievedPattern = converter.getDatePattern();

        // Assert: the retrieved pattern must match the custom pattern we supplied
        assertEquals(
                "The DateTokenConverter should return the pattern supplied via options",
                customPattern,
                retrievedPattern);

        // Additional sanity check: when no pattern is supplied, the default pattern
        // (defined in CoreConstants) should be used.
        DateTokenConverter defaultConverter = new DateTokenConverter();
        defaultConverter.start(); // no options set
        String defaultPattern = defaultConverter.getDatePattern();

        // In the current Logback version the default pattern is CoreConstants.DATE_PATTERN
        // (i.e., \"yyyy-MM-dd\"). Adjust the expectation accordingly.
        assertEquals(
                "When no pattern is provided, the default DATE pattern should be used",
                CoreConstants.DATE_PATTERN,
                defaultPattern);
    }
}
