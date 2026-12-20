package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Before;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileNamePattern}.
 *
 * <p>The tests are organised in the order requested by the task:
 * <ol>
 *   <li>list of public methods (see comments in the source)</li>
 *   <li>basic functional tests for each public method</li>
 *   <li>edge‑case / exception scenario tests</li>
 *   <li>merged test class ready for execution</li>
 * </ol>
 *
 * <p>A very small in‑memory {@link Context} implementation is provided
 * because the real Logback context is not available in the test classpath.
 * The implementation only satisfies the methods that are exercised by
 * {@code FileNamePattern}.
 */
public class FileNamePatternTest {

    /** Minimal {@link Context} implementation used only for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    private Context context;

    @Before
    public void setUp() {
        context = new SimpleContext();
    }

    // -----------------------------------------------------------------------
    // 1. List of public methods (extracted from FileNamePattern)
    // -----------------------------------------------------------------------
    //   String toString()
    //   int hashCode()
    //   boolean equals(Object obj)
    //   DateTokenConverter<Object> getPrimaryDateTokenConverter()
    //   IntegerTokenConverter getIntegerTokenConverter()
    //   boolean hasIntegerTokenCOnverter()
    //   String convertMultipleArguments(Object... objectList)
    //   String convert(Object o)
    //   String convertInt(int i)
    //   void setPattern(String pattern)
    //   String getPattern()
    //   String toRegexForFixedDate(Date date)
    //   String toRegexForFixedDate(Instant instant)
    //   String toRegex()
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    // 2. Basic functional tests for each public method
    // -----------------------------------------------------------------------

    @Test
    public void testToString_andPatternTrim() {
        FileNamePattern fnp = new FileNamePattern("  mylog.txt  ", context);
        // toString should return the trimmed pattern (trailing/leading spaces removed)
        assertEquals("mylog.txt", fnp.toString());
        // getPattern should also return the trimmed version
        assertEquals("mylog.txt", fnp.getPattern());
    }

    @Test
    public void testConvertLiteral() {
        FileNamePattern f = new FileNamePattern("static-name.log", context);
        assertEquals("static-name.log", f.convert(null));
        assertEquals("static-name.log", f.convertInt(123)); // integer conversion should not affect literals
    }

    @Test
    public void testConvertIntegerToken() {
        FileNamePattern f = new FileNamePattern("log-%i.txt", context);
        assertEquals("log-7.txt", f.convertInt(7));
        // also works via generic convert(Object)
        assertEquals("log-42.txt", f.convert(42));
    }

    @Test
    public void testConvertDateToken_WithDateObject() {
        // pattern with explicit date format
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern f = new FileNamePattern(pattern, context);

        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        assertEquals("log-2021-01-15.txt", f.convert(date));
    }

    @Test
    public void testConvertDateToken_WithInstant() {
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern f = new FileNamePattern(pattern, context);

        Instant instant = Instant.parse("2022-12-03T10:15:30Z");
        // The DateTokenConverter uses the system default zone when no zone is set.
        // To make the test deterministic we set the JVM default zone to UTC.
        ZoneId originalZone = ZoneId.systemDefault();
        try {
            // Force UTC for the duration of the test
            System.setProperty("user.timezone", "UTC");
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            assertEquals("log-2022-12-03.txt", f.convert(instant));
        } finally {
            // Restore original zone
            System.setProperty("user.timezone", originalZone.getId());
            TimeZone.setDefault(TimeZone.getTimeZone(originalZone));
        }
    }

    @Test
    public void testGetPrimaryDateTokenConverter() {
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        DateTokenConverter<Object> dtc = f.getPrimaryDateTokenConverter();
        assertNotNull("Primary DateTokenConverter should be present", dtc);
        assertTrue("Converter must be marked as primary", dtc.isPrimary());
    }

    @Test
    public void testGetIntegerTokenConverter() {
        FileNamePattern f = new FileNamePattern("log-%i.txt", context);
        IntegerTokenConverter itc = f.getIntegerTokenConverter();
        assertNotNull("IntegerTokenConverter should be present", itc);
    }

    @Test
    public void testHasIntegerTokenCOnverter() {
        FileNamePattern withInt = new FileNamePattern("file-%i.log", context);
        assertTrue(withInt.hasIntegerTokenCOnverter());

        FileNamePattern withoutInt = new FileNamePattern("file-%d{yyyy}.log", context);
        assertFalse(withoutInt.hasIntegerTokenCOnverter());
    }

    @Test
    public void testConvertMultipleArguments() {
        // pattern contains both date and integer tokens
        String pattern = "log-%d{yyyyMMdd}-%i.log";
        FileNamePattern f = new FileNamePattern(pattern, context);

        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.FEBRUARY, 29, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        // Provide both arguments; the method must pick the right converter for each.
        String result = f.convertMultipleArguments(date, 13);
        assertEquals("log-20200229-13.log", result);
    }

    @Test
    public void testToRegex() {
        // pattern with literal, date and integer tokens
        String pattern = "log-%d{yyyy-MM-dd}-%i.txt";
        FileNamePattern f = new FileNamePattern(pattern, context);
        String regex = f.toRegex();

        // Expected regex: literal "log-" + date regex (depends on DateTokenConverter) + "-" + integer regex + ".txt"
        // DateTokenConverter.toRegex() returns a regex matching the date format, e.g. \d{4}-\d{2}-\d{2}
        assertTrue("Regex should start with literal", regex.startsWith("log-"));
        assertTrue("Regex should contain integer part", regex.contains("\\d+"));
        assertTrue("Regex should end with .txt", regex.endsWith(".txt"));
    }

    @Test
    public void testToRegexForFixedDate_WithDate() {
        String pattern = "log-%d{yyyy-MM-dd}-%i.log";
        FileNamePattern f = new FileNamePattern(pattern, context);

        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.MARCH, 5, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        String regex = f.toRegexForFixedDate(date);
        // The date part should be resolved to the concrete date string, while the integer part stays as (\d+)
        assertEquals("log-2021-03-05-(\\d+).log", regex);
    }

    @Test
    public void testToRegexForFixedDate_WithInstant() {
        String pattern = "log-%d{yyyyMMdd}-%i.log";
        FileNamePattern f = new FileNamePattern(pattern, context);

        Instant instant = Instant.parse("2019-07-20T00:00:00Z");
        String regex = f.toRegexForFixedDate(instant);
        assertEquals("log-20190720-(\\d+).log", regex);
    }

    @Test
    public void testEscapeRightParantesis() {
        // The pattern contains a right parenthesis that must be escaped for parsing.
        String rawPattern = "log-%d{yyyy-MM-dd})-%i.txt";
        FileNamePattern f = new FileNamePattern(rawPattern, context);

        // toString must return the original pattern (unescaped)
        assertEquals(rawPattern, f.toString());

        // Internally the parser works on the escaped version; we cannot access it,
        // but we can verify that conversion still works.
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.AUGUST, 10, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        String result = f.convertMultipleArguments(date, 3);
        assertEquals("log-2022-08-10-3.txt", result);
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case / error scenario tests
    // -----------------------------------------------------------------------

    @Test
    public void testSetPatternWithNullAndTrailingSpaces() {
        FileNamePattern f = new FileNamePattern("dummy", context);
        // pattern set to null should leave the previous pattern unchanged
        f.setPattern(null);
        assertEquals("dummy", f.getPattern());

        // pattern with trailing spaces must be trimmed
        f.setPattern("  spaced.txt   ");
        assertEquals("spaced.txt", f.getPattern());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        FileNamePattern f1 = new FileNamePattern("samePattern", context);
        FileNamePattern f2 = new FileNamePattern("samePattern", context);
        FileNamePattern f3 = new FileNamePattern("differentPattern", context);

        assertTrue(f1.equals(f2));
        assertEquals(f1.hashCode(), f2.hashCode());

        assertFalse(f1.equals(f3));
        assertNotEquals(f1.hashCode(), f3.hashCode());

        // Equality must be reflexive and handle null / other types
        assertTrue(f1.equals(f1));
        assertFalse(f1.equals(null));
        assertFalse(f1.equals("a string"));
    }

    @Test
    public void testInvalidPatternDoesNotThrowButLeavesConverterNull() {
        // A pattern containing an unknown conversion word should cause a ScanException
        // which is caught inside FileNamePattern.parse(). The object should still be created.
        String invalidPattern = "%unknown";
        FileNamePattern f = new FileNamePattern(invalidPattern, context);

        // Since parsing failed, headTokenConverter is null and conversion yields empty string
        assertEquals("", f.convert("anything"));
        // No primary date or integer converters should be present
        assertNull(f.getPrimaryDateTokenConverter());
        assertNull(f.getIntegerTokenConverter());
        assertFalse(f.hasIntegerTokenCOnverter());
    }

    // -----------------------------------------------------------------------
    // End of test suite
    // -----------------------------------------------------------------------
}
