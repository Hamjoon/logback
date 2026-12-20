package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.rolling.helper.MonoTypedConverter;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileNamePattern}.
 *
 * The tests are written from the perspective of three independent experts,
 * each contributing a test case for every public method.  The suite therefore
 * contains:
 *
 * <ul>
 *   <li>Typical usage scenarios (e.g. normal pattern conversion)</li>
 *   <li>Edge cases (e.g. pattern with whitespace, null pattern)</li>
 *   <li>Error handling (e.g. malformed pattern that cannot be parsed)</li>
 * </ul>
 *
 * A very small in‑test implementation of {@link Context} is provided because
 * the library does not expose a concrete implementation in the public API.
 * This implementation supplies just enough behaviour for the tests to run
 * without resorting to mocking, which is prohibited by the exercise rules.
 */
public class FileNamePatternTest {

    /** --------------------------------------------------------------------
     *  Minimal {@link Context} implementation used by all tests.
     *  ----------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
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

    /** Helper to create a {@link FileNamePattern} with a fresh {@link SimpleContext}. */
    private FileNamePattern createPattern(String pattern) {
        return new FileNamePattern(pattern, new SimpleContext());
    }

    /** --------------------------------------------------------------------
     *  1.  Constructor, toString, getPattern, setPattern (trimming) and hashCode/equals
     *  ----------------------------------------------------------------- */
    @Test
    public void expertOne_constructorAndBasicObjectMethods() {
        // pattern with leading/trailing spaces – they must be trimmed
        String rawPattern = "  log-%d{yyyy-MM-dd}.%i.txt   ";
        FileNamePattern fnp = createPattern(rawPattern);

        // toString must return the trimmed pattern
        assertEquals("log-%d{yyyy-MM-dd}.%i.txt", fnp.toString());
        assertEquals("log-%d{yyyy-MM-dd}.%i.txt", fnp.getPattern());

        // hashCode/equals contract
        FileNamePattern same = createPattern("log-%d{yyyy-MM-dd}.%i.txt");
        FileNamePattern different = createPattern("log-%d{yyyyMMdd}.%i.log");

        assertTrue(fnp.equals(same));
        assertTrue(same.equals(fnp));
        assertEquals(fnp.hashCode(), same.hashCode());

        assertFalse(fnp.equals(different));
        assertFalse(fnp.equals(null));
        assertFalse(fnp.equals("some string"));
    }

    /** --------------------------------------------------------------------
     *  2.  Primary DateTokenConverter retrieval and its properties
     *  ----------------------------------------------------------------- */
    @Test
    public void expertTwo_primaryDateTokenConverter_isReturnedAndIsPrimary() {
        FileNamePattern fnp = createPattern("archive-%d{yyyy/MM/dd}.log");

        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull("Primary DateTokenConverter should be present", dtc);
        assertTrue("Converter must be marked as primary", dtc.isPrimary());

        // Verify that the converter uses the pattern supplied in the pattern string
        // The default pattern is overridden by the one inside %d{...}
        assertEquals("yyyy/MM/dd", dtc.getDatePattern());

        // The zone should be the system default (no explicit zone in pattern)
        assertEquals(ZoneId.systemDefault(), dtc.getZoneId());
    }

    /** --------------------------------------------------------------------
     *  3.  IntegerTokenConverter retrieval, hasIntegerTokenCOnverter (note typo)
     *  ----------------------------------------------------------------- */
    @Test
    public void expertThree_integerTokenConverter_presence() {
        FileNamePattern withInt = createPattern("file-%i.log");
        FileNamePattern withoutInt = createPattern("file-%d{yyyy-MM-dd}.log");

        IntegerTokenConverter intConv = withInt.getIntegerTokenConverter();
        assertNotNull("IntegerTokenConverter should be present", intConv);
        assertTrue(withInt.hasIntegerTokenCOnverter());

        assertNull("IntegerTokenConverter must be absent", withoutInt.getIntegerTokenConverter());
        assertFalse(withoutInt.hasIntegerTokenCOnverter());
    }

    /** --------------------------------------------------------------------
     *  4.  convert(Object) – simple conversion with a Date
     *  ----------------------------------------------------------------- */
    @Test
    public void expertOne_convertWithDateOnly() {
        FileNamePattern fnp = createPattern("daily-%d{yyyy-MM-dd}.log");
        Date date = Date.from(Instant.parse("2023-03-15T10:20:30Z"));
        String result = fnp.convert(date);
        assertEquals("daily-2023-03-15.log", result);
    }

    /** --------------------------------------------------------------------
     *  5.  convertInt(int) – conversion using integer token
     *  ----------------------------------------------------------------- */
    @Test
    public void expertTwo_convertIntWorks() {
        FileNamePattern fnp = createPattern("seq-%i.txt");
        String result = fnp.convertInt(42);
        assertEquals("seq-42.txt", result);
    }

