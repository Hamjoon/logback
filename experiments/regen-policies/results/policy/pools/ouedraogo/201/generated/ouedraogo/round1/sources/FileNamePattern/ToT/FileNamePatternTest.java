package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class FileNamePatternTest {

    /** -----------------------------------------------------------------------
     *  Minimal {@link Context} implementation used only for the tests.
     *  --------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new ConcurrentHashMap<>();
        private final Map<String, Object> objects = new ConcurrentHashMap<>();
        private final ReentrantLock lock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(properties); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutor; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    private final Context context = new SimpleContext();

    /** -----------------------------------------------------------------------
     *  1. Basic pattern handling – trimming, toString and hashCode/equals.
     *  --------------------------------------------------------------------- */
    @Test
    public void patternTrimmingAndIdentity() {
        FileNamePattern f1 = new FileNamePattern("  myLog-%d{yyyy-MM-dd}.log  ", context);
        assertEquals("myLog-%d{yyyy-MM-dd}.log", f1.getPattern());
        assertEquals("myLog-%d{yyyy-MM-dd}.log", f1.toString());

        FileNamePattern f2 = new FileNamePattern("myLog-%d{yyyy-MM-dd}.log", context);
        assertTrue(f1.equals(f2));
        assertEquals(f1.hashCode(), f2.hashCode());

        FileNamePattern f3 = new FileNamePattern("myLog-%d{yyyy-MM-dd}.txt", context);
        assertFalse(f1.equals(f3));
    }

    /** -----------------------------------------------------------------------
     *  2. Escape right parenthesis – note the method ignores its argument.
     *  --------------------------------------------------------------------- */
    @Test
    public void escapeRightParenthesisWorks() {
        FileNamePattern pattern = new FileNamePattern("file)name-%d{yyyy}.log", context);
        // The method is package‑private, so we can call it directly.
        String escaped = pattern.escapeRightParantesis("ignored");
        assertEquals("file\\)name-%d{yyyy}.log", escaped);
    }

    /** -----------------------------------------------------------------------
     *  3. Primary DateTokenConverter detection.
     *  --------------------------------------------------------------------- */
    @Test
    public void primaryDateTokenConverterIsFound() {
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        DateTokenConverter<Object> dtc = f.getPrimaryDateTokenConverter();
        assertNotNull("Primary DateTokenConverter should be present", dtc);
        assertTrue("Primary flag must be true", dtc.isPrimary());
    }

    /** -----------------------------------------------------------------------
     *  4. Integer token detection and helper method.
     *  --------------------------------------------------------------------- */
    @Test
    public void integerTokenConverterIsFound() {
        FileNamePattern f = new FileNamePattern("log-%i.txt", context);
        IntegerTokenConverter itc = f.getIntegerTokenConverter();
        assertNotNull("IntegerTokenConverter should be present", itc);
        assertTrue(f.hasIntegerTokenCOnverter());
    }

    /** -----------------------------------------------------------------------
     *  5. Simple conversion of an integer token.
     *  --------------------------------------------------------------------- */
    @Test
    public void convertIntUsesIntegerToken() {
        FileNamePattern f = new FileNamePattern("%i.log", context);
        String result = f.convertInt(42);
        assertEquals("42.log", result);
    }

    /** -----------------------------------------------------------------------
     *  6. Conversion with both date and integer tokens (multiple arguments).
     *  --------------------------------------------------------------------- */
    @Test
    public void convertMultipleArgumentsAppliesEachConverterWhenApplicable() {
        FileNamePattern f = new FileNamePattern("%d-%i.txt", context);
        Date now = new Date(0L); // epoch – deterministic output
        String result = f.convertMultipleArguments(now, 7);
        // Expected: formatted epoch date + "-" + integer + ".txt"
        // DateTokenConverter uses its default pattern (yyyy-MM-dd), so epoch => 1970-01-01
        assertEquals("1970-01-01-7.txt", result);
    }

    /** -----------------------------------------------------------------------
     *  7. toRegexForFixedDate(Date) – literal parts, date part and integer placeholder.
     *  --------------------------------------------------------------------- */
    @Test
    public void toRegexForFixedDateWithDate() {
        FileNamePattern f = new FileNamePattern("log-%d{yyyyMMdd}-%i.log", context);
        Date date = new Date(0L); // 1970‑01‑01 00:00:00 UTC
        String regex = f.toRegexForFixedDate(date);
        // Literal “log-” and “-” and “.log” must appear unchanged,
        // the date part must be the formatted date, integer part must be (\d+)
        assertTrue(regex.startsWith("log-19700101-"));
        assertTrue(regex.endsWith(".log"));
        assertTrue(regex.contains("(\\d+)"));
    }

    /** -----------------------------------------------------------------------
     *  8. toRegexForFixedDate(Instant) – same logic but with an Instant argument.
     *  --------------------------------------------------------------------- */
    @Test
    public void toRegexForFixedDateWithInstant() {
        FileNamePattern f = new FileNamePattern("archive-%d{yyyy-MM-dd}.zip", context);
        Instant instant = Instant.ofEpochSecond(86400L); // 1970‑01‑02 UTC
        String regex = f.toRegexForFixedDate(instant);
        assertEquals("archive-1970-01-02.zip", regex);
    }

    /** -----------------------------------------------------------------------
     *  9. General toRegex – date token becomes its own regex, integer token becomes \d+.
     *  --------------------------------------------------------------------- */
    @Test
    public void toRegexGeneratesPatternForDateAndInteger() {
        FileNamePattern f = new FileNamePattern("%d{yyyy-MM}.%i", context);
        String regex = f.toRegex();
        // DateTokenConverter.toRegex() produces a regex that matches the date format.
        // We cannot rely on the exact string, but we can assert the presence of
        // a digit‑based sub‑pattern and the literal dot.
        assertTrue("Regex should contain a digit group for the date", regex.matches(".*\\d+.*"));
        assertTrue("Regex should contain a literal dot", regex.contains("\\."));
        assertTrue("Regex should contain integer token regex", regex.contains("\\d+"));
    }

    /** -----------------------------------------------------------------------
     * 10. Parsing error handling – malformed pattern should not crash.
     *  --------------------------------------------------------------------- */
    @Test
    public void malformedPatternDoesNotThrowAndResultsInEmptyConversion() {
        // Missing closing brace for date token – parser will raise ScanException.
        FileNamePattern f = new FileNamePattern("%d{yyyy-MM-dd", context);
        // headTokenConverter is null because parsing failed; conversion should yield empty string.
        assertEquals("", f.convert("any"));
        assertEquals("", f.toRegex());
        assertNull(f.getPrimaryDateTokenConverter());
        assertFalse(f.hasIntegerTokenCOnverter());
    }

    /** -----------------------------------------------------------------------
     * 11. Verify that convert(Object) concatenates converters correctly.
     *  --------------------------------------------------------------------- */
    @Test
    public void convertConcatenatesAllConverters() {
        FileNamePattern f = new FileNamePattern("prefix-%d{yyyyMMdd}-suffix", context);
        Date date = new Date(0L);
        String result = f.convert(date);
        assertEquals("prefix-19700101-suffix", result);
    }
}
