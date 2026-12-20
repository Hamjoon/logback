package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Date;
import java.time.Instant;

public class DateTokenConverter_convert_4_SBTest {

    @Test
    public void testConvert() {
        // Prepare a DateTokenConverter with a known pattern
        DateTokenConverter converter = new DateTokenConverter();
        converter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        converter.start();

        // 1. Convert a java.util.Date
        Date epochDate = new Date(0L); // 1970-01-01 UTC
        String dateResult = converter.convert(epochDate);
        assertEquals("1970-01-01", dateResult);

        // 2. Convert a java.time.Instant
        Instant epochInstant = Instant.ofEpochSecond(0L);
        String instantResult = converter.convert(epochInstant);
        assertEquals("1970-01-01", instantResult);

        // 3. Null argument should throw IllegalArgumentException with the exact message
        IllegalArgumentException nullEx = assertThrows(IllegalArgumentException.class,
                () -> converter.convert((Date) null)); // cast to disambiguate overloads
        assertEquals("Null argument forbidden", nullEx.getMessage());

        // 4. Unsupported type should throw IllegalArgumentException containing "Cannot convert"
        IllegalArgumentException otherEx = assertThrows(IllegalArgumentException.class,
                () -> converter.convert(new Object()));
        assertThat(otherEx.getMessage(), Matchers.containsString("Cannot convert"));
    }
}
