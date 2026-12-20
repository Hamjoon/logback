package ch.qos.logback.core.html;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class HTMLLayoutBaseTest {

    /** -----------------------------------------------------------------------
     *  Simple concrete subclass of HTMLLayoutBase used for all tests.
     *  ---------------------------------------------------------------------*/
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        private final Map<String, String> defaultMap = new HashMap<>();

        TestHTMLLayout() {
            // provide a minimal default map – the real layout would contain many entries
            defaultMap.put("msg", "ch.qos.logback.core.pattern.IdentityConverter");
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        /** expose protected fields for testing */
        void setCounter(long value) {
            this.counter = value;
        }

        long getCounter() {
            return this.counter;
        }
    }

    /** -----------------------------------------------------------------------
     *  Very small Context implementation – only the methods needed for the
     *  tests are implemented.
     *  ---------------------------------------------------------------------*/
    private static class SimpleContext implements Context {

        private final Map<String, Object> objects = new HashMap<>();

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        // --------------------------------------------------------------------
        //  The rest of the Context contract is not required for the tests.
        //  Stub implementations returning harmless defaults are provided.
        // --------------------------------------------------------------------
        @Override public StatusManager getStatusManager() { return null; }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  Minimal CssBuilder that appends a known marker string.
     *  ---------------------------------------------------------------------*/
    private static class TestCssBuilder implements CssBuilder {
        private final String marker;

        TestCssBuilder(String marker) {
            this.marker = marker;
        }

        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append(marker);
        }
    }

    /** -----------------------------------------------------------------------
     *  Dummy converter used to test computeConverterName().
     *  ---------------------------------------------------------------------*/
    private static class FooConverter extends Converter<Object> {
        @Override public String convert(Object event) { return null; }
    }

    /** -----------------------------------------------------------------------
     *  Dummy converter without the “Converter” suffix.
     *  ---------------------------------------------------------------------*/
    private static class Bar extends Converter<Object> {
        @Override public String convert(Object event) { return null; }
    }

    private TestHTMLLayout layout;
    private SimpleContext context;

    @Before
    public void setUp() {
        layout = new TestHTMLLayout();
        context = new SimpleContext();
        layout.setContext(context);
    }

    // -------------------------------------------------------------------------
    //  1. setPattern / getPattern
    // -------------------------------------------------------------------------
    @Test
    public void testSetAndGetPattern() {
        String pattern = "%msg %n";
        layout.setPattern(pattern);
        assertEquals(pattern, layout.getPattern());
    }

    // -------------------------------------------------------------------------
    //  2. setCssBuilder / getCssBuilder
    // -------------------------------------------------------------------------
    @Test
    public void testSetAndGetCssBuilder() {
        CssBuilder builder = new TestCssBuilder("/* test css */");
        layout.setCssBuilder(builder);
        assertSame(builder, layout.getCssBuilder());
    }

    // -------------------------------------------------------------------------
    //  3. start() – successful parsing
    // -------------------------------------------------------------------------
    @Test
    public void testStartWithValidPattern() {
        layout.setPattern("%msg");               // a pattern that the default map can resolve
        layout.start();
        assertTrue(layout.isStarted());
        assertNotNull(layout.head);              // head should be non‑null after successful compilation
    }

    // -------------------------------------------------------------------------
    //  4. start() – pattern that triggers ScanException
    // -------------------------------------------------------------------------
    @Test
    public void testStartWithInvalidPattern() {
        layout.setPattern("%(");                 // malformed pattern → ScanException
        layout.start();
        // start() swallows the exception but does NOT mark the component as started
        assertFalse(layout.isStarted());
    }

    // -------------------------------------------------------------------------
    //  5. start() – null pattern (should not throw NPE, component stays stopped)
    // -------------------------------------------------------------------------
    @Test
    public void testStartWithNullPattern() {
        layout.setPattern(null);
        layout.start();
        assertFalse(layout.isStarted());
    }

    // -------------------------------------------------------------------------
    //  6. getEffectiveConverterMap – merging default and context maps
    // -------------------------------------------------------------------------
    @Test
    public void testGetEffectiveConverterMapMergesMaps() {
        // default map already contains "msg" → IdentityConverter
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("custom", "my.pkg.CustomConverter");
        contextMap.put("msg", "my.pkg.OverriddenConverter"); // will override default
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);

        Map<String, String> effective = layout.getEffectiveConverterMap();
        assertEquals("my.pkg.OverriddenConverter", effective.get("msg"));
        assertEquals("my.pkg.CustomConverter", effective.get("custom"));
        // default entry that is not overridden must still be present
        assertTrue(effective.containsKey("msg") && effective.containsKey("custom"));
    }

    // -------------------------------------------------------------------------
    //  7. setTitle / getTitle
    // -------------------------------------------------------------------------
    @Test
    public void testSetAndGetTitle() {
        String newTitle = "My Log Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }

    // -------------------------------------------------------------------------
    //  8. getContentType
    // -------------------------------------------------------------------------
    @Test
    public void testGetContentType() {
        assertEquals("text/html", layout.getContentType());
    }

    // -------------------------------------------------------------------------
    //  9. getFileHeader – includes title, css and correct DOCTYPE
    // -------------------------------------------------------------------------
    @Test
    public void testGetFileHeaderContainsCssAndTitle() {
        String cssMarker = "/* CSS MARKER */";
        layout.setCssBuilder(new TestCssBuilder(cssMarker));
        layout.setTitle("Header Title");
        String header = layout.getFileHeader();

        assertTrue(header.contains("<!DOCTYPE html"));
        assertTrue(header.contains("<title>Header Title</title>"));
        assertTrue(header.contains(cssMarker));
    }

    // -------------------------------------------------------------------------
    // 10. getPresentationHeader – contains table start and a header row
    // -------------------------------------------------------------------------
    @Test
    public void testGetPresentationHeaderCreatesTableHeader() {
        // Prepare a simple converter chain with two converters
        FooConverter foo = new FooConverter();
        Bar bar = new Bar();
        foo.setNext(bar);
        layout.head = foo;               // manually inject the chain

        String presHeader = layout.getPresentationHeader();

        // The header must contain a <table> tag and a <tr class="header">
        assertTrue(presHeader.contains("<table"));
        assertTrue(presHeader.contains("<tr class=\"header\">"));
        // Column names are derived from computeConverterName()
        assertTrue(presHeader.contains("<td class=\"Foo\">Foo</td>"));
        assertTrue(presHeader.contains("<td class=\"Bar\">Bar</td>"));
    }

    // -------------------------------------------------------------------------
    // 11. getPresentationFooter – simply closes the table
    // -------------------------------------------------------------------------
    @Test
    public void testGetPresentationFooter() {
        assertEquals("</table>", layout.getPresentationFooter());
    }

    // -------------------------------------------------------------------------
    // 12. getFileFooter – closes body and html
    // -------------------------------------------------------------------------
    @Test
    public void testGetFileFooter() {
        String footer = layout.getFileFooter();
        assertTrue(footer.contains("</body></html>"));
    }

    // -------------------------------------------------------------------------
    // 13. startNewTableIfLimitReached – when counter < limit (no change)
    // -------------------------------------------------------------------------
    @Test
    public void testStartNewTableIfLimitNotReached() {
        layout.setCounter(CoreConstants.TABLE_ROW_LIMIT - 1);
        StringBuilder sb = new StringBuilder();
        layout.startNewTableIfLimitReached(sb);
        assertEquals(0, sb.length());   // nothing appended
        assertEquals(CoreConstants.TABLE_ROW_LIMIT - 1, layout.getCounter());
    }

    // -------------------------------------------------------------------------
    // 14. startNewTableIfLimitReached – when counter >= limit (reset & new table)
    // -------------------------------------------------------------------------
    @Test
    public void testStartNewTableIfLimitReachedTriggersReset() {
        layout.setCounter(CoreConstants.TABLE_ROW_LIMIT);
        StringBuilder sb = new StringBuilder();
        layout.startNewTableIfLimitReached(sb);
        // counter should be reset
        assertEquals(0, layout.getCounter());
        // the builder must contain a closing </table> and a new opening <table>
        String result = sb.toString();
        assertTrue(result.contains("</table>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
    }

    // -------------------------------------------------------------------------
    // 15. computeConverterName – standard case (class name ends with “Converter”)
    // -------------------------------------------------------------------------
    @Test
    public void testComputeConverterNameStandard() {
        FooConverter foo = new FooConverter();
        String name = layout.computeConverterName(foo);
        assertEquals("Foo", name);
    }

    // -------------------------------------------------------------------------
    // 16. computeConverterName – class name without “Converter” suffix
    // -------------------------------------------------------------------------
    @Test
    public void testComputeConverterNameWithoutSuffix() {
        Bar bar = new Bar();
        String name = layout.computeConverterName(bar);
        assertEquals("Bar", name);
    }
}
