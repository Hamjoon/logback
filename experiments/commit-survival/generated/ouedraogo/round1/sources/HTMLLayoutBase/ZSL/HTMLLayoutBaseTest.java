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
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBaseTest {

    /**
     * Minimal {@link Context} implementation needed for the tests.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();

        @Override
        public StatusManager getStatusManager() { return null; }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) { return null; }

        @Override
        public void putProperty(String key, String value) { }

        @Override
        public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override
        public String getName() { return "simple"; }

        @Override
        public void setName(String name) { }

        @Override
        public long getBirthTime() { return System.currentTimeMillis(); }

        @Override
        public Object getConfigurationLock() { return new Object(); }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override
        public ExecutorService getExecutorService() { return null; }

        @Override
        public ExecutorService getAlternateExecutorService() { return null; }

        @Override
        public void register(LifeCycle component) { }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Simple {@link CssBuilder} that appends a known CSS snippet.
     */
    private static class SimpleCssBuilder implements CssBuilder {
        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append("<style>/* test css */</style>");
        }
    }

    /**
     * A concrete {@link Converter} implementation used to test
     * {@link HTMLLayoutBase#computeConverterName(Converter)} and header row building.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Another converter without the "Converter" suffix in its class name.
     */
    private static class Simple extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Concrete subclass of {@link HTMLLayoutBase} exposing the protected
     * members needed for the tests.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("defaultKey", "defaultValue");
            return map;
        }

        /** expose head for verification */
        Converter<Object> getHead() {
            return head;
        }

        /** allow test code to set the head manually */
        void setHead(Converter<Object> converter) {
            this.head = converter;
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

    @Test
    public void testPatternSetAndGet() {
        layout.setPattern("%msg%n");
        assertEquals("%msg%n", layout.getPattern());
    }

    @Test
    public void testTitleSetAndGet() {
        layout.setTitle("My Test Title");
        assertEquals("My Test Title", layout.getTitle());
    }

    @Test
    public void testContentType() {
        assertEquals("text/html", layout.getContentType());
    }

    @Test
    public void testFileHeaderContainsTitleAndCss() {
        layout.setTitle("Header Title");
        String header = layout.getFileHeader();

        assertThat(header, containsString("<title>Header Title</title>"));
        assertThat(header, containsString("<style>/* test css */</style>"));
        assertTrue(header.startsWith("<!DOCTYPE html"));
        assertTrue(header.endsWith("<body>" + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testEffectiveConverterMapMergesDefaultAndContext() {
        // default map contains key "defaultKey"
        assertEquals("defaultValue", layout.getEffectiveConverterMap().get("defaultKey"));

        // add a more specific map to the context
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("contextKey", "contextValue");
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);

        Map<String, String> effective = layout.getEffectiveConverterMap();
        assertEquals("defaultValue", effective.get("defaultKey"));
        assertEquals("contextValue", effective.get("contextKey"));
    }

    @Test
    public void testStartWithValidPattern() {
        // a very simple, valid pattern – Logback's parser understands %msg
        layout.setPattern("%msg");
        layout.start();

        assertTrue(layout.isStarted());
        assertNotNull("Head converter should be set after successful start()", layout.getHead());
    }

    @Test
    public void testStartWithInvalidPatternDoesNotStart() {
        // An obviously malformed pattern – the parser will throw ScanException
        layout.setPattern("%invalid{");
        layout.start();

        // start should have failed, leaving the layout not started
        assertFalse(layout.isStarted());
        // head should remain null
        assertNull(layout.getHead());
    }

    @Test
    public void testComputeConverterNameWithStandardSuffix() {
        DummyConverter dummy = new DummyConverter();
        String name = layout.computeConverterName(dummy);
        assertEquals("Dummy", name);
    }

    @Test
    public void testComputeConverterNameWithoutSuffix() {
        Simple simple = new Simple();
        String name = layout.computeConverterName(simple);
        // class name is "Simple" (no "Converter" substring)
        assertEquals("Simple", name);
    }

    @Test
    public void testPresentationHeaderBuildsCorrectTableHeader() {
        // Build a chain: DummyConverter -> DummyConverter -> null
        DummyConverter first = new DummyConverter();
        DummyConverter second = new DummyConverter();
        first.setNext(second);
        layout.setHead(first);

        String presentationHeader = layout.getPresentationHeader();

        // Verify that the header row contains two <td class="Dummy"> entries
        assertThat(presentationHeader, containsString("<tr class=\"header\">"));
        assertThat(presentationHeader, containsString("<td class=\"Dummy\">Dummy</td>"));
        // the second occurrence should also be present
        int firstIdx = presentationHeader.indexOf("<td class=\"Dummy\">Dummy</td>");
        int secondIdx = presentationHeader.lastIndexOf("<td class=\"Dummy\">Dummy</td>");
        assertTrue("Header should contain two columns", secondIdx > firstIdx);
    }

    @Test
    public void testPresentationFooter() {
        String footer = layout.getPresentationFooter();
        assertEquals("</table>", footer);
    }

    @Test
    public void testFileFooter() {
        String footer = layout.getFileFooter();
        assertTrue(footer.contains("</body></html>"));
    }

    @Test
    public void testStartNewTableIfLimitReachedResetsCounterAndAddsTableTags() {
        // Force the counter to be equal to the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;

        StringBuilder sb = new StringBuilder();
        // pre‑populate with some content to make the test deterministic
        sb.append("<table cellspacing=\"0\">");
        layout.startNewTableIfLimitReached(sb);

        // Counter should be reset
        assertEquals(0L, layout.counter);

        // Verify that the old table was closed and a new one opened
        String result = sb.toString();
        assertThat(result, containsString("</table>"));
        assertThat(result, containsString("<table cellspacing=\"0\">"));
        // The new table should contain a header row
        assertThat(result, containsString("<tr class=\"header\">"));
    }
}
