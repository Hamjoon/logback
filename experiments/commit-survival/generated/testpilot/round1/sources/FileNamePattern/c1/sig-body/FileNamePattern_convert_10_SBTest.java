package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class FileNamePattern_convert_10_SBTest {

    @Test
    public void testConvert() {
        // ----- 1. Literal pattern (no conversion needed) -----
        Context context = new ContextBase();
        FileNamePattern literalPattern = new FileNamePattern("static.log", context);
        // The object passed is irrelevant for a literal pattern.
        assertEquals("static.log", literalPattern.convert(new Object()));

        // ----- 2. Date pattern (uses %d conversion) -----
        // Pattern that formats a date as yyyy-MM-dd followed by ".log"
        FileNamePattern datePattern = new FileNamePattern("%d{yyyy-MM-dd}.log", context);

        // Build a deterministic date: 2020‑01‑15 00:00:00 UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        // Expected string after conversion
        String expected = "2020-01-15.log";

        // Verify that convert correctly applies the date converter
        assertEquals(expected, datePattern.convert(date));
    }
}
