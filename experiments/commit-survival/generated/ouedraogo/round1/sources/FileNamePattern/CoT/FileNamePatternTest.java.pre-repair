package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class FileNamePatternTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementation of the {@link Context} interface.
     *  Only the methods required for the tests are implemented; everything
     *  else returns harmless defaults (null, empty collections, etc.).
     *  --------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  1. Public API – method signatures (extracted for reference)
     *  --------------------------------------------------------------------- */
    // public FileNamePattern(String patternArg, Context contextArg)
    // public String toString()
    // public int hashCode()
    // public boolean equals(Object obj)
    // public DateTokenConverter<Object> getPrimaryDateTokenConverter()
    // public IntegerTokenConverter getIntegerTokenConverter()
    // public boolean hasIntegerTokenCOnverter()
    // public String convertMultipleArguments(Object... objectList)
    // public String convert(Object o)
    // public String convertInt(int i)
    // public void setPattern(String pattern)
    // public String getPattern()
    // public String toRegexForFixedDate(Date date)
    // public String toRegexForFixedDate(Instant instant)
    // public String toRegex()

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testPatternIsTrimmedAndStored() {
        Context ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern("  logs/app-%d{yyyy-MM-dd}.log  ", ctx);
        assertEquals("logs/app-%d{yyyy-MM-dd}.log", fnp.getPattern());
    }

    @Test
    public void testToStringReturnsOriginalPattern() {
        Context ctx = new SimpleContext();
        String pattern = "archive-%i.zip";
        FileNamePattern fnp = new FileNamePattern(pattern, ctx);
        assertEquals(pattern, fnp.toString());
    }

    @Test
    public void testEqualsAndHashCode() {
        Context ctx = new SimpleContext();
        FileNamePattern a = new FileNamePattern("file-%d{yyyy}.txt", ctx);
        FileNamePattern b = new FileNamePattern("file-%d{yyyy}.txt", ctx);
        FileNamePattern c = new FileNamePattern("file-%i.log", ctx);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertNotEquals(a.hashCode(), c.hashCode());

        // equality with null and different class
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testGetPrimaryDateTokenConverter() {
        Context ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull("Primary DateTokenConverter should be present", dtc);
        assertTrue("Converter must be marked as primary", dtc.isPrimary());
    }

    @Test
    public void testGetIntegerTokenConverter() {
        Context ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern("log-%i.txt", ctx);
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNotNull("IntegerTokenConverter should be present", itc);
    }

    @Test
    public void testHasIntegerTokenConverter() {
        Context ctx = new SimpleContext();
        FileNamePattern withInt = new FileNamePattern("file-%i.log", ctx);
        FileNamePattern withoutInt = new FileNamePattern("file-%d{yyyy}.log", ctx);

        assertTrue(withInt.hasIntegerTokenCOnverter());
        assertFalse(withoutInt.hasIntegerTokenCOnverter());
    }

    @Test
    public void testConvertIntUsesIntegerToken() {
        Context ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern("backup-%i.zip", ctx);
        String result = fnp.convertInt(7);
        assertEquals("backup-7.zip", result);
    }

    @Test
    public void testConvertMultipleArgumentsWithMixedTypes() {
        Context ctx = new SimpleContext();
        // pattern contains an integer token and a literal; both integers should be appended
        FileNamePattern fnp = new FileNamePattern("%i-%i.log", ctx);
        String result = fnp.convertMultipleArguments(3, 5, "ignored");
        // Expected order: first %i matches 3, second %i matches 5
        assertEquals("3-5.log", result);
    }

    @Test
    public void testToRegexContainsIntegerAndDateParts() {
        Context ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern("app-%d{yyyy-MM-dd}-%i.log", ctx);
        String regex = fnp.toRegex();

        // The regex should contain a literal part "app-" and a date regex (which includes digits and dashes)
        // and a numeric part for the integer token.
        assertTrue("Regex must contain literal prefix", regex.startsWith("app-"));
        assertTrue("Regex must contain integer token placeholder", regex.contains("\\d+"));
        // The date token's regex is produced by DateTokenConverter.toRegex(); we simply check that a dash
        // appears after the date part (i.e., two dash characters in the pattern)
        assertTrue("Regex must contain date part (dash)", regex.contains("-\\d+"));
    }

    @Test
    public void testToRegexForFixedDateWithDate() {
        Context ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyyMMdd}.txt", ctx);
        Date fixed = Date.from(Instant.parse("2023-04-01T00:00:00Z"));
        String regex = fnp.toRegexForFixedDate(fixed);
        // The date part should be replaced with the concrete formatted date "20230401"
        assertEquals("log-20230401.txt", regex);
    }

    @Test
    public void testToRegexForFixedDateWithInstant() {
        Context ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);
        Instant instant = Instant.parse("2022-12-31T15:30:45Z");
        String regex = fnp.toRegexForFixedDate(instant);
        // Expect the date formatted according to the pattern
        assertEquals("log-2022-12-31.txt", regex);
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case & exception handling tests
     *  --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullPatternThrowsNPE() {
        // The implementation calls pattern.replace(...) inside parse(),
        // which will throw NPE when pattern is null.
        new FileNamePattern(null, new SimpleContext());
    }

    @Test
    public void testPatternWithRightParenthesisIsEscapedInternally() {
        Context ctx = new SimpleContext();
        // The right parenthesis must be escaped before the parser sees it.
        // If escaping fails, the parser would throw a ScanException.
        // Using a pattern that contains a literal ")" after a date token.
        FileNamePattern fnp = new FileNamePattern("file-%d{yyyy-MM-dd})-log.txt", ctx);
        // No exception means escaping succeeded; verify conversion of a known date.
        Date fixed = Date.from(Instant.parse("2021-01-01T00:00:00Z"));
        String result = fnp.toRegexForFixedDate(fixed);
        assertEquals("file-20210101)-log.txt", result);
    }

    @Test
    public void testSetPatternWithNullDoesNotChangeExistingPattern() {
        Context ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern("initial-%i.log", ctx);
        fnp.setPattern(null);
        assertEquals("initial-%i.log", fnp.getPattern());
    }

    @Test
    public void testConvertWithNullObjectWhenPatternHasOnlyLiteral() {
        Context ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern("static-name.log", ctx);
        String result = fnp.convert(null);
        assertEquals("static-name.log", result);
    }

    @Test
    public void testConvertMultipleArgumentsWhenNoMonoTypedConverterPresent() {
        Context ctx = new SimpleContext();
        // Pattern only contains a literal part – no MonoTypedConverter will be hit.
        FileNamePattern fnp = new FileNamePattern("fixed.txt", ctx);
        String result = fnp.convertMultipleArguments(1, "a", new Object());
        assertEquals("fixed.txt", result);
    }
}
