package ch.qos.logback.core.html;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link HTMLLayoutBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods (basic happy‑path tests)</li>
 *   <li>Edge‑case handling (null/invalid pattern, CSS builder, title handling, etc.)</li>
 *   <li>Exception scenarios (pattern parsing errors)</li>
 *   <li>Behaviour of protected helpers via a concrete subclass</li>
 * </ul>
 *
 * The test uses only the APIs that are present in the supplied source code.
 */
public class HTMLLayoutBaseTest {

    /**
     * Minimal {@link Context} implementation needed for the tests.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Simple {@link CssBuilder} that inserts a deterministic CSS fragment.
     */
    private static class SimpleCssBuilder implements CssBuilder {
        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append("<style>body{font-family:monospace;}</style>");
        }
    }

    /**
     * A very small {@link DynamicConverter} that simply returns a constant string.
     */
    private static class ConstantDynamicConverter extends DynamicConverter<String> {
        private final String value;

        ConstantDynamicConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            return value;
        }

        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }
        @Override public void setOptionList(List<String> optionList) { }
        @Override public String getFirstOption() { return null; }
        @Override public List<String> getOptionList() { return Collections.emptyList(); }
    }

    /**
     * Concrete subclass of {@link HTMLLayoutBase} used for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        TestHTMLLayout() {
            // default constructor – nothing to do
        }

        @Override
        public String doLayout(String event) {
            // not used in these tests
            return event;
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // Provide a default converter named "msg"
            Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
            map.put("msg", () -> new ConstantDynamicConverter("DEFAULT"));
            return map;
        }
    }

    private TestHTMLLayout layout;
    private SimpleContext context;

    @Before
    public void setUp() {
        layout = new TestHTMLLayout();
        context = new SimpleContext();
        layout.setContext(context);
        layout.setCssBuilder(new SimpleCssBuilder());
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Basic getter / setter tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPatternSetAndGet() {
        String pattern = "%msg%n";
        layout.setPattern(pattern);
        assertEquals(pattern, layout.getPattern());
    }

    @Test
    public void testTitleSetAndGet() {
        String newTitle = "My Log Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }

    @Test
    public void testCssBuilderSetAndGet() {
        CssBuilder builder = new SimpleCssBuilder();
        layout.setCssBuilder(builder);
        assertSame(builder, layout.getCssBuilder());
    }

    @Test
    public void testContentType() {
        assertEquals("text/html", layout.getContentType());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  start() – happy path (valid pattern)                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartWithValidPattern() throws Exception {
        // Simple pattern that resolves to the default "msg" converter
        layout.setPattern("%msg");
        layout.start();
        assertTrue(layout.isStarted());

        // After start, the head should be a non‑null converter
        assertNotNull(layout.head);
        // The converter should be a ConstantDynamicConverter (via the default map)
        assertTrue(layout.head instanceof ConstantDynamicConverter);
        assertEquals("DEFAULT", layout.head.convert("ignored"));
    }

    /* --------------------------------------------------------------------- */
    /* 3.  start() – pattern parsing error (invalid pattern)                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartWithInvalidPattern() {
        // An obviously malformed pattern – the parser will throw ScanException
        layout.setPattern("%invalid{");
        layout.start();

        // The layout must NOT be marked as started
        assertFalse(layout.isStarted());

        // head should stay null because compilation failed
        assertNull(layout.head);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  getEffectiveConverterMap – default map only                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEffectiveConverterMapUsesDefaultWhenContextEmpty() {
        layout.setPattern("%msg");
        Map<String, Supplier<DynamicConverter>> map = layout.getEffectiveConverterMap();

        assertNotNull(map);
        assertTrue(map.containsKey("msg"));
        // The supplier should produce a ConstantDynamicConverter with value "DEFAULT"
        DynamicConverter dc = map.get("msg").get();
        assertEquals("DEFAULT", dc.convert("any"));
    }

    /* --------------------------------------------------------------------- */
    /* 5.  getEffectiveConverterMap – context overrides default               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEffectiveConverterMapContextOverridesDefault() {
        // Put a custom supplier in the context map under the same key "msg"
        Supplier<DynamicConverter> ctxSupplier = () -> new ConstantDynamicConverter("FROM_CONTEXT");
        Map<String, Supplier<DynamicConverter>> ctxMap = new HashMap<>();
        ctxMap.put("msg", ctxSupplier);
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, ctxMap);

        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        assertNotNull(effective);
        assertTrue(effective.containsKey("msg"));
        // Context value must win over the default
        DynamicConverter dc = effective.get("msg").get();
        assertEquals("FROM_CONTEXT", dc.convert("any"));
    }

    /* --------------------------------------------------------------------- */
    /* 6.  getFileHeader – title and CSS are correctly inserted                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetFileHeaderContainsTitleAndCss() {
        String customTitle = "Custom Log Title";
        layout.setTitle(customTitle);
        layout.setPattern("%msg"); // pattern needed for start() to initialise cssBuilder usage
        layout.start();

        String header = layout.getFileHeader();

        assertTrue(header.contains("<title>" + customTitle + "</title>"));
        assertTrue(header.contains("<style>body{font-family:monospace;}</style>"));
        assertTrue(header.startsWith("<!DOCTYPE html"));
    }

    /* --------------------------------------------------------------------- */
    /* 7.  getPresentationHeader – builds header row from converters          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPresentationHeaderBuildsHeaderRow() {
        // Create a chain of two converters with distinguishable class names
        Converter<String> first = new Converter<String>() {
            @Override public String convert(String event) { return "A"; }
        };
        Converter<String> second = new Converter<String>() {
            @Override public String convert(String event) { return "B"; }
        };
        first.setNext(second);
        layout.head = first; // manually inject the chain

        String presHeader = layout.getPresentationHeader();

        // The header must contain a <tr class="header"> row with two <td> cells
        assertTrue(presHeader.contains("<tr class=\"header\">"));
        // Since the concrete class names are anonymous, computeConverterName will
        // fallback to the full class name (which contains "$"). We only assert that
        // two <td> elements are present.
        int tdCount = presHeader.split("<td ").length - 1;
        assertEquals(2, tdCount);
    }

    /* --------------------------------------------------------------------- */
    /* 8.  getPresentationFooter – simple closing tag                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPresentationFooter() {
        assertEquals("</table>", layout.getPresentationFooter());
    }

    /* --------------------------------------------------------------------- */
    /* 9.  getFileFooter – closing HTML tags                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetFileFooter() {
        String footer = layout.getFileFooter();
        assertTrue(footer.contains("</body>"));
        assertTrue(footer.contains("</html>"));
    }

    /* --------------------------------------------------------------------- */
    /* 10. computeConverterName – name extraction logic                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeConverterNameWithStandardSuffix() {
        // Use a concrete class whose simple name ends with "Converter"
        class SampleConverter extends Converter<String> {
            @Override public String convert(String event) { return ""; }
        }
        SampleConverter conv = new SampleConverter();
        String name = layout.computeConverterName(conv);
        assertEquals("Sample", name);
    }

    @Test
    public void testComputeConverterNameWithoutSuffix() {
        class OddName extends Converter<String> {
            @Override public String convert(String event) { return ""; }
        }
        OddName conv = new OddName();
        String name = layout.computeConverterName(conv);
        // No "Converter" substring – should return the full simple class name
        assertEquals("OddName", name);
    }

    /* --------------------------------------------------------------------- */
    /* 11. startNewTableIfLimitReached – table reset after limit               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartNewTableIfLimitReachedResetsWhenLimitReached() {
        // Force the counter to be just above the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sb = new StringBuilder();
        layout.head = null; // header row will be empty – that's fine for this test
        layout.startNewTableIfLimitReached(sb);

        // Counter must be reset to 0
        assertEquals(0L, layout.counter);
        // The StringBuilder must contain a closing </table> followed by a new <table>
        String result = sb.toString();
        assertTrue(result.contains("</table>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
    }

    /* --------------------------------------------------------------------- */
    /* 12. start() – ensures converters are started via ConverterUtil        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartInitialisesConverters() throws Exception {
        // Use a pattern that resolves to the default "msg" converter
        layout.setPattern("%msg");
        layout.start();

        // The head converter should be started – we verify this indirectly
        // by checking that calling convert on it does not throw.
        assertNotNull(layout.head);
        assertEquals("DEFAULT", layout.head.convert("ignored"));
    }

    /* --------------------------------------------------------------------- */
    /* 13. getEffectiveConverterMap – null default map handling               */
    /* --------------------------------------------------------------------- */

    private static class NoDefaultMapLayout extends HTMLLayoutBase<String> {
        @Override public String doLayout(String event) { return null; }
        @Override protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return null; // simulate subclass that provides no defaults
        }
    }

    @Test
    public void testEffectiveMapWhenDefaultIsNull() {
        NoDefaultMapLayout l = new NoDefaultMapLayout();
        l.setContext(context);
        // Put a single entry into the context map
        Map<String, Supplier<DynamicConverter>> ctxMap = new HashMap<>();
        ctxMap.put("ctxKey", () -> new ConstantDynamicConverter("CTX"));
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, ctxMap);

        Map<String, Supplier<DynamicConverter>> effective = l.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertTrue(effective.containsKey("ctxKey"));
    }
}
