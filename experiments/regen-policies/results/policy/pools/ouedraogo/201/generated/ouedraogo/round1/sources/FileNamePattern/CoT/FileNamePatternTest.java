package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class FileNamePatternTest {

    /**
     * A very small, functional {@link Context} implementation that satisfies the
     * needs of the tests without pulling in the whole Logback infrastructure.
     */
    static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    private final Context context = new SimpleContext();

    /* -------------------------------------------------------------------- */
    /*  1. Constructor & pattern handling                                    */
    /* -------------------------------------------------------------------- */

    @Test
    public void testConstructorTrimsPattern() {
        FileNamePattern fnp = new FileNamePattern("  test-%d{yyyy-MM-dd}  ", context);
        assertEquals("test-%d{yyyy-MM-dd}", fnp.getPattern());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullPatternThrowsNPE() {
        // The implementation calls escapeRightParantesis on the stored pattern,
        // which will throw NPE when the pattern is null.
        new FileNamePattern(null, context);
    }

    @Test
    public void testSetPatternNullDoesNotChangeExistingPattern() {
        FileNamePattern fnp = new FileNamePattern("initial-%d{yyyy}", context);
        fnp.setPattern(null);
        assertEquals("initial-%d{yyyy}", fnp.getPattern());
    }

    @Test
    public void testEscapeRightParenthesisIsHandledInternally() {
        // The pattern contains a right parenthesis that must be escaped for parsing.
        FileNamePattern fnp = new FileNamePattern("file).log", context);
        // No exception means the escaping worked.
        assertEquals("file).log", fnp.toString());
    }

    @Test
    public void testMalformedPatternDoesNotThrowButResultsInEmptyConverters() {
        // Missing closing brace for %d – the parser will raise ScanException which is
        // caught inside parse(). The headTokenConverter remains null.
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd", context);
        // With no converters the toRegex should be empty.
        assertEquals("", fnp.toRegex());
        // convert on an empty converter chain should also return empty string.
        assertEquals("", fnp.convert("anything"));
    }

    /* -------------------------------------------------------------------- */
    /*  2. toString(), hashCode(), equals()                                 */
    /* -------------------------------------------------------------------- */

    @Test
    public void testToStringReturnsOriginalPattern() {
        FileNamePattern fnp = new FileNamePattern("sample-%i.log", context);
        assertEquals("sample-%i.log", fnp.toString());
    }

    @Test
    public void testEqualsAndHashCode() {
        FileNamePattern a = new FileNamePattern("a-%d{yyyy}.log", context);
        FileNamePattern b = new FileNamePattern("a-%d{yyyy}.log", context);
        FileNamePattern c = new FileNamePattern("c-%i.log", context);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertFalse(a.equals(null));
        assertFalse(a.equals("someString"));
    }

    /* -------------------------------------------------------------------- */
    /*  3. Primary token getters                                            */
    /* -------------------------------------------------------------------- */

    @Test
    public void testGetPrimaryDateTokenConverter() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc);
        assertTrue(dtc.isPrimary());
    }

    @Test
    public void testGetIntegerTokenConverter() {
        FileNamePattern fnp = new FileNamePattern("log-%i.txt", context);
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNotNull(itc);
    }

    @Test
    public void testHasIntegerTokenConverter() {
        FileNamePattern withInt = new FileNamePattern("file-%i.log", context);
        FileNamePattern withoutInt = new FileNamePattern("file-%d{yyyy}.log", context);

        assertTrue(withInt.hasIntegerTokenCOnverter());
        assertFalse(withoutInt.hasIntegerTokenCOnverter());
    }

    /* -------------------------------------------------------------------- */
    /*  4. Conversion methods                                               */
    /* -------------------------------------------------------------------- */

    @Test
    public void testConvertWithDateToken() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        Date epoch = new Date(0L); // 1970-01-01 UTC
        String result = fnp.convert(epoch);
        assertEquals("log-1970-01-01.txt", result);
    }

    @Test
    public void testConvertIntDelegatesToConvertObject() {
        FileNamePattern fnp = new FileNamePattern("seq-%i.log", context);
        String result = fnp.convertInt(42);
        // IntegerTokenConverter formats the integer directly
        assertEquals("seq-42.log", result);
    }

    @Test
    public void testConvertMultipleArgumentsMixedTypes() {
        // pattern: integer token, literal dash, date token
        FileNamePattern fnp = new FileNamePattern("%i-%d{yyyy}.log", context);
        Integer intVal = 7;
        Date date = new Date(0L); // 1970
        String result = fnp.convertMultipleArguments(intVal, date);
        // Expected: "7-1970.log"
        assertEquals("7-1970.log", result);
    }

    @Test
    public void testConvertMultipleArgumentsIgnoresNonApplicableObjects() {
        // pattern contains only an integer token
        FileNamePattern fnp = new FileNamePattern("%i.log", context);
        String result = fnp.convertMultipleArguments("notAnInt", 12, new Object());
        // Only the integer should be considered
        assertEquals("12.log", result);
    }

    /* -------------------------------------------------------------------- */
    /*  5. Regex generation                                                 */
    /* -------------------------------------------------------------------- */

    @Test
    public void testToRegexContainsIntegerAndDatePlaceholders() {
        FileNamePattern fnp = new FileNamePattern("file-%d{yyyy-MM-dd}-%i.log", context);
        String regex = fnp.toRegex();

        // Integer token → "\d+"
        assertTrue(regex.contains("\\d+"));

        // Date token → the regex supplied by DateTokenConverter, which
        // typically contains digit patterns. We assert that the literal
        // parts ("file-" and "-.log") are present and that there is no '%' left.
        assertTrue(regex.startsWith("file-"));
        assertTrue(regex.endsWith(".log"));
        assertFalse(regex.contains("%"));
    }

    @Test
    public void testToRegexForFixedDateWithDateAndInteger() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}-%i.txt", context);
        Date date = new Date(0L); // 1970-01-01
        String regex = fnp.toRegexForFixedDate(date);

        // The date part should be the formatted date, integer part should be (\d+)
        assertEquals("log-1970-01-01-(\\d+).txt", regex);
    }

    @Test
    public void testToRegexForFixedInstantWithDateAndInteger() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}-%i.txt", context);
        Instant instant = Instant.ofEpochMilli(0L); // same as epoch
        String regex = fnp.toRegexForFixedDate(instant);

        assertEquals("log-1970-01-01-(\\d+).txt", regex);
    }

    /* -------------------------------------------------------------------- */
    /*  6. Edge Cases for Null / Empty Converters                           */
    /* -------------------------------------------------------------------- */

    @Test
    public void testConvertWithNoConvertersReturnsEmptyString() {
        // malformed pattern leads to no converters (see earlier test)
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd", context);
        assertEquals("", fnp.convert("anything"));
    }

    @Test
    public void testConvertMultipleArgumentsWithNoConvertersReturnsEmptyString() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd", context);
        assertEquals("", fnp.convertMultipleArguments("a", "b"));
    }
}
