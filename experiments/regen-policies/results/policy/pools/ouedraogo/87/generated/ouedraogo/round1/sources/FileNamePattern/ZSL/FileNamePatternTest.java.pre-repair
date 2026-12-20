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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Date;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link FileNamePattern}.
 *
 * The tests construct a minimal {@link Context} implementation (DummyContext)
 * so that the parsing and conversion logic can be exercised without pulling in
 * the full Logback runtime.
 *
 * All public methods of {@code FileNamePattern} are covered, including the
 * handling of literals, date tokens, integer tokens and the special
 * {@code convertMultipleArguments} logic.
 */
public class FileNamePatternTest {

    /** Very small stub implementation of {@link Context}. */
    private static class DummyContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    private final Context dummyContext = new DummyContext();

    @Test
    public void testPatternTrimmingAndToString() {
        FileNamePattern fnp = new FileNamePattern("   myPattern   ", dummyContext);
        assertEquals("myPattern", fnp.getPattern()); // spaces trimmed
        assertEquals("myPattern", fnp.toString());
    }

    @Test
    public void testEqualsAndHashCode() {
        FileNamePattern a = new FileNamePattern("pattern-%d{yyyy-MM-dd}.log", dummyContext);
        FileNamePattern b = new FileNamePattern("pattern-%d{yyyy-MM-dd}.log", dummyContext);
        FileNamePattern c = new FileNamePattern("different-%i.log", dummyContext);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertFalse(c.equals(a));
    }

    @Test
    public void testPrimaryDateTokenConverterPresence() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyyMMdd}.txt", dummyContext);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull("Primary DateTokenConverter should be present", dtc);
        assertTrue("Primary flag must be true", dtc.isPrimary());
    }

    @Test
    public void testIntegerTokenConverterPresenceAndHasMethod() {
        FileNamePattern fnp = new FileNamePattern("log-%i.log", dummyContext);
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNotNull("IntegerTokenConverter should be present", itc);
        assertTrue("hasIntegerTokenCOnverter should return true", fnp.hasIntegerTokenCOnverter());
    }

    @Test
    public void testConvertWithDateOnlyPattern() {
        // epoch date = 1970‑01‑01
        Date epoch = new Date(0L);
        FileNamePattern fnp = new FileNamePattern("file-%d{yyyyMMdd}.log", dummyContext);
        String result = fnp.convert(epoch);
        assertEquals("file-19700101.log", result);
    }

    @Test
    public void testConvertIntWithIntegerOnlyPattern() {
        FileNamePattern fnp = new FileNamePattern("file-%i.log", dummyContext);
        String result = fnp.convertInt(42);
        assertEquals("file-42.log", result);
    }

    @Test
    public void testConvertMultipleArgumentsMixedPattern() {
        // pattern: prefix-%i-%d{yyyyMMdd}.txt
        FileNamePattern fnp = new FileNamePattern("prefix-%i-%d{yyyyMMdd}.txt", dummyContext);
        Integer intVal = 7;
        Date date = new Date(0L);
        String other = "ignore";

        String result = fnp.convertMultipleArguments(other, intVal, date);
        // Expected order: literal "prefix-", integer (7), literal "-", date (19700101), literal ".txt"
        assertEquals("prefix-7-19700101.txt", result);
    }

    @Test
    public void testToRegexForFixedDate_WithDateObject() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyyMMdd}-%i.txt", dummyContext);
        Date epoch = new Date(0L);
        String regex = fnp.toRegexForFixedDate(epoch);
        // Expected: literal "log-", date string, literal "-",
        // integer placeholder "(\\d+)", literal ".txt"
        assertEquals("log-19700101-(\\d+).txt", regex);
    }

    @Test
    public void testToRegexForFixedDate_WithInstant() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyyMMdd}-%i.txt", dummyContext);
        Instant instant = Instant.ofEpochMilli(0L);
        String regex = fnp.toRegexForFixedDate(instant);
        assertEquals("log-19700101-(\\d+).txt", regex);
    }

    @Test
    public void testToRegexGeneral() {
        // This test checks that the generic regex contains the integer placeholder
        // and that the date part is expressed via the DateTokenConverter's own regex.
        FileNamePattern fnp = new FileNamePattern("app-%d{yyyy-MM-dd}-%i.log", dummyContext);
        String regex = fnp.toRegex();

        // The integer token should be represented by "\d+"
        assertThat(regex, containsString("\\d+"));
        // The date token should not be the concrete date string "1970-01-01"
        assertThat(regex, not(containsString("1970-01-01")));

        // The literal parts must be present unchanged
        assertThat(regex, startsWith("app-"));
        assertThat(regex, endsWith(".log"));
    }

    @Test
    public void testPatternWithRightParenthesisEscaping() {
        // The pattern contains a literal right parenthesis that must be escaped for parsing.
        FileNamePattern fnp = new FileNamePattern("file-).%i.log", dummyContext);
        // Conversion should succeed and treat the ')' as a literal.
        String result = fnp.convertInt(3);
        assertEquals("file-).3.log", result);
    }

    @Test
    public void testSetPatternNullDoesNotThrow() {
        FileNamePattern fnp = new FileNamePattern("%i.log", dummyContext);
        // Explicitly call setPattern with null (via reflection) to ensure no NPE.
        // Since setPattern is package‑private, we invoke it through the public API
        // by constructing a new instance with a null argument.
        FileNamePattern fnp2 = new FileNamePattern(null, dummyContext);
        assertNull(fnp2.getPattern());
    }

    @Test
    public void testHashCodeConsistencyAfterPatternChange() {
        FileNamePattern fnp = new FileNamePattern("a-%i.log", dummyContext);
        int originalHash = fnp.hashCode();

        // Create another instance with a different pattern
        FileNamePattern fnpDiff = new FileNamePattern("b-%i.log", dummyContext);
        assertNotEquals(originalHash, fnpDiff.hashCode());
    }
}
