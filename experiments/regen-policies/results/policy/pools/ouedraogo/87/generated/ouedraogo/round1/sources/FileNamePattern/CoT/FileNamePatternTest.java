package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class FileNamePatternTest {

    /** ----------------------------------------------------------------------
     *  Minimal stub implementation of the Context interface required by
     *  FileNamePattern.  All methods return harmless defaults.
     *  ---------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private final Context ctx = new SimpleContext();

    /** ----------------------------------------------------------------------
     *  1.  Public API extraction (for documentation)
     *  ---------------------------------------------------------------------- */
    // Constructor
    // public FileNamePattern(String patternArg, Context contextArg)

    // Core behaviour
    // public String toString()
    // public int hashCode()
    // public boolean equals(Object obj)

    // Token accessors
    // public DateTokenConverter<Object> getPrimaryDateTokenConverter()
    // public IntegerTokenConverter getIntegerTokenConverter()
    // public boolean hasIntegerTokenCOnverter()

    // Conversion helpers
    // public String convertMultipleArguments(Object... objectList)
    // public String convert(Object o)
    // public String convertInt(int i)

    // Pattern handling
    // public void setPattern(String pattern)
    // public String getPattern()

    // Regex generation
    // public String toRegexForFixedDate(Date date)
    // public String toRegexForFixedDate(Instant instant)
    // public String toRegex()


    /** ----------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  ---------------------------------------------------------------------- */

    @Test
    public void testPatternIsTrimmed() {
        FileNamePattern f = new FileNamePattern("   mylog.txt   ", ctx);
        assertEquals("mylog.txt", f.getPattern());
    }

    @Test
    public void testLiteralConversion() {
        FileNamePattern f = new FileNamePattern("log.txt", ctx);
        assertEquals("log.txt", f.convert(null));
        assertEquals("log.txt", f.convertMultipleArguments("ignored"));
        assertEquals("log.txt", f.toString());
    }

    @Test
    public void testIntegerTokenConversion() {
        FileNamePattern f = new FileNamePattern("%i.log", ctx);
        assertTrue(f.hasIntegerTokenCOnverter());
        assertNotNull(f.getIntegerTokenConverter());

        assertEquals("5.log", f.convertInt(5));
        assertEquals("5.log", f.convert(5));

        // convertMultipleArguments should concatenate applicable integers
        assertEquals("3-7.log", f.convertMultipleArguments(3, "foo", 7));
    }

    @Test
    public void testDateTokenConversion() {
        // pattern with a fixed date format (epoch 0 -> 1970-01-01)
        FileNamePattern f = new FileNamePattern("%d{yyyy-MM-dd}.log", ctx);
        Date epoch = new Date(0L);
        assertEquals("1970-01-01.log", f.convert(epoch));

        // primary date token should be returned
        assertNotNull(f.getPrimaryDateTokenConverter());
    }

    @Test
    public void testToRegexContainsIntegerPlaceholder() {
        FileNamePattern f = new FileNamePattern("%i.log", ctx);
        String regex = f.toRegex();
        // Integer token is rendered as \d+
        assertTrue(regex.contains("\\d+"));
        assertTrue(regex.endsWith(".log"));
    }

    @Test
    public void testToRegexForFixedDateMixingTokens() {
        FileNamePattern f = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", ctx);
        Date epoch = new Date(0L);
        String regex = f.toRegexForFixedDate(epoch);
        // date part should be resolved, integer part becomes a capturing group
        assertTrue(regex.startsWith("1970-01-01"));
        assertTrue(regex.contains("(\\d+)"));
        assertTrue(regex.endsWith(".log"));
    }

    @Test
    public void testEqualsAndHashCode() {
        FileNamePattern f1 = new FileNamePattern("samePattern.log", ctx);
        FileNamePattern f2 = new FileNamePattern("samePattern.log", ctx);
        FileNamePattern f3 = new FileNamePattern("differentPattern.log", ctx);

        assertEquals(f1, f2);
        assertEquals(f1.hashCode(), f2.hashCode());

        assertNotEquals(f1, f3);
        assertNotEquals(f1.hashCode(), f3.hashCode());
    }

    /** ----------------------------------------------------------------------
     *  3.  Edge‑case / exception tests
     *  ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testNullPatternThrowsNPE() {
        // setPattern receives null, leaving the internal pattern null.
        // parse() will then call escapeRightParantesis which dereferences the
        // null field, leading to NPE.
        new FileNamePattern(null, ctx);
    }

    @Test
    public void testPatternWithRightParenthesisIsEscapedInternally() {
        // The internal escaping should not affect the public representation.
        FileNamePattern f = new FileNamePattern("file)name.log", ctx);
        assertEquals("file)name.log", f.getPattern());

        // The conversion result must contain the literal ')'
        assertEquals("file)name.log", f.convert(null));
    }

    @Test
    public void testConvertMultipleArgumentsIgnoresNonApplicableObjects() {
        FileNamePattern f = new FileNamePattern("%i-%i.log", ctx);
        // Only integers are applicable for the IntegerTokenConverter
        assertEquals("10-20.log", f.convertMultipleArguments(10, "skip", 20, new Date()));
    }

    @Test
    public void testHasIntegerTokenCOnverterWhenAbsent() {
        FileNamePattern f = new FileNamePattern("plain.txt", ctx);
        assertFalse(f.hasIntegerTokenCOnverter());
        assertNull(f.getIntegerTokenConverter());
    }

    @Test
    public void testPrimaryDateTokenIsNullWhenAbsent() {
        FileNamePattern f = new FileNamePattern("plain.txt", ctx);
        assertNull(f.getPrimaryDateTokenConverter());
    }

    @Test
    public void testToRegexForFixedInstant() {
        FileNamePattern f = new FileNamePattern("%d{yyyy-MM-dd}.log", ctx);
        Instant instant = Instant.ofEpochSecond(0L);
        String regex = f.toRegexForFixedDate(instant);
        // The date part should be resolved to the epoch day
        assertTrue(regex.startsWith("1970-01-01"));
        assertTrue(regex.endsWith(".log"));
    }
}