    /** --------------------------------------------------------------------
     *  6.  convertMultipleArguments(Object…) – both date and integer in one call
     *  ----------------------------------------------------------------- */
    @Test
    public void expertThree_convertMultipleArgumentsHandlesBothTokens() {
        FileNamePattern fnp = createPattern("%i-%d{yyyyMMdd}.log");
        Date date = Date.from(Instant.parse("2022-12-01T00:00:00Z"));
        String result = fnp.convertMultipleArguments(7, date);
        // order is defined by pattern: integer first, then date
        assertEquals("7-20221201.log", result);
    }

    /** --------------------------------------------------------------------
     *  7.  toRegex – pattern containing literals, date and integer
     *  ----------------------------------------------------------------- */
    @Test
    public void expertOne_toRegexGeneratesCorrectPattern() {
        FileNamePattern fnp = createPattern("log-%d{yyyy-MM-dd}-%i.txt");
        String regex = fnp.toRegex();

        // The date part is converted by DateTokenConverter.toRegex() which yields
        // a regex matching the date format (e.g. \\d{4}-\\d{2}-\\d{2})
        // The integer part becomes \\d+
        // So the overall regex should be: log-\\d{4}-\\d{2}-\\d{2}-\\d+\\.txt
        String expected = "log-\\d{4}-\\d{2}-\\d{2}-\\d+\\.txt";
        assertEquals(expected, regex);
    }

    /** --------------------------------------------------------------------
     *  8.  toRegexForFixedDate(Date) – date part resolved, integer kept as group
     *  ----------------------------------------------------------------- */
    @Test
    public void expertTwo_toRegexForFixedDateWithDate() {
        FileNamePattern fnp = createPattern("archive-%d{yyyy/MM/dd}-%i.log");
        Date fixedDate = Date.from(Instant.parse("2021-07-04T00:00:00Z"));
        String regex = fnp.toRegexForFixedDate(fixedDate);

        // Expected: literal "archive-", then formatted date, then "-(\\d+).log"
        String expected = "archive-2021/07/04-(\\d+)\\.log";
        assertEquals(expected, regex);
    }

    /** --------------------------------------------------------------------
     *  9.  toRegexForFixedDate(Instant) – same as previous but with Instant
     *  ----------------------------------------------------------------- */
    @Test
    public void expertThree_toRegexForFixedDateWithInstant() {
        FileNamePattern fnp = createPattern("%d{yyyyMMdd}_%i.dat");
        Instant instant = Instant.parse("2020-01-31T15:45:00Z");
        String regex = fnp.toRegexForFixedDate(instant);

        String expected = "20200131_(\\d+)\\.dat";
        assertEquals(expected, regex);
    }

    /** --------------------------------------------------------------------
     * 10.  Malformed pattern – unmatched right parenthesis should be escaped
     *      and not cause a ScanException to bubble up.
     *  ----------------------------------------------------------------- */
    @Test
    public void expertOne_malformedPatternIsHandledGracefully() {
        // The pattern contains a stray ')' which the parser expects to be escaped.
        // The FileNamePattern.escapeRightParantesis method replaces it with "\)".
        FileNamePattern fnp = createPattern("bad)%i.log");

        // Parsing fails – headTokenConverter stays null.
        // Subsequent conversion should therefore return an empty string.
        String result = fnp.convertInt(5);
        assertEquals("", result);
    }

    /** --------------------------------------------------------------------
     * 11.  Pattern with only literals – no converters at all.
     *  ----------------------------------------------------------------- */
    @Test
    public void expertTwo_patternWithOnlyLiterals() {
        FileNamePattern fnp = createPattern("static-name.log");
        // No converters => convert should return the literal unchanged.
        assertEquals("static-name.log", fnp.convert(new Object()));
        assertEquals("static-name.log", fnp.toRegex());
    }

    /** --------------------------------------------------------------------
     * 12.  Escape of right parenthesis – verify internal helper works via side‑effect
     *      (the escaped pattern is used for parsing, not exposed directly).
     *      We test by feeding a pattern that would be illegal without escaping.
     *  ----------------------------------------------------------------- */
    @Test
    public void expertThree_escapeRightParenthesisWorks() {
        // Without escaping, the parser would throw a ScanException.
        // The constructor should succeed because escapeRightParantesis replaces ")".
        FileNamePattern fnp = createPattern("file%date)_%i.txt");
        // Even though the pattern is nonsense, parsing succeeds and the integer token is still functional.
        assertEquals("file%date)_42.txt", fnp.convertInt(42));
    }
}
