package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.time.Instant;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;

public class DateTokenConverter_convert_4_SBTest {

    @Test
    public void testConvert() {
        // -----------------------------------------------------------------
        // Prepare a DateTokenConverter with a known pattern so that the
        // expected output is deterministic.
        // -----------------------------------------------------------------
        DateTokenConverter converter = new DateTokenConverter();
        // The pattern "yyyy-MM-dd" will be used for all conversions.
        converter.setOptionList(Arrays.asList("yyyy-MM-dd"));
        converter.start();

        // -----------------------------------------------------------------
        // 1. Normal conversion of a java.util.Date instance.
        // -----------------------------------------------------------------
        Calendar cal = new GregorianCalendar(2020, Calendar.JANUARY, 2, 3, 4, 5);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        String dateResult = converter.convert(date);
        assertEquals("2020-01-02", dateResult);

        // -----------------------------------------------------------------
        // 2. Normal conversion of a java.time.Instant instance.
        // -----------------------------------------------------------------
        Instant instant = date.toInstant();
        String instantResult = converter.convert(instant);
        assertEquals("2020-01-02", instantResult);

        // -----------------------------------------------------------------
        // 3. Passing a null argument must raise IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            // Cast to Date to disambiguate the overloaded convert methods.
            converter.convert((Date) null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }

        // -----------------------------------------------------------------
        // 4. Passing an unsupported type must raise IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            converter.convert("unsupported");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().startsWith("Cannot convert"));
        }
    }
}
