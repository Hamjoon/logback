package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link DateTokenConverter#convert(Object)}.
 * The test covers:
 * <ul>
 *   <li>conversion of {@link java.util.Date}</li>
 *   <li>conversion of {@link java.time.Instant}</li>
 *   <li>handling of {@code null} argument</li>
 *   <li>handling of unsupported argument types</li>
 * </ul>
 */
public class DateTokenConverter_convert_4_SBTest {

    @Test
    public void testConvert() {
        // -----------------------------------------------------------------
        // Prepare a DateTokenConverter with a known pattern so the output is
        // deterministic.
        // -----------------------------------------------------------------
        DateTokenConverter converter = new DateTokenConverter();
        // Use a simple pattern that is easy to verify.
        converter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        // Initialise the converter (creates the internal CachingDateFormatter).
        converter.start();

        // -----------------------------------------------------------------
        // 1. Convert a java.util.Date (epoch) – expect "1970-01-01".
        // -----------------------------------------------------------------
        Date epochDate = new Date(0L); // 1970-01-01T00:00:00Z
        String dateResult = converter.convert(epochDate);
        assertThat("Date conversion should follow the supplied pattern",
                dateResult, is("1970-01-01"));

        // -----------------------------------------------------------------
        // 2. Convert a java.time.Instant (epoch) – expect the same string.
        // -----------------------------------------------------------------
        Instant epochInstant = Instant.ofEpochSecond(0L);
        String instantResult = converter.convert(epochInstant);
        assertThat("Instant conversion should follow the supplied pattern",
                instantResult, is("1970-01-01"));

        // -----------------------------------------------------------------
        // 3. Passing null must throw IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            // Cast to Date to disambiguate the overloaded convert methods.
            converter.convert((Date) null);
            fail("convert(null) should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Null argument forbidden"));
        }

        // -----------------------------------------------------------------
        // 4. Passing an unsupported type (e.g., String) must also throw.
        // -----------------------------------------------------------------
        try {
            converter.convert("not-a-date");
            fail("convert(String) should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert"));
            assertThat(e.getMessage(), containsString(String.class.getName()));
        }
    }
}
