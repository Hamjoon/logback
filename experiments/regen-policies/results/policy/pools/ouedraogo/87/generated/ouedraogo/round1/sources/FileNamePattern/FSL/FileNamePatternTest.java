package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.time.Instant;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Minimal {@link Context} implementation used only for the purpose of these
 * unit‑tests. All methods return harmless defaults.
 */
class SimpleContext implements Context {

    @Override public StatusManager getStatusManager() { return null; }
    @Override public Object getObject(String key) { return null; }
    @Override public void putObject(String key, Object value) {}
    @Override public String getProperty(String key) { return null; }
    @Override public void putProperty(String key, String value) {}
    @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
    @Override public String getName() { return "test"; }
    @Override public void setName(String name) {}
    @Override public long getBirthTime() { return System.currentTimeMillis(); }
    @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
    @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
    @Override public ExecutorService getExecutorService() { return null; }
    @Override public void register(LifeCycle component) {}
    @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
    @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
    @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
    @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
}

/**
 * Comprehensive JUnit‑4 test suite for {@link FileNamePattern}.
 */
public class FileNamePatternTest {

    private final Context context = new SimpleContext();

    /**
     * Verify that the constructor trims trailing/leading spaces and that the
     * {@code toString()} method returns the trimmed pattern.
     */
    @Test
    public void patternTrimmingAndToString() {
        FileNamePattern fnp = new FileNamePattern("  %d{yyyy-MM-dd}.log  ", context);
        assertEquals("%d{yyyy-MM-dd}.log", fnp.getPattern());
        assertEquals("%d{yyyy-MM-dd}.log", fnp.toString());
    }

    /**
     * Equality and hash‑code contracts.
     */
    @Test
    public void equalsAndHashCode() {
        FileNamePattern a = new FileNamePattern("%d{yyyy}.log", context);
        FileNamePattern b = new FileNamePattern("%d{yyyy}.log", context);
        FileNamePattern c = new FileNamePattern("%i.log", context);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertFalse(a.equals(c));
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    /**
     * Retrieval of the primary {@link DateTokenConverter}.
     */
    @Test
    public void primaryDateTokenConverter() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc);
        assertTrue(dtc.isPrimary());
    }

    /**
     * Retrieval of the {@link IntegerTokenConverter}.
     */
    @Test
    public void integerTokenConverter() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", context);
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNotNull(itc);
        assertTrue(fnp.hasIntegerTokenCOnverter());
    }

    /**
     * Simple conversion when only an integer token is present.
     */
    @Test
    public void convertIntSimplePattern() {
        FileNamePattern fnp = new FileNamePattern("%i.log", context);
        String result = fnp.convertInt(42);
        assertEquals("42.log", result);
        // convert(Object) should delegate to the same logic
        assertEquals(result, fnp.convert(42));
    }

    /**
     * Conversion of a mixed pattern with a {@link Date} and an {@link Integer}
     * using {@code convertMultipleArguments}.
     */
    @Test
    public void convertMultipleArgumentsMixed() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", context);
        Date epoch = new Date(0L); // 1970‑01‑01 UTC
        String out = fnp.convertMultipleArguments(epoch, 7);
        assertEquals("1970-01-01.7.log", out);
    }

    /**
     * {@code toRegex()} must contain a literal part (the ".log") and a generic
     * integer placeholder. The exact date regex is implementation specific,
     * therefore we only assert the presence of the expected fragments.
     */
    @Test
    public void toRegexContainsExpectedFragments() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", context);
        String regex = fnp.toRegex();
        assertTrue("regex should contain literal .log", regex.endsWith("\\.log"));
        assertTrue("regex should contain a generic integer placeholder", regex.contains("\\d+"));
    }

    /**
     * Fixed‑date regex – the date portion is rendered as a concrete string,
     * while the integer token becomes a capturing group.
     */
    @Test
    public void toRegexForFixedDateWithDateObject() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", context);
        Date epoch = new Date(0L);
        String regex = fnp.toRegexForFixedDate(epoch);
        assertEquals("1970-01-01.(\\d+)\\.log", regex);
    }

    /**
     * Fixed‑date regex using an {@link Instant}.
     */
    @Test
    public void toRegexForFixedDateWithInstant() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", context);
        Instant instant = Instant.ofEpochMilli(0L);
        String regex = fnp.toRegexForFixedDate(instant);
        assertEquals("1970-01-01.(\\d+)\\.log", regex);
    }

    /**
     * Verify that {@code escapeRightParantesis} correctly escapes a right
     * parenthesis in the original pattern.
     */
    @Test
    public void escapeRightParenthesis() throws Exception {
        // The pattern contains a literal ')', which must be escaped for parsing.
        String pattern = "prefix)suffix";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        // Use reflection to invoke the private helper method.
        java.lang.reflect.Method m = FileNamePattern.class.getDeclaredMethod("escapeRightParantesis", String.class);
        m.setAccessible(true);
        String escaped = (String) m.invoke(fnp, pattern);
        assertEquals("prefix\\)suffix", escaped);
    }
}
