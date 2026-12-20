package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link DateTokenConverter#getDatePattern()}.
 *
 * The test sets the private {@code datePattern} field via reflection and
 * verifies that the public accessor returns the exact value that was set.
 */
public class DateTokenConverter_getDatePattern_5_SBTest {

    @Test
    public void testGetDatePattern() throws Exception {
        // Arrange: create a fresh instance
        DateTokenConverter converter = new DateTokenConverter();

        // Use reflection to inject a known pattern into the private field
        String expectedPattern = "yyyy-MM-dd_HH-mm-ss";
        Field datePatternField = DateTokenConverter.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        datePatternField.set(converter, expectedPattern);

        // Act: retrieve the pattern via the public getter
        String actualPattern = converter.getDatePattern();

        // Assert: the getter must return the exact value we injected
        assertEquals("The date pattern returned by getDatePattern() should match the injected value",
                     expectedPattern, actualPattern);
    }
}
