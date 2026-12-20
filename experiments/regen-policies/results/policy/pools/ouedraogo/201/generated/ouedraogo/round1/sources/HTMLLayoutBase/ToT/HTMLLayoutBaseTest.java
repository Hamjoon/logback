package ch.qos.logback.core.html;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link HTMLLayoutBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>simple getters / setters (pattern, title, cssBuilder)</li>
 *   <li>effective converter map merging (default map + context map)</li>
 *   <li>HTML header/footer generation</li>
 *   <li>presentation header/footer generation (including table header row)</li>
 *   <li>counter‑based table reset logic</li>
 *   <li>converter name extraction logic</li>
 *   <li>life‑cycle start() handling of a valid and an invalid pattern</li>
 * </ul>
 */
public class HTMLLayoutBaseTest {

    /** Minimal concrete subclass of the abstract HTMLLayoutBase used for testing. */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        public TestHTMLLayout() {
            // a tiny CssBuilder that simply appends a comment – makes getFileHeader deterministic
            setCssBuilder(new CssBuilder() {
                @Override
                public void addCss(StringBuilder sbuf) {
                    sbuf.append("/* test‑css */");
                }
            });
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // reuse Logback's default map – it is sufficient for a valid pattern such as %msg
            return Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;
        }
    }

    /** Very small Context implementation – only the object‑registry methods are needed for the tests. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        // -----------------------------------------------------------------------
        // The remaining Context methods are not required for the current test suite.
        // They are therefore implemented as no‑ops or returning simple defaults.
        // -----------------------------------------------------------------------
        @Override public StatusManager getStatusManager() { return null; }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private TestHTMLLayout layout;
    private SimpleContext context;

    @Before
    public void setUp() {
        layout = new TestHTMLLayout();
        context = new SimpleContext();
        layout.setContext(context);
    }

    // -----------------------------------------------------------------------
    // 1. Simple property accessors
    // -----------------------------------------------------------------------
    @Test
    public void patternGetterSetter() {
        String pat = "%msg %n";
        layout.setPattern(pat);
        assertEquals(pat, layout.getPattern());
    }

    @Test
    public void titleGetterSetter() {
        String newTitle = "My Log Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }

    @Test
    public void cssBuilderGetterSetter() {
        CssBuilder builder = sb -> sb.append("/* another css */");
        layout.setCssBuilder(builder);
        assertSame(builder, layout.getCssBuilder());
    }

    // -----------------------------------------------------------------------
    // 2. getEffectiveConverterMap merging logic
    // -----------------------------------------------------------------------
    @Test
    public void effectiveConverterMapUsesDefaultWhenNoContext() {
        layout.setPattern("%msg"); // any pattern – we only care about the map
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // The default map is Parser.DEFAULT_COMPOSITE_CONVERTER_MAP – it must be present
        assertTrue(effective.containsKey("msg")); // 'msg' is a standard converter
    }

    @Test
    public void effectiveConverterMapMergesContextOverrides() {
        // Prepare a context map that overrides a standard key
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        Supplier<DynamicConverter> dummySupplier = () -> new DynamicConverter<String>() {
            @Override public String convert(String event) { return "dummy"; }
        };
        contextMap.put("msg", dummySupplier);
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, contextMap);

        layout.setPattern("%msg");
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // Context map should win the merge
        assertSame(dummySupplier, effective.get("msg"));
    }

    // -----------------------------------------------------------------------
    // 3. Content type
    // -----------------------------------------------------------------------
    @Test
    public void contentTypeIsHtml() {
        assertEquals("text/html", layout.getContentType());
    }

    // -----------------------------------------------------------------------
    // 4. File header/footer generation (includes CssBuilder)
    // -----------------------------------------------------------------------
    @Test
    public void fileHeaderContainsDoctypeTitleAndCss() {
        layout.setTitle("Header Test");
        String header = layout.getFileHeader();

        assertTrue(header.contains("<!DOCTYPE html"));
        assertTrue(header.contains("<title>Header Test</title>"));
        assertTrue(header.contains("/* test‑css */")); // added by our CssBuilder
        assertTrue(header.endsWith("<body>" + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void fileFooterClosesHtml() {
        String footer = layout.getFileFooter();
        assertEquals(CoreConstants.LINE_SEPARATOR + "</body></html>", footer);
    }

    // -----------------------------------------------------------------------
    // 5. Presentation header/footer (tables)
    // -----------------------------------------------------------------------
    @Test
    public void presentationHeaderContainsTableAndHeaderRow() {
        // Use a simple pattern that yields at least one converter (msg)
        layout.setPattern("%msg");
        layout.start(); // builds the converter chain

        String presHeader = layout.getPresentationHeader();

        assertTrue(presHeader.contains("<table"));
        assertTrue(presHeader.contains("<tr class=\"header\">"));
        // The header row should contain a <td> with the converter name "Message"
        assertTrue(presHeader.contains("<td class=\"Message\">Message</td>"));
    }

    @Test
    public void presentationFooterClosesTable() {
        assertEquals("</table>", layout.getPresentationFooter());
    }

    // -----------------------------------------------------------------------
    // 6. Counter‑based table reset
    // -----------------------------------------------------------------------
    @Test
    public void startNewTableIfLimitReachedResetsCounterAndAddsNewTable() {
        // force the counter to be exactly the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;

        StringBuilder sb = new StringBuilder();
        // we need a head converter so that a header row can be built
        layout.setPattern("%msg");
        layout.start();

        layout.startNewTableIfLimitReached(sb);

        // counter must be reset
        assertEquals(0, layout.counter);
        // new table start tag must be present
        assertTrue(sb.toString().contains("<table cellspacing=\"0\">"));
        // and a header row must have been added
        assertTrue(sb.toString().contains("<tr class=\"header\">"));
    }

    // -----------------------------------------------------------------------
    // 7. computeConverterName edge cases
    // -----------------------------------------------------------------------
    @Test
    public void computeConverterNameStripsConverterSuffix() {
        // Build a dummy converter whose class name ends with "Converter"
        Converter<String> msgConv = new Converter<String>() {
            @Override public String convert(String event) { return null; }
        };
        // The anonymous class will be named something like HTMLLayoutBaseTest$1
        // which does NOT contain the word "Converter". To test the stripping logic,
        // we create a named inner class.
        class MessageConverter extends Converter<String> {
            @Override public String convert(String event) { return null; }
        }
        MessageConverter mc = new MessageConverter();
        String name = layout.computeConverterName(mc);
        assertEquals("Message", name);
    }

    @Test
    public void computeConverterNameReturnsFullNameWhenNoSuffix() {
        // Converter subclass whose simple name does NOT contain "Converter"
        class Simple extends Converter<String> {
            @Override public String convert(String event) { return null; }
        }
        Simple simple = new Simple();
        String name = layout.computeConverterName(simple);
        assertEquals("Simple", name);
    }

    // -----------------------------------------------------------------------
    // 8. Life‑cycle start() – valid and invalid patterns
    // -----------------------------------------------------------------------
    @Test
    public void startWithValidPatternMarksLayoutStarted() {
        layout.setPattern("%msg");
        layout.start();
        assertTrue(layout.isStarted());
        assertNotNull(layout.head); // head should have been created
    }

    @Test
    public void startWithInvalidPatternDoesNotStart() {
        layout.setPattern("%unknown{");
        layout.start();
        assertFalse(layout.isStarted());
        // head remains null because parsing failed
        assertNull(layout.head);
    }
}
