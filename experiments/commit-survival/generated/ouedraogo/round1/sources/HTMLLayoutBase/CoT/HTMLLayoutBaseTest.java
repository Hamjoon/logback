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
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Concrete test implementation of the abstract {@link HTMLLayoutBase}.
 * Provides a minimal {@code getDefaultConverterMap()} implementation.
 */
class TestHTMLLayout extends HTMLLayoutBase<Object> {

    /** Simple map with a single entry – sufficient for the tests. */
    @Override
    protected Map<String, String> getDefaultConverterMap() {
        Map<String, String> map = new HashMap<>();
        map.put("msg", "ch.qos.logback.core.pattern.IdentityConverter");
        return map;
    }

    /** Helper to set the internal {@code counter} for table‑limit tests. */
    void setCounter(long value) {
        this.counter = value;
    }

    /** Helper to expose the protected {@code head} field. */
    void setHead(Converter<Object> head) {
        this.head = head;
    }
}

/** Minimal {@link CssBuilder} implementation that adds a known CSS fragment. */
class SimpleCssBuilder implements CssBuilder {
    @Override
    public void addCss(StringBuilder sbuf) {
        sbuf.append("<style>.test{color:red;}</style>");
    }
}

/** Simple {@link Converter} implementation used in header‑row tests. */
class SimpleConverter extends Converter<Object> {
    private Converter<Object> next;

    @Override
    public String convert(Object event) {
        return "simple";
    }

    @Override
    public void setNext(Converter<Object> next) {
        this.next = next;
    }

    @Override
    public Converter<Object> getNext() {
        return next;
    }
}

/** Another {@link Converter} whose class name does NOT contain the word “Converter”. */
class Plain extends Converter<Object> {
    private Converter<Object> next;

    @Override
    public String convert(Object event) {
        return "plain";
    }

    @Override
    public void setNext(Converter<Object> next) {
        this.next = next;
    }

    @Override
    public Converter<Object> getNext() {
        return next;
    }
}

