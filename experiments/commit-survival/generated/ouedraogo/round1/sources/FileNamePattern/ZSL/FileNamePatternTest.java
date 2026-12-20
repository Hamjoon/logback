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
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link FileNamePattern}.
 *
 * The tests cover:
 * <ul>
 *   <li>pattern parsing and conversion (date, integer and literals)</li>
 *   <li>regex generation for fixed dates and for generic use</li>
 *   <li>accessor methods for the internal token converters</li>
 *   <li>equality, hashCode and toString contract</li>
 *   <li>trimming of patterns and escaping of right parentheses</li>
 * </ul>
 */
public class FileNamePatternTest {

    /**
     * Very small {@link Context} implementation that satisfies the interface
     * without pulling in the whole Logback infrastructure.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Helper that creates a {@link Date} from a yyyy-MM-dd string.
     */
    private static Date date(String iso) throws Exception {
        return new SimpleDateFormat("yyyy-MM-dd").parse(iso);
    }

    @Test
    public void testPatternParsingAndMultipleArgumentConversion() throws Exception {
        String pattern = "%d{yyyy-MM-dd}-%i.log";
        SimpleContext ctx = new SimpleContext();
        FileNamePattern fnp = new FileNamePattern(pattern, ctx);

        Date d = date("2023-08-15");
        int index = 7;

        // convertMultipleArguments should combine the date and the integer
        String result = fnp.convertMultipleArguments(d, index);
        assertEquals("2023-08-15-7.log", result);
    }

    @Test
    public void testConvertIntUsesOnlyIntegerToken() throws Exception {
        String pattern = "prefix-%i-suffix";
        FileNamePattern fnp = new FileNamePattern(pattern, new SimpleContext());

        // integer token should be replaced, literals stay unchanged
        assertEquals("prefix-5-suffix", fnp.convertInt(5));
    }

    @Test
    public void testToRegexForFixedDateWithDate() throws Exception {
        String pattern = "%d{yyyy-MM-dd}-%i.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new SimpleContext());

        Date d = date("2021-12-31");
        String regex = fnp.toRegexForFixedDate(d);

        // The date part must be literal, integer part must become a capturing group
        assertTrue(regex.startsWith("2021-12-31-"));
        assertTrue(regex.contains("(\\d+)"));
        assertTrue(regex.endsWith(".log"));
    }

    @Test
    public void testToRegexForFixedDateWithInstant() throws Exception {
        String pattern = "%d{yyyy-MM-dd}-%i.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new SimpleContext());

        Instant instant = Instant.parse("2022-01-15T10:15:30Z");
        // The date token is capable of handling Instant directly
        String regex = fnp.toRegexForFixedDate(instant);

        // The formatted date (UTC) should appear literally
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        String expectedDate = sdf.format(Date.from(instant));

        assertTrue(regex.startsWith(expectedDate + "-"));
        assertTrue(regex.contains("(\\d+)"));
        assertTrue(regex.endsWith(".log"));
    }

    @Test
    public void testGenericToRegexContainsIntegerAndDateRegex() throws Exception {
        String pattern = "%d{yyyy-MM-dd}-%i.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new SimpleContext());

        String regex = fnp.toRegex();

        // generic regex for integer token
        assertTrue(regex.contains("\\d+"));
        // generic regex for date token – the exact form depends on DateTokenConverter,
        // but it must contain a digit class for the year, month and day.
        assertTrue(regex.matches(".*\\d{4}.*\\d{2}.*\\d{2}.*"));
    }

    @Test
    public void testPrimaryDateTokenConverterPresence() throws Exception {
        String pattern = "log-%d{yyyy-MM-dd}-%i.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, new SimpleContext());

        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull("Primary DateTokenConverter should be present", dtc);
        assertTrue("Primary DateTokenConverter must be marked as primary", dtc.isPrimary());

        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNotNull("IntegerTokenConverter should be present", itc);
        assertTrue(fnp.hasIntegerTokenCOnverter());
    }

    @Test
    public void testEqualsAndHashCode() {
        SimpleContext ctx = new SimpleContext();

        FileNamePattern p1 = new FileNamePattern("%i.log", ctx);
        FileNamePattern p2 = new FileNamePattern(" %i.log ", ctx); // note leading/trailing spaces
        FileNamePattern p3 = new FileNamePattern("%d{yyyy}.log", ctx);

        // p1 and p2 should be equal after trimming
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());

        // p3 is different
        assertNotEquals(p1, p3);
    }

    @Test
    public void testToStringReturnsOriginalPattern() {
        String rawPattern = "  %d{yyyy-MM-dd}-%i.log  ";
        FileNamePattern fnp = new FileNamePattern(rawPattern, new SimpleContext());

        // toString returns the trimmed version (because setPattern trims)
        assertEquals("%d{yyyy-MM-dd}-%i.log", fnp.toString());
    }

    @Test
    public void testPatternTrimming() {
        String raw = "   %i.log   ";
        FileNamePattern fnp = new FileNamePattern(raw, new SimpleContext());

        assertEquals("%i.log", fnp.getPattern());
    }

    @Test
    public void testEscapeRightParenthesisIsHandled() throws Exception {
        // The right parenthesis must be escaped so that the parser treats it as a literal.
        String pattern = "file)name-%i.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new SimpleContext());

        // Convert with an integer; the literal part should contain the ')'
        String result = fnp.convertInt(3);
        assertEquals("file)name-3.log", result);
    }

    @Test
    public void testConvertMultipleArgumentsIgnoresNonApplicableObjects() throws Exception {
        // pattern with both date and integer tokens
        String pattern = "%d{yyyy-MM-dd}-%i.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new SimpleContext());

        Date d = date("2020-01-01");
        String unrelated = "not-a-date-or-int";

        // Only the date should be applied; integer token will ignore the string argument.
        String result = fnp.convertMultipleArguments(d, unrelated);
        // integer part is missing because no Integer argument was supplied
        assertEquals("2020-01-01-.log", result);
    }

    // -----------------------------------------------------------------
    // Helper methods for readability (not part of the public test API)
    // -----------------------------------------------------------------
    private static String formatDate(Date d) {
        return new SimpleDateFormat("yyyy-MM-dd").format(d);
    }
}
