package ch.qos.logback.core.html;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class HTMLLayoutBaseTest {

    /**
     * Minimal concrete subclass of {@link HTMLLayoutBase} that works with {@link String}
     * events. It also exposes a few protected members for testing purposes.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        private final Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return defaultMap;
        }

        @Override
        public String doLayout(String event) {
            return event;
        }

        /** Expose {@code head} for test setup. */
        public void setHead(Converter<String> head) {
            this.head = head;
        }

        /** Expose {@code startNewTableIfLimitReached} for test. */
        public void invokeStartNewTableIfLimitReached(StringBuilder sb) {
            super.startNewTableIfLimitReached(sb);
        }

        /** Expose {@code computeConverterName} for test. */
        public String invokeComputeConverterName(Converter<String> c) {
            return super.computeConverterName(c);
        }

        /** Helper to set the internal row counter. */
        public void setCounter(long value) {
            this.counter = value;
        }
    }

    /**
     * Simple {@link Converter} implementation that returns the incoming event unchanged.
     * The class name ends with “Converter” which is useful for {@code computeConverterName}
     * tests.
     */
    private static class SimpleConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Converter whose class name does **not** contain the word “Converter”.
     */
    private static class NoSuffix extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Minimal {@link CssBuilder} that appends a known CSS snippet.
     */
    private static class DummyCssBuilder implements CssBuilder {
        private final String snippet;

        DummyCssBuilder(String snippet) {
            this.snippet = snippet;
        }

        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append(snippet);
        }
    }

    /**
     * Very small {@link Context} implementation that only supports the object registry
     * needed by {@link HTMLLayoutBase#getEffectiveConverterMap()}.
     */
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

        // -----------------------------------------------------------------
        // The remaining methods are not required for the tests and therefore
        // return harmless defaults or throw UnsupportedOperationException.
        // -----------------------------------------------------------------
        @Override public StatusManager getStatusManager() { return null; }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /* --------------------------------------------------------------------- */
    /*                     BASIC GET/SET PROPERTY TESTS                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void patternGetterAndSetterWork() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%msg %level");
        assertEquals("%msg %level", layout.getPattern());
    }

    @Test
    public void titleGetterAndSetterWork() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("My Custom Title");
        assertEquals("My Custom Title", layout.getTitle());
    }

    @Test
    public void cssBuilderGetterAndSetterWork() {
        TestHTMLLayout layout = new TestHTMLLayout();
        CssBuilder builder = new DummyCssBuilder("/* dummy */");
        layout.setCssBuilder(builder);
        assertSame(builder, layout.getCssBuilder());
    }

    @Test
    public void contentTypeIsAlwaysHtml() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("text/html", layout.getContentType());
    }

    /* --------------------------------------------------------------------- */
    /*                         FILE HEADER / FOOTER TESTS                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void fileHeaderContainsDoctypeTitleAndCss() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("Test Title");
        layout.setCssBuilder(new DummyCssBuilder("/* my css */"));
        String header = layout.getFileHeader();

        // Verify the mandatory parts
        assertTrue(header.contains("<!DOCTYPE html"));
        assertTrue(header.contains("<title>Test Title</title>"));
        assertTrue(header.contains("/* my css */"));
        // The header must end right before the body start
        assertTrue(header.endsWith("<body>" + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void fileFooterEndsWithBodyAndHtmlClosingTags() {
        TestHTMLLayout layout = new TestHTMLLayout();
        String footer = layout.getFileFooter();

        assertTrue(footer.startsWith(CoreConstants.LINE_SEPARATOR));
        assertTrue(footer.trim().endsWith("</body></html>"));
    }

    @Test
    public void presentationFooterIsJustClosingTableTag() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("</table>", layout.getPresentationFooter());
    }

    /* --------------------------------------------------------------------- */
    /*                     HEADER ROW BUILDING (head chain)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void presentationHeaderBuildsHeaderRowFromConverterChain() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Build a two‑converter chain: SimpleConverter -> SimpleConverter
        SimpleConverter c1 = new SimpleConverter();
        SimpleConverter c2 = new SimpleConverter();
        c1.setNext(c2);
        layout.setHead(c1);

        String presHeader = layout.getPresentationHeader();

        // The header must contain the <hr/> and start of a table
        assertTrue(presHeader.contains("<hr/>"));
        assertTrue(presHeader.contains("<table cellspacing=\"0\">"));
        // Verify that a header row is generated with class names derived from the
        // converter class (i.e. “Simple” because the class name is SimpleConverter)
        assertTrue(presHeader.contains("<tr class=\"header\">"));
        assertTrue(presHeader.contains("<td class=\"Simple\">Simple</td>"));
        // Two converters → two <td> elements
        int occurrences = presHeader.split("<td class=\"Simple\">Simple</td>", -1).length - 1;
        assertEquals(2, occurrences);
    }

    @Test
    public void computeConverterNameStripsConverterSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();

        SimpleConverter conv = new SimpleConverter();
        String name = layout.invokeComputeConverterName(conv);
        assertEquals("Simple", name);
    }

    @Test
    public void computeConverterNameReturnsWholeNameWhenNoSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();

        NoSuffix conv = new NoSuffix();
        String name = layout.invokeComputeConverterName(conv);
        assertEquals("NoSuffix", name);
    }

    /* --------------------------------------------------------------------- */
    /*                     startNewTableIfLimitReached TEST                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void startNewTableIfLimitReachedCreatesNewTableWhenLimitExceeded() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Prepare a simple head chain so that buildHeaderRowForTable can generate a row.
        SimpleConverter head = new SimpleConverter();
        layout.setHead(head);

        // Force the counter to be equal to the limit.
        layout.setCounter(CoreConstants.TABLE_ROW_LIMIT);
        StringBuilder sb = new StringBuilder();

        layout.invokeStartNewTableIfLimitReached(sb);

        String result = sb.toString();

        // The method should have reset the counter and emitted a closing table,
        // an empty paragraph, a new table tag and a fresh header row.
        assertTrue(result.contains("</table>"));
        assertTrue(result.contains("<p></p>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
        assertTrue(result.contains("<tr class=\"header\">"));
        // Counter should be reset – we verify by calling the method again with
        // counter = 0 and ensuring no new table is emitted.
        sb.setLength(0);
        layout.invokeStartNewTableIfLimitReached(sb);
        assertFalse(sb.toString().contains("</table>"));
    }

    /* --------------------------------------------------------------------- */
    /*                EFFECTIVE CONVERTER MAP MERGING TESTS                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void effectiveConverterMapMergesDefaultAndContextMaps() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Default map supplies key "def"
        Supplier<DynamicConverter> defSupplier = () -> null;
        layout.getDefaultConverterSupplierMap().put("def", defSupplier);

        // Context map supplies key "ctx" and also overrides "def"
        Supplier<DynamicConverter> ctxSupplier = () -> null;
        Supplier<DynamicConverter> defOverride = () -> null;
        Map<String, Supplier<DynamicConverter>> ctxMap = new HashMap<>();
        ctxMap.put("ctx", ctxSupplier);
        ctxMap.put("def", defOverride); // override

        SimpleContext ctx = new SimpleContext();
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, ctxMap);
        layout.setContext(ctx);

        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // Both keys must be present
        assertTrue(effective.containsKey("ctx"));
        assertTrue(effective.containsKey("def"));
        // The value for "def" must be the one from the context (override)
        assertSame(defOverride, effective.get("def"));
        // The value for "ctx" must be the context’s supplier
        assertSame(ctxSupplier, effective.get("ctx"));
    }

    /* --------------------------------------------------------------------- */
    /*                        start() BEHAVIOUR TESTS                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void startSucceedsWithAValidPattern() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // Use a pattern that is known to be parsable by the default parser (e.g. %msg)
        layout.setPattern("%msg");
        layout.start();

        assertTrue(layout.isStarted());
        // head should have been created by the parser, we only check that it is non‑null
        assertNotNull(layout.head);
    }

    @Test
    public void startFailsAndLeavesNotStartedWhenPatternIsInvalid() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // An obviously malformed pattern – the parser will throw ScanException
        layout.setPattern("%unknown{");
        layout.start();

        assertFalse(layout.isStarted());
        // head remains null because compilation failed
        assertNull(layout.head);
    }
}
