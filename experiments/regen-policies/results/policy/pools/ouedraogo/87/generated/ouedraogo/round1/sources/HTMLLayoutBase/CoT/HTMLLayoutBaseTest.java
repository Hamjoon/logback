package ch.qos.logback.core.html;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.html.CssBuilder;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Concrete subclass of {@link HTMLLayoutBase} used only for testing.
 */
class TestHTMLLayout extends HTMLLayoutBase<Object> {

    @Override
    protected Map<String, String> getDefaultConverterMap() {
        return Collections.emptyMap();
    }

    @Override
    public String doLayout(Object event) {
        return "";
    }
}

/**
 * Minimal {@link Converter} implementation that simply forwards to the next
 * converter (if any) and whose class name ends with "Converter" so that
 * {@link HTMLLayoutBase#computeConverterName(Converter)} can be exercised.
 */
class DummyConverter extends Converter<Object> {
    @Override
    public String convert(Object event) {
        return "";
    }
}

/**
 * A {@link Converter} whose simple class name does **not** contain the word
 * “Converter”. Used to test the fallback path of
 * {@link HTMLLayoutBase#computeConverterName(Converter)}.
 */
class SimpleName extends Converter<Object> {
    @Override
    public String convert(Object event) {
        return "";
    }
}

/**
 * Simple {@link CssBuilder} that appends a known CSS fragment.
 */
class TestCssBuilder implements CssBuilder {
    @Override
    public void addCss(StringBuilder sbuf) {
        sbuf.append("<style>.test{color:red;}</style>");
    }
}

/**
 * Very small stub implementation of {@link Context}. Only the methods required
 * for the tests are provided.
 */
class StubContext implements Context {

    private final Map<String, Object> objects = new HashMap<>();

    @Override
    public Object getObject(String key) {
        return objects.get(key);
    }

    @Override
    public void putObject(String key, Object value) {
        objects.put(key, value);
    }

    // -----------------------------------------------------------------
    // The remaining methods are not needed for the unit tests and therefore
    // return default values or throw UnsupportedOperationException.
    // -----------------------------------------------------------------
    @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
    @Override public String getProperty(String key) { return null; }
    @Override public void putProperty(String key, String value) { }
    @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
    @Override public String getName() { return null; }
    @Override public void setName(String name) { }
    @Override public long getBirthTime() { return 0L; }
    @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
    @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
    @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
    @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
    @Override public void register(LifeCycle component) { }
    @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
    @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
    @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
    @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
    @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
}

/**
 * Unit tests for {@link HTMLLayoutBase}.
 */
public class HTMLLayoutBaseTest {

    private TestHTMLLayout layout;
    private StubContext context;

    @Before
    public void setUp() {
        layout = new TestHTMLLayout();
        context = new StubContext();
        layout.setContext(context);
        layout.setCssBuilder(new TestCssBuilder());
    }

    // -----------------------------------------------------------------
    // 1. Public API extraction (for documentation / sanity)
    // -----------------------------------------------------------------
    // The public methods of HTMLLayoutBase are:
    //   void setPattern(String)
    //   String getPattern()
    //   CssBuilder getCssBuilder()
    //   void setCssBuilder(CssBuilder)
    //   void start()
    //   Map<String,String> getEffectiveConverterMap()
    //   void setTitle(String)
    //   String getTitle()
    //   String getContentType()
    //   String getFileHeader()
    //   String getPresentationHeader()
    //   String getPresentationFooter()
    //   String getFileFooter()
    //   void startNewTableIfLimitReached(StringBuilder)
    //   String computeConverterName(Converter<E>)

    // -----------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------
    @Test
    public void testPatternGetterSetter() {
        String pat = "%d %level %msg%n";
        layout.setPattern(pat);
        assertEquals(pat, layout.getPattern());
    }

    @Test
    public void testTitleGetterSetter() {
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }

    @Test
    public void testCssBuilderGetterSetter() {
        CssBuilder builder = new TestCssBuilder();
        layout.setCssBuilder(builder);
        assertSame(builder, layout.getCssBuilder());
    }

    @Test
    public void testContentType() {
        assertEquals("text/html", layout.getContentType());
    }

