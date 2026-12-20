package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DateTokenConverter_convert_2_STest {

    @Test
    public void testConvert() {
        // Arrange: create a converter with a known pattern
        String pattern = "yyyy-MM-dd HH:mm:ss";
        DateTokenConverter converter = new DateTokenConverter();
        converter.setOptionList(Collections.singletonList(pattern));
        converter.start();

        // Act & Assert: conversion of a concrete date
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 GMT (default timezone may shift)
        String expected = new SimpleDateFormat(pattern).format(epoch);
        assertThat(converter.convert(epoch), is(expected));

        // Act & Assert: conversion of a null date should yield an empty string
        // Cast null to Date to disambiguate the overloaded convert methods
        assertThat(converter.convert((Date) null), is(CoreConstants.EMPTY_STRING));
    }
}
