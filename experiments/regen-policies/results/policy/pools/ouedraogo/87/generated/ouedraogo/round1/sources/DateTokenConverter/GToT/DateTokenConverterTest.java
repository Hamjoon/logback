package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    /*** Helper to create a DateTokenConverter with given option list ***/
    private DateTokenConverter<Object> createAndStart(List<String> options) {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        if (options != null) {
            converter.setOptionList(options);
        }
        converter.start();
        return converter;
    }

    /* ---------------------------------------------------------------------- */
    /*  start() – default configuration                                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStartWithDefaultPattern() {
        DateTokenConverter<Object> c = createAndStart(null);
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, c.getDatePattern());
        assertNull(c.getZoneId());
        assertTrue(c.isPrimary());
    }

    /* ---------------------------------------------------------------------- */
    /*  start() – custom pattern and explicit zoneId                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStartWithCustomPatternAndZone() {
        List<String> opts = new ArrayList<>();
        opts.add("yyyy-MM-dd_HH-mm-ss");
        opts.add("UTC");                     // zone id
        DateTokenConverter<Object> c = createAndStart(opts);

        assertEquals("yyyy-MM-dd_HH-mm-ss", c.getDatePattern());
        assertEquals(ZoneId.of("UTC"), c.getZoneId());
        assertTrue(c.isPrimary());
    }

    /* ---------------------------------------------------------------------- */
    /*  start() – auxiliary token makes converter non‑primary                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStartWithAuxiliaryToken() {
        List<String> opts = new ArrayList<>();
        opts.add("yyyy-MM-dd");
        opts.add("AUX");                     // auxiliary token
        DateTokenConverter<Object> c = createAndStart(opts);

        assertFalse(c.isPrimary());
    }

    /* ---------------------------------------------------------------------- */
    /*  start() – invalid zone id must propagate DateTimeException               */
    /* ---------------------------------------------------------------------- */
    @Test(expected = java.time.DateTimeException.class)
    public void testStartWithInvalidZoneThrowsException() {
        List<String> opts = new ArrayList<>();
        opts.add("yyyy-MM-dd");
        opts.add("Invalid/Zone");
        createAndStart(opts);               // should throw
    }

    /* ---------------------------------------------------------------------- */
    /*  convert(Date) – formatted output matches java.time formatter            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvertDate() {
        List<String> opts = new ArrayList<>();
        opts.add("yyyy/MM/dd HH:mm:ss");
        opts.add("America/New_York");
        DateTokenConverter<Object> c = createAndStart(opts);

        // fixed instant for reproducibility
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        Date date = Date.from(instant);

        String result = c.convert(date);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")
                .withZone(ZoneId.of("America/New_York"));
        String expected = fmt.format(instant);
        assertEquals(expected, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  convert(Instant) – formatted output matches java.time formatter          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvertInstant() {
        List<String> opts = new ArrayList<>();
        opts.add("dd-MM-yyyy HH:mm");
        opts.add("Europe/Paris");
        DateTokenConverter<Object> c = createAndStart(opts);

        Instant instant = Instant.parse("2022-12-01T08:15:30Z");
        String result = c.convert(instant);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
                .withZone(ZoneId.of("Europe/Paris"));
        String expected = fmt.format(instant);
        assertEquals(expected, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  convert(Object) – null argument → IllegalArgumentException                */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testConvertNullObjectThrows() {
        DateTokenConverter<Object> c = createAndStart(null);
        c.convert((Object) null);
    }

    /* ---------------------------------------------------------------------- */
    /*  convert(Object) – unsupported type → IllegalArgumentException            */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testConvertUnsupportedObjectThrows() {
        DateTokenConverter<Object> c = createAndStart(null);
        c.convert(new Object());            // not Date nor Instant
    }

    /* ---------------------------------------------------------------------- */
    /*  isApplicable – true for Date and Instant, false otherwise               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsApplicable() {
        DateTokenConverter<Object> c = createAndStart(null);
        assertTrue(c.isApplicable(new Date()));
        assertTrue(c.isApplicable(Instant.now()));
        assertFalse(c.isApplicable("some string"));
        assertFalse(c.isApplicable(123));
    }

    /* ---------------------------------------------------------------------- */
    /*  toRegex – returns a non‑null regex that contains digit placeholders      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToRegex() {
        List<String> opts = new ArrayList<>();
        opts.add("yyyyMMdd-HH");
        DateTokenConverter<Object> c = createAndStart(opts);
        String regex = c.toRegex();
        assertNotNull(regex);
        // The regex for a year-month-day hour pattern must contain at least four digits
        assertThat(regex, Matchers.matchesPattern(".*\\d{4}.*"));
    }

    /* ---------------------------------------------------------------------- */
    /*  getDatePattern / getZoneId – verify getters reflect start configuration   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetters() {
        List<String> opts = new ArrayList<>();
        opts.add("MM-dd-yyyy");
        opts.add("Asia/Tokyo");
        DateTokenConverter<Object> c = createAndStart(opts);

        assertEquals("MM-dd-yyyy", c.getDatePattern());
        assertEquals(ZoneId.of("Asia/Tokyo"), c.getZoneId());
    }

    /* ---------------------------------------------------------------------- */
    /*  convert(Date) – passing null Date should result in NullPointerException */
    /* ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConvertNullDateNPE() {
        DateTokenConverter<Object> c = createAndStart(null);
        c.convert((Date) null);
    }
}
