package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePatternTest {

    /**
     * Minimal {@link Context} implementation required for constructing
     * {@link FileNamePattern}. All methods are stubbed because the tests
     * only need a non‑null context instance.
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    private final Context simpleContext = new SimpleContext();

    /* ---------------------------------------------------------------------- */
    /*  1. Constructor & basic getters/setters                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndPatternTrimming() {
        FileNamePattern f = new FileNamePattern("  test-%d{yyyy-MM-dd}.log   ", simpleContext);
        // pattern should be trimmed
        assertEquals("test-%d{yyyy-MM-dd}.log", f.getPattern());
        // toString returns the (trimmed) pattern
        assertEquals("test-%d{yyyy-MM-dd}.log", f.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullPatternThrowsNPE() {
        // The implementation calls escapeRightParantesis on the pattern,
        // which will NPE if pattern is null.
        new FileNamePattern(null, simpleContext);
    }

    @Test
    public void testSetPatternNullDoesNotChangePattern() {
        FileNamePattern f = new FileNamePattern("foo.log", simpleContext);
        f.setPattern(null);
        assertEquals("foo.log", f.getPattern());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. equals() and hashCode()                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        FileNamePattern f1 = new FileNamePattern("same-pattern.log", simpleContext);
        FileNamePattern f2 = new FileNamePattern("same-pattern.log", simpleContext);
        FileNamePattern f3 = new FileNamePattern("different.log", simpleContext);

        assertTrue(f1.equals(f2));
        assertTrue(f2.equals(f1));
        assertEquals(f1.hashCode(), f2.hashCode());

        assertFalse(f1.equals(f3));
        assertFalse(f1.equals(null));
        assertFalse(f1.equals("a string"));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Primary date token converter                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetPrimaryDateTokenConverter() {
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}.log", simpleContext);
        DateTokenConverter<Object> dtc = f.getPrimaryDateTokenConverter();
        assertNotNull(dtc);
        // the converter should be marked as primary
        assertTrue(dtc.isPrimary());
    }

    @Test
    public void testGetPrimaryDateTokenConverterWhenAbsent() {
        FileNamePattern f = new FileNamePattern("log-%i.log", simpleContext);
        assertNull(f.getPrimaryDateTokenConverter());
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Integer token methods                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetIntegerTokenConverter() {
        FileNamePattern f = new FileNamePattern("log-%i.log", simpleContext);
        IntegerTokenConverter itc = f.getIntegerTokenConverter();
        assertNotNull(itc);
    }

    @Test
    public void testHasIntegerTokenConverter() {
        FileNamePattern fWith = new FileNamePattern("log-%i.log", simpleContext);
        FileNamePattern fWithout = new FileNamePattern("log-%d{yyyy-MM-dd}.log", simpleContext);
        assertTrue(fWith.hasIntegerTokenCOnverter());
        assertFalse(fWithout.hasIntegerTokenCOnverter());
    }

    /* ---------------------------------------------------------------------- */
    /*  5. Simple conversions                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertDateOnly() {
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}.log", simpleContext);
        Date epoch = new Date(0L); // 1970-01-01 UTC
        String result = f.convert(epoch);
        assertEquals("log-1970-01-01.log", result);
    }

    @Test
    public void testConvertIntOnly() {
        FileNamePattern f = new FileNamePattern("log-%i.log", simpleContext);
        String result = f.convertInt(42);
        assertEquals("log-42.log", result);
    }

    @Test
    public void testConvertMultipleArgumentsMixed() {
        FileNamePattern f = new FileNamePattern("%d{yyyy-MM-dd}_%i.log", simpleContext);
        Date epoch = new Date(0L);
        String result = f.convertMultipleArguments(epoch, 7);
        // order must be date then integer
        assertEquals("1970-01-01_7.log", result);
    }

    @Test
    public void testConvertMultipleArgumentsIgnoresNonApplicable() {
        FileNamePattern f = new FileNamePattern("%i.log", simpleContext);
        // Pass a String which is not applicable for IntegerTokenConverter
        String result = f.convertMultipleArguments("not-an-int", 3);
        assertEquals("3.log", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  6. Regex generation (fixed date)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToRegexForFixedDateWithDateToken() {
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}.log", simpleContext);
        Date epoch = new Date(0L);
        String regex = f.toRegexForFixedDate(epoch);
        assertEquals("log-1970-01-01.log", regex);
    }

    @Test
    public void testToRegexForFixedDateWithIntegerToken() {
        FileNamePattern f = new FileNamePattern("log-%i.log", simpleContext);
        Date any = new Date();
        String regex = f.toRegexForFixedDate(any);
        // integer token becomes a capturing group
        assertEquals("log-(\\d+).log", regex);
    }

    @Test
    public void testToRegexForFixedInstant() {
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}.log", simpleContext);
        Instant instant = Instant.ofEpochSecond(0L);
        String regex = f.toRegexForFixedDate(instant);
        assertEquals("log-1970-01-01.log", regex);
    }

    /* ---------------------------------------------------------------------- */
    /*  7. General regex (no fixed date)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToRegexDateAndInteger() {
        FileNamePattern f = new FileNamePattern("%d{yyyy-MM-dd}_%i.log", simpleContext);
        String regex = f.toRegex();
        // DateTokenConverter#toRegex yields a date‑specific regex; integer token yields \d+
        assertThat(regex, Matchers.matchesPattern("\\d{4}-\\d{2}-\\d{2}_\\\\d+\\.log"));
    }

    @Test
    public void testToRegexLiteralOnly() {
        FileNamePattern f = new FileNamePattern("static-name.log", simpleContext);
        assertEquals("static-name.log", f.toRegex());
    }

    /* ---------------------------------------------------------------------- */
    /*  8. Escape handling for right parenthesis                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPatternWithRightParenthesisIsPreserved() {
        FileNamePattern f = new FileNamePattern("file)name.log", simpleContext);
        // The stored pattern (and toString) must contain the original ')'
        assertEquals("file)name.log", f.getPattern());
        // Conversion should just return the literal as there are no converters
        assertEquals("file)name.log", f.convert(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  9. Edge case: empty pattern                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEmptyPattern() {
        FileNamePattern f = new FileNamePattern("", simpleContext);
        assertEquals("", f.getPattern());
        assertEquals("", f.convert(null));
        assertEquals("", f.toRegex());
    }
}
