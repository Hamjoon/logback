package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.util.Collections;
import java.util.Date;
import java.util.TimeZone;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DateTokenConverter_convert_4_STest {

    @Test
    public void testConvert() throws Exception {
        // Arrange: create a converter that uses a deterministic pattern and UTC time‑zone
        DateTokenConverter converter = new DateTokenConverter();
        // the option list is used by DateTokenConverter to pick the pattern
        converter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        converter.start();

        // Force the internal CachingDateFormatter to use UTC so the result is independent of the host TZ
        Field formatterField = DynamicConverter.class.getDeclaredField("cachingDateFormatter");
        formatterField.setAccessible(true);
        CachingDateFormatter formatter = (CachingDateFormatter) formatterField.get(converter);

        // CachingDateFormatter does not expose a public setTimeZone method, so set the field directly via reflection
        Field tzField = CachingDateFormatter.class.getDeclaredField("timeZone");
        tzField.setAccessible(true);
        tzField.set(formatter, TimeZone.getTimeZone("UTC"));

        // Act & Assert: null input should yield an empty string (cast null to Date to avoid overload ambiguity)
        assertEquals("", converter.convert((Date) null));

        // Act & Assert: a known epoch date should be formatted as 1970-01-01
        Date epoch = new Date(0L); // 1970‑01‑01 00:00:00 UTC
        String result = converter.convert(epoch);
        assertEquals("1970-01-01", result);
    }
}
