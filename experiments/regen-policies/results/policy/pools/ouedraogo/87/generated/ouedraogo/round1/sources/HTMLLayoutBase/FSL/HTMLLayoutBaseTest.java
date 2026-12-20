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
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class HTMLLayoutBaseTest {

    /*** -----------------------------------------------------------------
     *  Minimal concrete implementation of HTMLLayoutBase for testing.
     *  ----------------------------------------------------------------- */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        /** simple default map – can be overridden per test */
        private final Map<String, String> defaultMap;

        TestHTMLLayout(Map<String, String> defaultMap) {
            this.defaultMap = defaultMap != null ? defaultMap : Collections.emptyMap();
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        /** expose the protected startNewTableIfLimitReached for testing */
        void invokeStartNewTableIfLimitReached(StringBuilder sbuf) {
            super.startNewTableIfLimitReached(sbuf);
        }

        /** expose the protected computeConverterName for direct unit testing */
        String invokeComputeConverterName(Converter<Object> c) {
            return super.computeConverterName(c);
        }
    }

    /*** -----------------------------------------------------------------
     *  Very small stub implementation of Context – only the object map is
     *  needed for the effective‑converter‑map tests.
     *  ----------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objects = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return null;
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public long getBirthTime() {
            return 0;
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return null;
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
        }
    }

    /*** -----------------------------------------------------------------
     *  Simple Converter implementation – its class name ends with “Converter”
     *  so computeConverterName will strip that suffix.
     *  ----------------------------------------------------------------- */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /*** -----------------------------------------------------------------
     *  CssBuilder stub that appends a predictable CSS fragment.
     *  ----------------------------------------------------------------- */
    private static class SimpleCssBuilder implements CssBuilder {
        private final String cssFragment;

        SimpleCssBuilder(String cssFragment) {
            this.cssFragment = cssFragment;
        }

        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append(cssFragment);
        }
    }

    /* --------------------------------------------------------------
     *  1. Pattern getter / setter
     *  -------------------------------------------------------------- */
    @Test
    public void patternSetterGetter() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        layout.setPattern("%msg %level");
        assertEquals("%msg %level", layout.getPattern());
    }

    /* --------------------------------------------------------------
     *  2. Title getter / setter
     *  -------------------------------------------------------------- */
    @Test
    public void titleSetterGetter() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        layout.setTitle("My Test Title");
        assertEquals("My Test Title", layout.getTitle());
    }

    /* --------------------------------------------------------------
     *  3. Content type
     *  -------------------------------------------------------------- */
    @Test
    public void contentTypeIsHtml() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        assertEquals("text/html", layout.getContentType());
    }

    /* --------------------------------------------------------------
     *  4. File header incorporates title and CSS
     *  -------------------------------------------------------------- */
    @Test
    public void fileHeaderContainsTitleAndCss() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        layout.setTitle("Header Test");
        layout.setCssBuilder(new SimpleCssBuilder("<style>.test{color:red;}</style>"));
        String header = layout.getFileHeader();

        assertTrue(header.contains("<title>Header Test</title>"));
        assertTrue(header.contains("<style>.test{color:red;}</style>"));
        assertTrue(header.startsWith("<!DOCTYPE html"));
        assertTrue(header.endsWith("<body>" + CoreConstants.LINE_SEPARATOR));
    }

    /* --------------------------------------------------------------
     *  5. Presentation header – when head == null there are no <td>
     *  -------------------------------------------------------------- */
    @Test
    public void presentationHeaderWithoutConverters() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        // head stays null
        String presHeader = layout.getPresentationHeader();

        // The header row must be present but empty (no <td> elements)
        assertTrue(presHeader.contains("<tr class=\"header\">"));
        assertFalse(presHeader.contains("<td"));
        assertTrue(presHeader.contains("<table"));
    }

    /* --------------------------------------------------------------
     *  6. Presentation header – with a dummy converter
     *  -------------------------------------------------------------- */
    @Test
    public void presentationHeaderWithOneConverter() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        DummyConverter conv = new DummyConverter();
        layout.head = conv; // directly inject the chain head

        String presHeader = layout.getPresentationHeader();

        // The class name "DummyConverter" should be trimmed to "Dummy"
        assertTrue(presHeader.contains("<td class=\"Dummy\">Dummy</td>"));
        assertTrue(presHeader.contains("<tr class=\"header\">"));
    }

    /* --------------------------------------------------------------
     *  7. Presentation footer
     *  -------------------------------------------------------------- */
    @Test
    public void presentationFooterIsTableCloseTag() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        assertEquals("</table>", layout.getPresentationFooter());
    }

    /* --------------------------------------------------------------
     *  8. File footer ends with proper closing tags
     *  -------------------------------------------------------------- */
    @Test
    public void fileFooterStructure() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        String footer = layout.getFileFooter();
        assertTrue(footer.startsWith(CoreConstants.LINE_SEPARATOR));
        assertTrue(footer.contains("</body></html>"));
    }

    /* --------------------------------------------------------------
     *  9. startNewTableIfLimitReached – when limit is exceeded a new
     *     table and header row are emitted.
     *  -------------------------------------------------------------- */
    @Test
    public void startNewTableIfLimitReachedEmitsNewTable() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        // set a converter chain so that a header row can be built
        layout.head = new DummyConverter();

        // simulate that the counter has reached the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;

        StringBuilder sb = new StringBuilder();
        layout.invokeStartNewTableIfLimitReached(sb);

        String result = sb.toString();

        // The old table must be closed and a new one opened
        assertTrue(result.contains("</table>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
        // A header row must be added after the new <table>
        assertTrue(result.contains("<tr class=\"header\">"));
        // Counter must be reset to zero
        assertEquals(0, layout.counter);
    }

    /* --------------------------------------------------------------
     * 10. computeConverterName – strips “Converter” suffix
     *  -------------------------------------------------------------- */
    @Test
    public void computeConverterNameStripsSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        DummyConverter conv = new DummyConverter();
        String name = layout.invokeComputeConverterName(conv);
        assertEquals("Dummy", name);
    }

    /* --------------------------------------------------------------
     * 11. Effective converter map merges default and context maps
     *  -------------------------------------------------------------- */
    @Test
    public void effectiveConverterMapMergesMaps() {
        // default map provides a and b
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("a", "1");
        defaultMap.put("b", "2");

        TestHTMLLayout layout = new TestHTMLLayout(defaultMap);

        // context map overrides b and adds c
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("b", "override");
        contextMap.put("c", "3");

        SimpleContext ctx = new SimpleContext();
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);
        layout.setContext(ctx);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        assertEquals("1", effective.get("a"));
        assertEquals("override", effective.get("b"));
        assertEquals("3", effective.get("c"));
        // size must be exactly 3
        assertEquals(3, effective.size());
    }

    /* --------------------------------------------------------------
     * 12. start() with an invalid pattern does NOT mark layout as started
     *  -------------------------------------------------------------- */
    @Test
    public void startWithInvalidPatternDoesNotStart() {
        TestHTMLLayout layout = new TestHTMLLayout(null);
        layout.setPattern("%unknown{"); // malformed pattern should cause ScanException
        layout.setContext(new SimpleContext()); // context must be non‑null

        layout.start();

        // Because the pattern is invalid, the layout should stay stopped
        assertFalse(layout.isStarted());
    }

    /* --------------------------------------------------------------
     * 13. start() with a valid (empty) pattern succeeds
     *  -------------------------------------------------------------- */
    @Test
    public void startWithEmptyPatternStartsLayout() {
        // An empty pattern is syntactically valid – parser returns an empty node
        TestHTMLLayout layout = new TestHTMLLayout(null);
        layout.setPattern(""); // empty pattern
        layout.setContext(new SimpleContext());

        layout.start();

        assertTrue(layout.isStarted());
        // head should be null (no converters) but layout is considered started
        assertNull(layout.head);
    }
}
