package ch.qos.logback.core.html;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class HTMLLayoutBaseTest {

    /**
     * Minimal concrete implementation of the abstract HTMLLayoutBase.
     * It supplies an empty default converter map.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {
        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return new HashMap<>();
        }
    }

    /**
     * Simple Converter whose class name ends with "Converter".
     */
    private static class SimpleConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Converter whose class name does NOT contain the word "Converter".
     */
    private static class NoSuffix extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Simple CssBuilder that appends a known CSS snippet.
     */
    private static class TestCssBuilder implements CssBuilder {
        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append("<style>/* test css */</style>");
        }
    }

    /*** 1. Public method signatures ***/
    // The test class lists the signatures in comments for reference.
    // public void setPattern(String conversionPattern)
    // public String getPattern()
    // public CssBuilder getCssBuilder()
    // public void setCssBuilder(CssBuilder cssBuilder)
    // public void start()
    // public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap()
    // public void setTitle(String title)
    // public String getTitle()
    // public String getContentType()
    // public String getFileHeader()
    // public String getPresentationHeader()
    // public String getPresentationFooter()
    // public String getFileFooter()
    // protected void startNewTableIfLimitReached(StringBuilder sbuf)
    // protected String computeConverterName(Converter<E> c)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testPatternGetterSetter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%msg%n");
        assertEquals("%msg%n", layout.getPattern());
    }

    @Test
    public void testTitleGetterSetter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("My Log Title");
        assertEquals("My Log Title", layout.getTitle());
    }

    @Test
    public void testCssBuilderGetterSetter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        CssBuilder css = new TestCssBuilder();
        layout.setCssBuilder(css);
        assertSame(css, layout.getCssBuilder());
    }

    @Test
    public void testGetContentType() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("text/html", layout.getContentType());
    }

    @Test
    public void testGetFileHeaderIncludesCssAndTitle() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("Header Title");
        layout.setCssBuilder(new TestCssBuilder());

        String header = layout.getFileHeader();
        assertTrue(header.contains("<title>Header Title</title>"));
        assertTrue(header.contains("<style>/* test css */</style>"));
        assertTrue(header.startsWith("<!DOCTYPE html"));
    }

    @Test
    public void testGetPresentationFooter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("</table>", layout.getPresentationFooter());
    }

    @Test
    public void testGetFileFooter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        String footer = layout.getFileFooter();
        assertTrue(footer.contains("</body></html>"));
    }

    @Test
    public void testComputeConverterName_WithConverterSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();
        SimpleConverter conv = new SimpleConverter();
        String name = layout.computeConverterName(conv);
        assertEquals("Simple", name);
    }

    @Test
    public void testComputeConverterName_WithoutConverterSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();
        NoSuffix conv = new NoSuffix();
        String name = layout.computeConverterName(conv);
        assertEquals("NoSuffix", name);
    }

    /*** 3. Edge cases and exception handling ***/

    @Test
    public void testStartWithValidPattern() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // A literal pattern (no conversion specifiers) is guaranteed to parse.
        layout.setPattern("plain text");
        layout.start();

        assertTrue("Layout should be started after successful parsing", layout.isStarted());
        assertNotNull("Head converter should be non‑null for a valid pattern", layout.head);
    }

    @Test
    public void testStartWithInvalidPatternShouldNotStart() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // This pattern is deliberately malformed to trigger ScanException.
        layout.setPattern("%(");
        layout.start();

        assertFalse("Layout must not be started when pattern is invalid", layout.isStarted());
        // head should remain null because compilation failed.
        assertNull("Head converter should be null after failed start", layout.head);
    }

    @Test
    public void testEffectiveConverterMapMergesDefaultAndContext() {
        // Subclass that provides a default map with one entry.
        TestHTMLLayout layout = new TestHTMLLayout() {
            @Override
            protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
                map.put("defaultKey", () -> null);
                return map;
            }
        };

        // Create a mock Context that returns a map with an overriding entry.
        Context ctx = new Context() {
            private final Map<String, Object> objects = new HashMap<>();

            {
                Map<String, Supplier<DynamicConverter>> ctxMap = new HashMap<>();
                ctxMap.put("defaultKey", () -> null); // overrides defaultKey
                ctxMap.put("contextKey", () -> null);
                objects.put(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, ctxMap);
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
            @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };

        layout.setContext(ctx);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // The map must contain both keys and the context's entry must have overridden the default.
        assertTrue(effective.containsKey("defaultKey"));
        assertTrue(effective.containsKey("contextKey"));
        assertEquals(2, effective.size());
    }

    @Test
    public void testStartNewTableIfLimitReached_TriggersTableReset() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Force the counter to be equal to the limit.
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;

        StringBuilder sb = new StringBuilder();
        layout.startNewTableIfLimitReached(sb);

        String result = sb.toString();
        // After reset we should see a closing table tag followed by a new opening table tag.
        assertTrue(result.contains("</table>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
        // Counter must be reset to 0.
        assertEquals(0L, layout.counter);
    }

    /*** 4. Presentation header contains generated table header row ***/
    @Test
    public void testPresentationHeaderBuildsHeaderRowFromConverters() {
        TestHTMLLayout layout = new TestHTMLLayout() {
            @Override
            protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                // Provide a dummy converter map so that the parser can create a head.
                Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
                map.put("simple", () -> new DynamicConverter<String>() {
                    @Override public String convert(String event) { return event; }
                });
                return map;
            }
        };
        // Use a pattern that will create at least one converter.
        layout.setPattern("%msg");
        layout.start();

        // Ensure head is not null.
        assertNotNull(layout.head);

        String presentationHeader = layout.getPresentationHeader();
        // Header row should contain a <tr class="header"> element.
        assertTrue(presentationHeader.contains("<tr class=\"header\">"));
        // It should also contain at least one <td> cell.
        assertTrue(presentationHeader.contains("<td"));
    }
}
