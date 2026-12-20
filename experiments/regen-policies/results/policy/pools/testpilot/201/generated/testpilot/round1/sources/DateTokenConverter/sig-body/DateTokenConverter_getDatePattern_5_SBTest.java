package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link DateTokenConverter#getDatePattern()}.
 */
public class DateTokenConverter_getDatePattern_5_SBTest {

    @Test
    public void testGetDatePattern() {
        // Create a fresh instance – no pattern should be set yet.
        DateTokenConverter converter = new DateTokenConverter();
        assertNull("Date pattern should be null before any options are supplied",
                converter.getDatePattern());

        // Supply a single date pattern option and start the converter.
        List<String> options = Collections.singletonList("yyyy-MM-dd");
        converter.setOptionList(options);
        converter.start();

        // After start() the internal datePattern field must reflect the supplied option.
        assertEquals("Date pattern should match the option supplied via setOptionList",
                "yyyy-MM-dd", converter.getDatePattern());

        // Verify that a second call to start() does not change the pattern.
        converter.start();
        assertEquals("Date pattern must remain unchanged after a subsequent start()",
                "yyyy-MM-dd", converter.getDatePattern());
    }
}
