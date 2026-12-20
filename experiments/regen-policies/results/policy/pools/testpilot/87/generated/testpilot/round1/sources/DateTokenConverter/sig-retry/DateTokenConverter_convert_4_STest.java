package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class DateTokenConverter_convert_4_STest {

    @Test
    public void testConvert() {
        // Arrange: create a DateTokenConverter that formats dates as "yyyy-MM-dd"
        DateTokenConverter converter = new DateTokenConverter();
        converter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        converter.start();

        // Act & Assert: conversion of a java.util.Date instance
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        String formattedFromDate = converter.convert(epoch);
        assertEquals("1970-01-01", formattedFromDate);

        // Act & Assert: conversion of a Long timestamp (Number)
        String formattedFromLong = converter.convert(0L);
        assertEquals("1970-01-01", formattedFromLong);

        // Act & Assert: conversion of a null value should yield an empty string
        // Cast null to Date to avoid ambiguity between convert(Date) and convert(Instant)
        String formattedFromNull = converter.convert((Date) null);
        assertEquals(CoreConstants.EMPTY_STRING, formattedFromNull);
    }
}