/** Test suite for {@link HTMLLayoutBase}. */
public class HTMLLayoutBaseTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  Public accessor methods                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPatternAccessors() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertNull(layout.getPattern());

        String pattern = "%msg%n";
        layout.setPattern(pattern);
        assertEquals(pattern, layout.getPattern());
    }

    @Test
    public void testTitleAccessors() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("Logback Log Messages", layout.getTitle());

        String newTitle = "My Test Log";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }

    @Test
    public void testCssBuilderAccessors() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertNull(layout.getCssBuilder());

        SimpleCssBuilder cssBuilder = new SimpleCssBuilder();
        layout.setCssBuilder(cssBuilder);
        assertSame(cssBuilder, layout.getCssBuilder());
    }

    @Test
    public void testContentType() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("text/html", layout.getContentType());
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  getEffectiveConverterMap                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEffectiveConverterMap_NoContext() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // No context set – only default map should be present
        Map<String, String> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertTrue(effective.containsKey("msg"));
    }

    @Test
    public void testEffectiveConverterMap_WithContextOverrides() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Create a minimal Context implementation that returns a map via getObject
        Context ctx = new Context() {
            private final Map<String, Object> objects = new HashMap<>();

            {
                Map<String, String> ctxMap = new HashMap<>();
                ctxMap.put("msg", "custom.converter");
                objects.put(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);
            }

            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return objects.get(key); }
            @Override public void putObject(String key, Object value) { objects.put(key, value); }
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0L; }
            @Override public Object getConfigurationLock() { return null; }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };

        layout.setContext(ctx);
        Map<String, String> effective = layout.getEffectiveConverterMap();

        // Context map should override the default entry
        assertEquals(1, effective.size());
        assertEquals("custom.converter", effective.get("msg"));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Header / Footer generation                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFileHeader_IncludesCssAndTitle() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("Test Title");
        layout.setCssBuilder(new SimpleCssBuilder());

        String header = layout.getFileHeader();

        assertTrue(header.contains("<title>Test Title</title>"));
        assertTrue(header.contains("<style>.test{color:red;}</style>"));
        assertTrue(header.startsWith("<!DOCTYPE html"));
        assertTrue(header.endsWith("<body>" + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testFileFooter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        String footer = layout.getFileFooter();
        assertEquals(CoreConstants.LINE_SEPARATOR + "</body></html>", footer);
    }

    @Test
    public void testPresentationHeader_ContainsTableAndDate() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // Build a trivial head chain so that header row is not empty
        SimpleConverter conv = new SimpleConverter();
        layout.setHead(conv);

        String presHeader = layout.getPresentationHeader();
        assertTrue(presHeader.contains("<hr/>"));
        assertTrue(presHeader.contains("<table cellspacing=\"0\">"));
        assertTrue(presHeader.contains("<tr class=\"header\">"));
        // The column header should be the converter name ("Simple")
        assertTrue(presHeader.contains("<td class=\"Simple\">Simple</td>"));
    }

    @Test
    public void testPresentationFooter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("</table>", layout.getPresentationFooter());
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  computeConverterName edge cases                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeConverterName_WithSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();
        SimpleConverter conv = new SimpleConverter();
        String name = layout.computeConverterName(conv);
        // Class name is "SimpleConverter" → expected "Simple"
        assertEquals("Simple", name);
    }

    @Test
    public void testComputeConverterName_WithoutSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();
        Plain plain = new Plain();
        String name = layout.computeConverterName(plain);
        // Class name is "Plain" → unchanged
        assertEquals("Plain", name);
    }

    @Test
    public void testComputeConverterName_MultipleOccurrences() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // Create an anonymous class whose simple name contains "Converter" twice
        class FooConverterBarConverter extends Converter<Object> {
            @Override public String convert(Object event) { return null; }
        }
        FooConverterBarConverter conv = new FooConverterBarConverter();
        String name = layout.computeConverterName(conv);
        // First occurrence determines the cut-off: "Foo"
        assertEquals("Foo", name);
    }

    /* ---------------------------------------------------------------------- */
    /*  5.  startNewTableIfLimitReached – table‑splitting logic                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStartNewTableIfLimitReached_NoSplit() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setCounter(CoreConstants.TABLE_ROW_LIMIT - 1);
        StringBuilder sbuf = new StringBuilder();
        layout.startNewTableIfLimitReached(sbuf);
        // No new table tags should be added
        assertEquals(0, sbuf.length());
    }

    @Test
    public void testStartNewTableIfLimitReached_WithSplit() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Prepare a simple head chain so that a header row can be generated
        SimpleConverter head = new SimpleConverter();
        layout.setHead(head);

        layout.setCounter(CoreConstants.TABLE_ROW_LIMIT);
        StringBuilder sbuf = new StringBuilder();
        layout.startNewTableIfLimitReached(sbuf);

        // After splitting, the counter must be reset
        assertEquals(0, layout.counter);

        String result = sbuf.toString();
        // Verify that the old table is closed and a new one opened
        assertTrue(result.contains("</table>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
        // Verify that a new header row is present
        assertTrue(result.contains("<tr class=\"header\">"));
        assertTrue(result.contains("<td class=\"Simple\">Simple</td>"));
    }

    /* ---------------------------------------------------------------------- */
    /*  6.  start() – successful parsing path (basic sanity)                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStart_WithValidPattern() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // Use a pattern that the real Parser would accept – "%msg"
        layout.setPattern("%msg");
        layout.start();

        // After a successful start, the LayoutBase's started flag should be true
        assertTrue(layout.isStarted());
        // head should be non‑null (parser created a converter chain)
        assertNotNull(layout.head);
    }

    /* ---------------------------------------------------------------------- */
    /*  7.  start() – handling of malformed pattern (ScanException)           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStart_WithInvalidPattern_HandlesScanException() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // Supplying a pattern that is intentionally malformed.
        // The real Parser throws ScanException for an unmatched '('.
        layout.setPattern("%(");
        layout.start();

        // When a ScanException occurs, the layout must NOT be marked as started.
        assertFalse(layout.isStarted());
        // head should remain null because compilation failed.
        assertNull(layout.head);
    }
}
