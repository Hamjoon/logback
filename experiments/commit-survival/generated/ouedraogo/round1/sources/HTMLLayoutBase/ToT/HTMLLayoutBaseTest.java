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
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBaseTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} used for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        private final Map<String, String> defaultMap = new HashMap<>();

        TestHTMLLayout() {
            // provide a tiny default map – the concrete entries are not important
            defaultMap.put("msg", "MessageConverter");
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        @Override
        public String doLayout(Object event) {
            return null; // not needed for the tests
        }
    }

    /**
     * Very small {@link Converter} implementation that only exists so that the
     * layout can build a header row.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Another dummy converter used to test {@link #computeConverterName(Converter)}.
     */
    private static class NoSuffix extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Simple {@link CssBuilder} that appends a known CSS fragment.
     */
    private static class SimpleCssBuilder implements CssBuilder {
        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append("<style>.test{color:red;}</style>");
        }
    }

    /**
     * Minimal {@link Context} implementation – only the methods required for the
     * tests are actually functional.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        // The remaining methods are not needed for the current tests.
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Simple getters / setters                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void patternSetAndGet() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%msg%n");
        assertEquals("%msg%n", layout.getPattern());
    }

    @Test
    public void titleSetAndGet() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("My Log");
        assertEquals("My Log", layout.getTitle());
    }

    @Test
    public void contentTypeIsHtml() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("text/html", layout.getContentType());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. File header (title + CSS)                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void fileHeaderContainsTitleAndCss() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("Custom Title");
        layout.setCssBuilder(new SimpleCssBuilder());

        String header = layout.getFileHeader();

        // title must appear inside <title> … </title>
        assertThat(header, containsString("<title>Custom Title</title>"));
        // our dummy CSS must be present
        assertThat(header, containsString("<style>.test{color:red;}</style>"));
        // basic structure sanity checks
        assertThat(header, startsWith("<!DOCTYPE html"));
        assertThat(header, endsWith("<body>" + CoreConstants.LINE_SEPARATOR));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Presentation header (date + table header)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void presentationHeaderContainsDateAndHeaderRow() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // build a small converter chain: DummyConverter -> DummyConverter -> null
        DummyConverter c1 = new DummyConverter();
        DummyConverter c2 = new DummyConverter();
        c1.setNext(c2);
        layout.head = c1; // directly inject for the test

        String presHeader = layout.getPresentationHeader();

        // the header must contain the start of a table and a <tr class="header">
        assertThat(presHeader, containsString("<table cellspacing=\"0\">"));
        assertThat(presHeader, containsString("<tr class=\"header\">"));

        // each converter contributes a <td class="Dummy">Dummy</td>
        assertThat(presHeader, containsString("<td class=\"Dummy\">Dummy</td>"));
        // because we have two converters, the fragment must appear twice
        assertEquals(2, countOccurrences(presHeader, "<td class=\"Dummy\">Dummy</td>"));
    }

    @Test
    public void presentationFooterClosesTable() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("</table>", layout.getPresentationFooter());
    }

    @Test
    public void fileFooterClosesHtml() {
        TestHTMLLayout layout = new TestHTMLLayout();
        String footer = layout.getFileFooter();
        assertThat(footer, containsString("</body></html>"));
    }

    /* ---------------------------------------------------------------------- */
    /*  4. start() – successful parsing                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void startWithValidPatternInitialisesLayout() throws Exception {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%msg");           // a simple, valid pattern
        layout.setContext(new SimpleContext());

        layout.start();

        assertTrue("Layout should be started", layout.isStarted());
        assertNotNull("Head converter chain must be built", layout.head);
    }

    /* ---------------------------------------------------------------------- */
    /*  5. start() – pattern that causes ScanException                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void startWithInvalidPatternDoesNotStart() throws Exception {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%(");             // malformed pattern, triggers ScanException
        layout.setContext(new SimpleContext());

        layout.start();

        assertFalse("Layout must not be started when pattern is invalid", layout.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /*  6. Effective converter map merging default + context                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void effectiveConverterMapMergesDefaultAndContext() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // default map already contains {"msg":"MessageConverter"}
        SimpleContext ctx = new SimpleContext();
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("date", "DateConverter");
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);
        layout.setContext(ctx);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // both default and context entries must be present
        assertEquals("MessageConverter", effective.get("msg"));
        assertEquals("DateConverter", effective.get("date"));
    }

    /* ---------------------------------------------------------------------- */
    /*  7. startNewTableIfLimitReached – table rollover                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void startNewTableIfLimitReachedCreatesNewTable() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // set a tiny counter that meets the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;

        // need a head converter so that a header row can be built
        DummyConverter head = new DummyConverter();
        layout.head = head;

        StringBuilder sb = new StringBuilder();
        layout.startNewTableIfLimitReached(sb);

        // old table must be closed and a new one opened
        assertThat(sb.toString(), containsString("</table>"));
        assertThat(sb.toString(), containsString("<table cellspacing=\"0\">"));
        // after rollover the counter is reset
        assertEquals(0, layout.counter);
        // the new table must contain a header row (as built by buildHeaderRowForTable)
        assertThat(sb.toString(), containsString("<tr class=\"header\">"));
    }

    /* ---------------------------------------------------------------------- */
    /*  8. computeConverterName – normal and edge cases                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void computeConverterNameStripsConverterSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();

        DummyConverter conv = new DummyConverter();
        assertEquals("Dummy", layout.computeConverterName(conv));
    }

    @Test
    public void computeConverterNameLeavesNameWhenNoSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();

        NoSuffix conv = new NoSuffix();
        // class name is "NoSuffix", no "Converter" suffix -> unchanged
        assertEquals("NoSuffix", layout.computeConverterName(conv));
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper method to count occurrences of a substring                     */
    /* ---------------------------------------------------------------------- */

    private static int countOccurrences(String text, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }
}
