package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link FileNamePattern#getPrimaryDateTokenConverter()}.
 * The test verifies that a pattern containing a date token returns a non‑null
 * {@code DateTokenConverter} and that a pattern without a date token returns {@code null}.
 */
public class FileNamePattern_getPrimaryDateTokenConverter_6_STest {

    @Test
    public void testGetPrimaryDateTokenConverter() throws Exception {
        // -------------------------------------------------
        // 1. Pattern that contains a date token – expect a converter
        // -------------------------------------------------
        Context ctxWithDate = new ContextBase();
        FileNamePattern patternWithDate = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", ctxWithDate);
        Converter<?> primaryConverter = patternWithDate.getPrimaryDateTokenConverter();

        // The primary converter must be present and be the DateTokenConverter implementation
        assertNotNull("Primary date token converter should not be null for a pattern with %d", primaryConverter);
        // The concrete class is a private static inner class of FileNamePattern named DateTokenConverter
        assertThat("Converter class name should end with DateTokenConverter",
                primaryConverter.getClass().getSimpleName(),
                Matchers.equalTo("DateTokenConverter"));

        // -------------------------------------------------
        // 2. Pattern that does NOT contain a date token – expect null
        // -------------------------------------------------
        Context ctxWithoutDate = new ContextBase();
        FileNamePattern patternWithoutDate = new FileNamePattern("log-%i.txt", ctxWithoutDate);
        Converter<?> noDateConverter = patternWithoutDate.getPrimaryDateTokenConverter();

        assertNull("Primary date token converter should be null when pattern lacks %d", noDateConverter);
    }
}
