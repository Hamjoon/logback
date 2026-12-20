package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class FileNamePatternTest {

    /**
     * Very small {@link Context} implementation – only the methods that are
     * actually exercised by {@link FileNamePattern} are implemented.
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    private final Context context = new SimpleContext();

    /** Helper to create a FileNamePattern without caring about parsing errors. */
    private FileNamePattern create(String pattern) {
        return new FileNamePattern(pattern, context);
    }

    @Test
    public void patternIsTrimmedAndToStringReflectsOriginal() {
        FileNamePattern fnp = create("  myLog-%i.log  ");
        // the constructor calls setPattern which trims whitespace
        assertEquals("myLog-%i.log", fnp.getPattern());
        // toString must return the trimmed pattern
        assertEquals("myLog-%i.log", fnp.toString());
    }

    @Test
    public void equalsAndHashCodeWorkAsExpected() {
        FileNamePattern p1 = create("file-%d{yyyy-MM-dd}.log");
        FileNamePattern p2 = create("file-%d{yyyy-MM-dd}.log");
        FileNamePattern p3 = create("different-%i.log");

        assertTrue(p1.equals(p2));
        assertEquals(p1.hashCode(), p2.hashCode());

        assertFalse(p1.equals(p3));
        assertNotEquals(p1.hashCode(), p3.hashCode());

        // sanity check against null and different class
        assertFalse(p1.equals(null));
        assertFalse(p1.equals("some string"));
    }

    @Test
    public void integerTokenDetection() {
        FileNamePattern withInt = create("log-%i.txt");
        FileNamePattern withoutInt = create("log-%d{yyyy-MM-dd}.txt");

        assertNotNull(withInt.getIntegerTokenConverter());
        assertTrue(withInt.hasIntegerTokenCOnverter());

        assertNull(withoutInt.getIntegerTokenConverter());
        assertFalse(withoutInt.hasIntegerTokenCOnverter());
    }

    @Test
    public void dateTokenDetection() {
        FileNamePattern withDate = create("log-%d{yyyy-MM-dd}.txt");
        FileNamePattern withoutDate = create("log-%i.txt");

        assertNotNull(withDate.getPrimaryDateTokenConverter());
        // The date token is considered primary when the pattern contains exactly one %d
        assertNull(withoutDate.getPrimaryDateTokenConverter());
    }

    @Test
    public void convertIntUsesIntegerToken() {
        FileNamePattern fnp = create("archive-%i.log");
        String result = fnp.convertInt(42);
        assertEquals("archive-42.log", result);
    }

    @Test
    public void convertDateUsesDateToken() {
        // fixed date for reproducibility
        Date date = Date.from(Instant.parse("2023-03-15T00:00:00Z"));
        FileNamePattern fnp = create("backup-%d{yyyyMMdd}.zip");
        String result = fnp.convert(date);
        // Expected format: 20230315
        assertEquals("backup-20230315.zip", result);
    }

    @Test
    public void convertMultipleArgumentsFiltersByApplicability() {
        // Pattern contains both %i and %d – %d is primary, %i is secondary
        FileNamePattern fnp = create("%d{yyyy-MM-dd}_%i.log");

        // Provide a mix of objects: a Date, an Integer, and a String (which should be ignored)
        Date date = Date.from(Instant.parse("2022-01-01T00:00:00Z"));
        Integer number = 7;
        String garbage = "ignore-me";

        String result = fnp.convertMultipleArguments(date, number, garbage);
        // Expected: formatted date + '_' + integer + ".log"
        assertEquals("2022-01-01_7.log", result);
    }

    @Test
    public void toRegexGeneratesCorrectPatternForDateAndInteger() {
        FileNamePattern fnp = create("log-%d{yyyy-MM-dd}-%i.txt");

        // The generic regex should contain a date part (delegated to DateTokenConverter) and a numeric part
        String regex = fnp.toRegex();

        // DateTokenConverter's toRegex() returns a pattern matching the configured date format.
        // For the default pattern "yyyy-MM-dd" the regex is \d{4}-\d{2}-\d{2}
        // The integer part is represented by "\d+"
        assertTrue(regex.matches("log-\\d{4}-\\d{2}-\\d{2}-\\d+\\.txt"));
        // Additionally, we can verify the concrete string produced for a known date/int matches the regex
        Date date = Date.from(Instant.parse("2021-12-31T00:00:00Z"));
        String concrete = fnp.convert(date) + "-5.txt".replace("%i", "5"); // actually the pattern already adds integer via convertInt
        // Use the regex directly
        assertTrue(concrete.matches(regex));
    }

    @Test
    public void toRegexForFixedDateUsesSuppliedDate() {
        FileNamePattern fnp = create("data-%d{yyyyMMdd}.%i.gz");

        Date knownDate = Date.from(Instant.parse("2020-05-20T00:00:00Z"));
        String regex = fnp.toRegexForFixedDate(knownDate);
        // The date part should be resolved to the literal "20200520"
        assertEquals("data-20200520.(\\d+).gz", regex);
    }

    @Test
    public void toRegexForFixedInstantWorksLikeDateVersion() {
        FileNamePattern fnp = create("data-%d{yyyyMMdd}.%i.gz");
        Instant instant = Instant.parse("2020-05-20T00:00:00Z");
        String regex = fnp.toRegexForFixedDate(instant);
        assertEquals("data-20200520.(\\d+).gz", regex);
    }

    @Test
    public void escapeRightParenthesisIsAppliedDuringParsing() {
        // The pattern contains a literal right parenthesis that must be escaped for the parser.
        // The constructor calls escapeRightParantesis internally.
        String rawPattern = "file-%d{yyyy-MM-dd}.log)";
        FileNamePattern fnp = create(rawPattern);
        // The stored pattern (toString) must be the original, unescaped version.
        assertEquals(rawPattern, fnp.toString());

        // The regex produced for a known date must contain the literal ')' escaped as '\)'
        Date date = Date.from(Instant.parse("2022-02-02T00:00:00Z"));
        String regex = fnp.toRegexForFixedDate(date);
        assertTrue(regex.contains("\\)"));
    }

    @Test
    public void parserHandlesComplexPatternWithoutThrowing() throws ScanException {
        // This test verifies that the internal parser does not throw for a pattern
        // mixing literals, escaped characters and both converters.
        String pattern = "logs/(%d{yyyy-MM-dd})-%i.log";
        // The Parser constructor can throw ScanException – we assert that it does not.
        Parser<Object> parser = new Parser<>(pattern, new AlmostAsIsEscapeUtil());
        Node node = parser.parse();
        assertNotNull(node);
        // Compile should also succeed.
        Converter<Object> head = parser.compile(node, FileNamePattern.CONVERTER_MAP);
        assertNotNull(head);
    }
}
