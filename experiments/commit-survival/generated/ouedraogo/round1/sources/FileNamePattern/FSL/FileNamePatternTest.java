package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class FileNamePatternTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * All methods that are not used by {@link FileNamePattern} simply return
     * {@code null} or a benign default value.
     */
    private static class SimpleContext implements Context {

        private String name = "test";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    private Context testContext = new SimpleContext();

    @Test
    public void patternIsTrimmedAndSlashified() {
        // trailing spaces should be removed
        FileNamePattern fnp = new FileNamePattern("  log-%d{yyyy-MM-dd}.%i.txt   ", testContext);
        assertEquals("log-%d{yyyy-MM-dd}.%i.txt", fnp.getPattern());
        assertEquals("log-%d{yyyy-MM-dd}.%i.txt", fnp.toString());
    }

    @Test
    public void equalsAndHashCodeWork() {
        FileNamePattern a = new FileNamePattern("log-%d{yyyy}.%i.log", testContext);
        FileNamePattern b = new FileNamePattern("log-%d{yyyy}.%i.log", testContext);
        FileNamePattern c = new FileNamePattern("log-%d{yyyy}.%i2.log", testContext);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void detectsDateAndIntegerConverters() {
        FileNamePattern fnp = new FileNamePattern("app-%d{yyyyMMdd}-%i.log", testContext);
        assertNotNull(fnp.getPrimaryDateTokenConverter());
        assertNotNull(fnp.getIntegerTokenConverter());
        assertTrue(fnp.hasIntegerTokenCOnverter());
    }

    @Test
    public void convertWithDateAndInteger() {
        FileNamePattern fnp = new FileNamePattern("app-%d{yyyyMMdd}-%i.log", testContext);
        Date date = new GregorianCalendar(2022, GregorianCalendar.JANUARY, 15).getTime();

        // convert(date) should produce something like "app-20220115-0.log"
        String result = fnp.convert(date);
        assertTrue(result.matches("app-20220115-\\d+\\.log"));
    }

    @Test
    public void convertIntDelegatesToConvert() {
        FileNamePattern fnp = new FileNamePattern("file-%i.txt", testContext);
        String s1 = fnp.convertInt(7);
        String s2 = fnp.convert(7);
        assertEquals(s1, s2);
    }

    @Test
    public void convertMultipleArgumentsAppliesMonoTypedConvertersOnlyWhenApplicable() {
        // pattern contains both a date token and an integer token
        FileNamePattern fnp = new FileNamePattern("%i-%d{yyyyMMdd}", testContext);
        Date date = new GregorianCalendar(2023, GregorianCalendar.FEBRUARY, 3).getTime();
        Integer number = 42;
        String result = fnp.convertMultipleArguments(number, date, "ignored-string");
        // order is defined by the pattern: integer first, then date
        assertEquals("42-20230203", result);
    }

    @Test
    public void toRegexContainsLiteralAndPlaceholders() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}-%i.log", testContext);
        String regex = fnp.toRegex();

        // the literal parts must appear unchanged
        assertTrue(regex.contains("log-"));
        assertTrue(regex.contains("-"));
        assertTrue(regex.contains("\\.log"));

        // date part should be represented by a regex (implementation dependent)
        // integer part must be represented by \\d+
        assertTrue(regex.contains("\\d+"));
    }

    @Test
    public void toRegexForFixedDateReplacesIntegerWithCaptureGroup() {
        FileNamePattern fnp = new FileNamePattern("app-%d{yyyyMMdd}-%i.log", testContext);
        Date date = new GregorianCalendar(2021, GregorianCalendar.DECEMBER, 31).getTime();

        String regex = fnp.toRegexForFixedDate(date);
        // integer token should become a captured group (\d+)
        assertTrue(regex.matches("app-20211231-\\d+\\.log"));
        // verify that a concrete filename matches the regex
        assertTrue("app-20211231-123.log".matches(regex));
    }

    @Test
    public void toRegexForFixedInstantWorksSameAsDate() {
        FileNamePattern fnp = new FileNamePattern("app-%d{yyyyMMdd}-%i.log", testContext);
        Instant instant = Instant.parse("2020-07-15T10:15:30.00Z");
        // The instant will be interpreted in the system default zone by the converter;
        // we only check the structural shape of the regex.
        String regex = fnp.toRegexForFixedDate(instant);
        assertTrue(regex.matches("app-\\d{8}-\\d+\\.log"));
        // a sample filename that should match
        assertTrue("app-20200715-99.log".matches(regex));
    }

    @Test
    public void escapeRightParenthesisIsAppliedDuringParsing() {
        // pattern containing a literal ')' character
        FileNamePattern fnp = new FileNamePattern("file-).log", testContext);
        // The original pattern (toString) must retain the ')'
        assertEquals("file-).log", fnp.toString());

        // The generated regex must contain the escaped ')'
        String regex = fnp.toRegex();
        assertTrue(regex.contains("\\)"));
    }
}
