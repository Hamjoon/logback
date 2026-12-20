package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Collections;
import java.util.Date;

/**
 * Tests for {@link DateTokenConverter#convert(Object)}.
 */
public class DateTokenConverter_convert_4_SBTest {

    @Test
    public void testConvert() {
        // -----------------------------------------------------------------
        // 1. Null argument should throw IllegalArgumentException with the
        //    expected message.
        // -----------------------------------------------------------------
        DateTokenConverter nullConverter = new DateTokenConverter();
        try {
            // Cast null to a specific type to avoid overload ambiguity
            nullConverter.convert((Date) null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }

        // -----------------------------------------------------------------
        // 2. Convert a java.util.Date using a known pattern.
        // -----------------------------------------------------------------
        DateTokenConverter dateConverter = new DateTokenConverter();
        // Use a simple, deterministic pattern.
        dateConverter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        dateConverter.start(); // initialise internal formatter
        Date epoch = new Date(0L); // 1970-01-01 UTC
        String formattedDate = dateConverter.convert(epoch);
        assertEquals("1970-01-01", formattedDate);

        // -----------------------------------------------------------------
        // 3. Convert a java.time.Instant using the same pattern.
        // -----------------------------------------------------------------
        Instant instantEpoch = Instant.ofEpochMilli(0L);
        String formattedInstant = dateConverter.convert(instantEpoch);
        assertEquals("1970-01-01", formattedInstant);

        // -----------------------------------------------------------------
        // 4. Passing an unsupported type should throw IllegalArgumentException
        //    with a message that contains the class name.
        // -----------------------------------------------------------------
        try {
            dateConverter.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot convert"));
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
        }
    }
}
