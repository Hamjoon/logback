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
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileNamePattern}.
 *
 * The tests cover:
 * <ul>
 *   <li>construction & parsing</li>
 *   <li>pattern handling (trim, escape)</li>
 *   <li>equality, hashCode and toString</li>
 *   <li>accessors for the embedded converters</li>
 *   <li>conversion methods (single, int, multiple arguments)</li>
 *   <li>regex generation (general, fixed date, fixed instant)</li>
 * </ul>
 *
 * A tiny {@link SimpleContext} implementation is provided so that the
 * {@code FileNamePattern} can be instantiated without pulling the whole
 * Logback runtime.
 */
public class FileNamePatternTest {

    /* --------------------------------------------------------------------- */
    /*  Simple Context implementation – only the methods needed by the      */
    /*  class under test are given sensible defaults.                       */
    /* --------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private static final Context CONTEXT = new SimpleContext();

    /* --------------------------------------------------------------------- */
    /*  Helper constants                                                    */
    /* --------------------------------------------------------------------- */
    private static final String PATTERN_WITH_DATE_AND_INT = "logs/app-%d{yyyy-MM-dd}_%i.log";
    private static final String PATTERN_WITH_ONLY_DATE = "logs/app-%d{yyyy-MM-dd}.log";
    private static final String PATTERN_WITH_SPACE = "  logs/space-%d{yyyy-MM-dd}.log  ";
    private static final String PATTERN_WITH_RIGHT_PAREN = "logs/app-%d{yyyy-MM-dd)}.log";

    /* --------------------------------------------------------------------- */
    /*  Construction & basic pattern handling                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConstructionAndPatternTrimming() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_SPACE, CONTEXT);
        // trailing/leading spaces must be trimmed
        assertEquals("logs/space-%d{yyyy-MM-dd}.log", f.getPattern());
    }

    @Test
    public void testEscapeRightParenthesis() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_RIGHT_PAREN, CONTEXT);
        // internal method is package‑private; we invoke it via reflection
        String escaped = invokeEscapeRightParantesis(f, PATTERN_WITH_RIGHT_PAREN);
        assertEquals("logs/app-%d{yyyy-MM-dd\\)}.log", escaped);
    }

    /* --------------------------------------------------------------------- */
    /*  toString, equals, hashCode                                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringEqualsAndHashCode() {
        FileNamePattern f1 = new FileNamePattern(PATTERN_WITH_DATE_AND_INT, CONTEXT);
        FileNamePattern f2 = new FileNamePattern(PATTERN_WITH_DATE_AND_INT, CONTEXT);
        FileNamePattern f3 = new FileNamePattern(PATTERN_WITH_ONLY_DATE, CONTEXT);

        assertEquals(PATTERN_WITH_DATE_AND_INT, f1.toString());

        assertTrue(f1.equals(f2));
        assertTrue(f2.equals(f1));
        assertFalse(f1.equals(f3));

        assertEquals(f1.hashCode(), f2.hashCode());
        assertNotEquals(f1.hashCode(), f3.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  Primary DateTokenConverter & IntegerTokenConverter                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetPrimaryDateTokenConverter() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_DATE_AND_INT, CONTEXT);
        DateTokenConverter<Object> dtc = f.getPrimaryDateTokenConverter();
        assertNotNull(dtc);
        assertTrue(dtc.isPrimary());
    }

    @Test
    public void testGetIntegerTokenConverterAndHasMethod() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_DATE_AND_INT, CONTEXT);
        IntegerTokenConverter itc = f.getIntegerTokenConverter();
        assertNotNull(itc);
        assertTrue(f.hasIntegerTokenCOnverter());

        FileNamePattern fNoInt = new FileNamePattern(PATTERN_WITH_ONLY_DATE, CONTEXT);
        assertNull(fNoInt.getIntegerTokenConverter());
        assertFalse(fNoInt.hasIntegerTokenCOnverter());
    }

    /* --------------------------------------------------------------------- */
    /*  Single‑object conversion (Object, int)                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConvertWithDateAndInt() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_DATE_AND_INT, CONTEXT);
        Date epoch = new Date(0L); // 1970‑01‑01
        Integer i = 7;

        // The convert method concatenates the result of each converter.
        // For the date we expect the default pattern "1970-01-01".
        String result = f.convert(new Object[]{epoch, i}); // using var‑args overload
        // The format produced by DateTokenConverter for the default pattern is
        // "1970-01-01".  IntegerTokenConverter simply prints the integer.
        assertEquals("logs/app-1970-01-01_7.log", result);
    }

    @Test
    public void testConvertIntDelegatesToConvert() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_ONLY_DATE, CONTEXT);
        // convertInt should treat the int as a generic Object for the internal
        // conversion chain (there is no %i token, so the integer is ignored).
        String viaInt = f.convertInt(42);
        String viaObject = f.convert(42);
        assertEquals(viaObject, viaInt);
    }

    /* --------------------------------------------------------------------- */
    /*  convertMultipleArguments – MonoTypedConverter handling               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConvertMultipleArguments() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_DATE_AND_INT, CONTEXT);
        Date epoch = new Date(0L);
        Integer i = 3;
        String other = "ignored";

        // Provide a mixed list; only the Date and Integer should be used.
        String result = f.convertMultipleArguments(epoch, i, other);
        assertEquals("logs/app-1970-01-01_3.log", result);
    }

    /* --------------------------------------------------------------------- */
    /*  Regex generation – generic                                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToRegexGeneral() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_DATE_AND_INT, CONTEXT);
        String regex = f.toRegex();

        // The regex must contain a literal ".log" suffix, a date‑regex part
        // (produced by DateTokenConverter) and a \"\\d+\" part for the integer.
        assertTrue(regex.endsWith("\\.log"));
        assertTrue(regex.contains("\\d+")); // integer placeholder
        // The date part for pattern yyyy‑MM‑dd is typically "\\d{4}-\\d{2}-\\d{2}"
        assertTrue(regex.matches(".*\\\\d\\{4\\}\\\\-\\\\d\\{2\\}\\\\-\\\\d\\{2\\}.*"));
    }

    /* --------------------------------------------------------------------- */
    /*  Regex generation – fixed Date                                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToRegexForFixedDate() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_DATE_AND_INT, CONTEXT);
        Date epoch = new Date(0L);
        String regex = f.toRegexForFixedDate(epoch);

        // The date portion should be replaced by the literal "1970-01-01"
        assertTrue(regex.startsWith("logs/app-1970-01-01_"));
        // The integer part stays as a capturing group
        assertTrue(regex.endsWith("(\\d+)\\.log"));
    }

    /* --------------------------------------------------------------------- */
    /*  Regex generation – fixed Instant                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToRegexForFixedInstant() {
        FileNamePattern f = new FileNamePattern(PATTERN_WITH_DATE_AND_INT, CONTEXT);
        Instant epoch = Instant.ofEpochMilli(0L);
        String regex = f.toRegexForFixedDate(epoch);

        // Same expectations as for the Date version
        assertTrue(regex.startsWith("logs/app-1970-01-01_"));
        assertTrue(regex.endsWith("(\\d+)\\.log"));
    }

    /* --------------------------------------------------------------------- */
    /*  Utility – invoke the package‑private escapeRightParantesis method   */
    /* --------------------------------------------------------------------- */
    private static String invokeEscapeRightParantesis(FileNamePattern f, String pattern) {
        try {
            java.lang.reflect.Method m = FileNamePattern.class.getDeclaredMethod("escapeRightParantesis", String.class);
            m.setAccessible(true);
            return (String) m.invoke(f, pattern);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