    @Test
    public void testFileHeaderContainsDoctypeTitleAndCss() {
        layout.setTitle("TestTitle");
        String header = layout.getFileHeader();

        // Doctype line must be present
        assertTrue(header.contains("<!DOCTYPE html"));
        // Title must be exactly the one we set
        assertTrue(header.contains("<title>TestTitle</title>"));
        // Css added by TestCssBuilder must be present
        assertTrue(header.contains("<style>.test{color:red;}</style>"));
        // Header must end with opening <body> tag
        assertTrue(header.trim().endsWith("<body>"));
    }

    @Test
    public void testPresentationHeaderStructure() {
        // Provide a dummy head chain to make the header row non‑empty
        DummyConverter c1 = new DummyConverter();
        DummyConverter c2 = new DummyConverter();
        c1.setNext(c2);
        layout.head = c1; // package‑private access is allowed inside test (same package)

        String presHeader = layout.getPresentationHeader();

        // Should contain the opening <table> tag and a <tr class="header">
        assertTrue(presHeader.contains("<table"));
        assertTrue(presHeader.contains("<tr class=\"header\">"));
        // Header cells should contain the converter names (Dummy)
        assertTrue(presHeader.contains("<td class=\"Dummy\">"));
        assertTrue(presHeader.contains("</table>"));
    }

    @Test
    public void testPresentationFooter() {
        assertEquals("</table>", layout.getPresentationFooter());
    }

    @Test
    public void testFileFooter() {
        String footer = layout.getFileFooter();
        assertTrue(footer.contains("</body></html>"));
    }

    // -----------------------------------------------------------------
    // 3. Edge cases and exception handling
    // -----------------------------------------------------------------
    @Test
    public void testEffectiveConverterMapMergesDefaultAndContext() {
        // Default map (empty) + context map (non‑empty) -> result contains context entries
        Map<String, String> ctxMap = new HashMap<>();
        ctxMap.put("foo", "bar");
        ctxMap.put("baz", "qux");
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        assertEquals(2, effective.size());
        assertEquals("bar", effective.get("foo"));
        assertEquals("qux", effective.get("baz"));
    }

    @Test
    public void testEffectiveConverterMapContextOverridesDefault() {
        // Provide both default and context maps where context overrides a key
        layout = new TestHTMLLayout() {
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                Map<String, String> m = new HashMap<>();
                m.put("key", "default");
                m.put("onlyDefault", "value");
                return m;
            }
        };
        layout.setContext(context);
        layout.setCssBuilder(new TestCssBuilder());

        Map<String, String> ctxMap = new HashMap<>();
        ctxMap.put("key", "overridden");
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        assertEquals(2, effective.size());
        assertEquals("overridden", effective.get("key"));
        assertEquals("value", effective.get("onlyDefault"));
    }

    @Test
    public void testComputeConverterNameWithConverterSuffix() {
        DummyConverter conv = new DummyConverter();
        String name = layout.computeConverterName(conv);
        // "DummyConverter" -> "Dummy"
        assertEquals("Dummy", name);
    }

    @Test
    public void testComputeConverterNameWithoutConverterSuffix() {
        SimpleName conv = new SimpleName();
        String name = layout.computeConverterName(conv);
        // class name is exactly "SimpleName"
        assertEquals("SimpleName", name);
    }

    @Test
    public void testStartNewTableIfLimitReached() {
        // Force counter to reach the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sb = new StringBuilder();
        layout.head = new DummyConverter(); // ensure header row can be built

        layout.startNewTableIfLimitReached(sb);

        // Counter must be reset
        assertEquals(0, layout.counter);
        // The sb should contain the closing </table> of the old table,
        // a new <table> start and a header row.
        String result = sb.toString();
        assertTrue(result.contains("</table>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
        assertTrue(result.contains("<tr class=\"header\">"));
    }

    @Test
    public void testStartHandlesInvalidPatternGracefully() {
        // Provide a pattern that will cause the Parser to throw ScanException.
        // The real Parser throws ScanException for a null pattern, so we use that.
        layout.setPattern(null);
        // The start method catches ScanException and should not mark the layout as started.
        layout.start();
        assertFalse(layout.isStarted());
    }

    // -----------------------------------------------------------------
    // 4. Integration style test for start() with a valid simple pattern
    // -----------------------------------------------------------------
    @Test
    public void testStartWithValidPatternInitialisesHead() throws Exception {
        // A very simple pattern that the real Parser can handle.
        // "%msg" is a known conversion word in the default map.
        layout.setPattern("%msg");
        layout.start();

        // After a successful start the layout must be marked as started
        assertTrue(layout.isStarted());
        // head should be non‑null
        assertNotNull(layout.head);
    }
}
