package ch.qos.logback.core.html;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.html.CssBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link HTMLLayoutBase}.
 * The tests use a concrete subclass that supplies the abstract method
 * {@code getDefaultConverterMap()} and creates a minimal {@link Context}
 * implementation.
 */
public class HTMLLayoutBaseTest {

    /**
     * Minimal {@link Context} implementation used only for the tests that need
     * a context.  All methods not required for the test are implemented as
     * no‑ops or simple stubs.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Simple {@link CssBuilder} that appends a known marker so the test can
     * verify that the builder was invoked.
     */
    private static class TestCssBuilder implements CssBuilder {
        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append("/*test-css*/");
        }
    }

    /**
     * Concrete subclass of {@link HTMLLayoutBase} that supplies a trivial
     * default converter map.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return a map with a single entry; the value is irrelevant for the
            // tests that do not invoke the parser.
            Map<String, String> map = new HashMap<>();
            map.put("dummy", DummyConverter.class.getName());
            return map;
        }
    }

    /**
     * Dummy {@link Converter} implementation used to build a converter chain
     * for {@code getPresentationHeader()} tests.
     */
    private static class FirstConverter extends Converter<Object> {
        @Override public String convert(Object event) { return "first"; }
    }

    private static class SecondConverter extends Converter<Object> {
        @Override public String convert(Object event) { return "second"; }
    }

    /**
     * Dummy converter class whose name does NOT contain the word “Converter”.
     * Used to verify that {@code computeConverterName()} returns the full class
     * name when the suffix is missing.
     */
    private static class NoSuffix extends Converter<Object> {
        @Override public String convert(Object event) { return "nosuffix"; }
    }

    /*** 1. Pattern getter / setter ***/
    @Test
    public void patternSetAndGet() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%msg %level");
        assertEquals("%msg %level", layout.getPattern());
    }

    /*** 2. Title getter / setter ***/
    @Test
    public void titleSetAndGet() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("My Log");
        assertEquals("My Log", layout.getTitle());
    }

    /*** 3. Content type ***/
    @Test
    public void contentTypeIsHtml() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("text/html", layout.getContentType());
    }

    /*** 4. File header contains DOCTYPE, title and CSS ***/
    @Test
    public void fileHeaderIncludesDoctypeTitleAndCss() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("Header Test");
        layout.setCssBuilder(new TestCssBuilder());

        String header = layout.getFileHeader();

        // Verify DOCTYPE presence
        assertTrue(header.contains("<!DOCTYPE html"));
        // Verify title is correctly inserted
        assertTrue(header.contains("<title>Header Test</title>"));
        // Verify CSS builder contribution
        assertTrue(header.contains("/*test-css*/"));
        // Verify that the header ends with the opening <body> tag
        assertTrue(header.endsWith("<body>" + CoreConstants.LINE_SEPARATOR));
    }

    /*** 5. Presentation header builds a table header row from converters ***/
    @Test
    public void presentationHeaderBuildsHeaderRowFromConverters() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Build a chain: FirstConverter -> SecondConverter -> NoSuffix
        FirstConverter first = new FirstConverter();
        SecondConverter second = new SecondConverter();
        NoSuffix third = new NoSuffix();

        first.setNext(second);
        second.setNext(third);
        layout.head = first; // directly assign protected field

        String presHeader = layout.getPresentationHeader();

        // The header must start with an <hr/> line
        assertTrue(presHeader.startsWith("<hr/>"));
        // It must contain a <table> opening tag
        assertTrue(presHeader.contains("<table cellspacing=\"0\">"));
        // Verify that a header row <tr class="header"> is present
        assertTrue(presHeader.contains("<tr class=\"header\">"));
        // Verify that each converter contributed a <td> with the expected class/name
        // computeConverterName strips the "Converter" suffix
        assertTrue(presHeader.contains("<td class=\"First\">First</td>"));
        assertTrue(presHeader.contains("<td class=\"Second\">Second</td>"));
        // For the class without the suffix the full class name should be used
        assertTrue(presHeader.contains("<td class=\"NoSuffix\">NoSuffix</td>"));
    }

    /*** 6. Presentation footer ***/
    @Test
    public void presentationFooterIsClosingTableTag() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("</table>", layout.getPresentationFooter());
    }

    /*** 7. File footer ***/
    @Test
    public void fileFooterClosesHtml() {
        TestHTMLLayout layout = new TestHTMLLayout();
        String footer = layout.getFileFooter();
        assertTrue(footer.contains("</body></html>"));
        // The footer should start with a line separator (as per implementation)
        assertTrue(footer.startsWith(CoreConstants.LINE_SEPARATOR));
    }

    /*** 8. Effective converter map merges default and context maps ***/
    @Test
    public void effectiveConverterMapMergesDefaultAndContext() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Default map contains "dummy" -> DummyConverter
        Map<String, String> defaultMap = layout.getDefaultConverterMap();
        assertEquals(DummyConverter.class.getName(), defaultMap.get("dummy"));

        // Create a context with its own map that overrides "dummy" and adds "extra"
        SimpleContext ctx = new SimpleContext();
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("dummy", "ContextOverride");
        contextMap.put("extra", "ExtraValue");
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);
        layout.setContext(ctx);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // Context overrides default
        assertEquals("ContextOverride", effective.get("dummy"));
        // Context entry is present
        assertEquals("ExtraValue", effective.get("extra"));
        // No other unexpected entries
        assertEquals(2, effective.size());
    }

    /*** 9. startNewTableIfLimitReached resets counter and inserts new table ***/
    @Test
    public void startNewTableIfLimitReachedResetsCounterAndAddsTable() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Build a simple converter chain so that a header row can be generated
        FirstConverter first = new FirstConverter();
        layout.head = first;

        // Force counter to the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;

        StringBuilder sb = new StringBuilder();
        sb.append("<table cellspacing=\"0\">"); // existing table start
        layout.startNewTableIfLimitReached(sb);

        // Counter must be reset
        assertEquals(0L, layout.counter);
        // The string builder should now contain a closing </table> followed by a new opening <table>
        String result = sb.toString();
        assertTrue(result.contains("</table>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
        // After the new table start, a header row must be present
        assertTrue(result.contains("<tr class=\"header\">"));
    }

    /*** 10. computeConverterName handles names with and without the "Converter" suffix ***/
    @Test
    public void computeConverterNameStripsSuffixWhenPresent() {
        TestHTMLLayout layout = new TestHTMLLayout();

        FirstConverter fc = new FirstConverter();
        // Class name is "FirstConverter", expected result "First"
        assertEquals("First", layout.computeConverterName(fc));

        NoSuffix ns = new NoSuffix();
        // Class name does not contain the suffix, expected full name
        assertEquals("NoSuffix", layout.computeConverterName(ns));
    }

    /**
     * Dummy converter class used only to populate the default map.
     */
    public static class DummyConverter extends Converter<Object> {
        @Override public String convert(Object event) { return "dummy"; }
    }
}
