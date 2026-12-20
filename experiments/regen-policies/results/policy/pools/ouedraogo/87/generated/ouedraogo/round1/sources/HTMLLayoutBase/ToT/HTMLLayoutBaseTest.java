package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBaseTest {

    /** --------------------------------------------------------------------
     *  Helper implementations used only for the tests
     *  -------------------------------------------------------------------*/

    /** Minimal {@link Context} implementation that stores objects in a map. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        // ----- the remaining Context methods are not needed for the tests -----
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator generator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that only records the messages it receives. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        // ----- unused methods -------------------------------------------------
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, Throwable t) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, int i, Throwable t) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, int i, Throwable t) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, int i, Throwable t) {}
        @Override public void addInfo(String msg, int i, Throwable t) {}
        @Override public void addWarn(String msg, int i, Throwable t) {}
        @Override public void addError(String msg, int i, Throwable t) {}
        @Override public void add(Status status) {}
        @Override public int getCount() { return statusList.size(); }
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
        @Override public void addInfo(String msg, Throwable ex, int i, int i1) {}
        @Override public void addWarn(String msg, Throwable ex, int i, int i1) {}
        @Override public void addError(String msg, Throwable ex, int i, int i1) {}
    }

    /** Simple {@link CssBuilder} that appends a known CSS snippet. */
    private static class SimpleCssBuilder implements CssBuilder {
        @Override public void addCss(StringBuilder sbuf) {
            sbuf.append("\n    <style type=\"text/css\">.test{color:red;}</style>\n");
        }
    }

    /** Minimal concrete subclass of {@link HTMLLayoutBase} for testing. */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        TestHTMLLayout() {
            // provide a dummy CssBuilder – tests can replace it later
            this.cssBuilder = new SimpleCssBuilder();
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // return a map with a single entry so we can verify merging behaviour
            Map<String, String> map = new HashMap<>();
            map.put("defaultKey", "defaultValue");
            return map;
        }
    }

    /** Simple {@link Converter} implementation that does not really convert anything. */
    private static class DummyConverter extends Converter<String> {
        private final String name;
        private Converter<String> next;

        DummyConverter(String name) {
            this.name = name;
        }

        @Override
        public String convert(String event) {
            return name;
        }

        @Override
        public void setNext(Converter<String> next) {
            this.next = next;
        }

        @Override
        public Converter<String> getNext() {
            return next;
        }
    }

    private TestHTMLLayout layout;
    private SimpleContext context;

    @Before
    public void setUp() {
        layout = new TestHTMLLayout();
        context = new SimpleContext();
        layout.setContext(context);
    }

    /** --------------------------------------------------------------
     *  1. pattern getter / setter
     *  --------------------------------------------------------------*/
    @Test
    public void patternSetAndGet() {
        String pattern = "%msg%n";
        layout.setPattern(pattern);
        assertEquals(pattern, layout.getPattern());
    }

    /** --------------------------------------------------------------
     *  2. title getter / setter
     *  --------------------------------------------------------------*/
    @Test
    public void titleSetAndGet() {
        String newTitle = "My Test Log";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }

    /** --------------------------------------------------------------
     *  3. content type
     *  --------------------------------------------------------------*/
    @Test
    public void contentTypeIsHtml() {
        assertEquals("text/html", layout.getContentType());
    }

    /** --------------------------------------------------------------
     *  4. file header contains doctype, title and css supplied by CssBuilder
     *  --------------------------------------------------------------*/
    @Test
    public void fileHeaderContainsDoctypeTitleAndCss() {
        layout.setTitle("Header Test");
        String header = layout.getFileHeader();

        // doctype line
        assertThat(header, containsString("<!DOCTYPE html PUBLIC"));
        // title
        assertThat(header, containsString("<title>Header Test</title>"));
        // CSS snippet added by SimpleCssBuilder
        assertThat(header, containsString("<style type=\"text/css\">.test{color:red;}</style>"));
        // ends with opening <body>
        assertTrue(header.trim().endsWith("<body>"));
    }

    /** --------------------------------------------------------------
     *  5. effective converter map merges default map and context map
     *  --------------------------------------------------------------*/
    @Test
    public void effectiveConverterMapMergesDefaultAndContext() {
        // put a context‑specific entry
        Map<String, String> ctxMap = new HashMap<>();
        ctxMap.put("contextKey", "contextValue");
        ctxMap.put("defaultKey", "overriddenByContext"); // should override default
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // contains both entries, with the context one overriding the default
        assertEquals("overriddenByContext", effective.get("defaultKey"));
        assertEquals("contextValue", effective.get("contextKey"));
        // size should be 2
        assertEquals(2, effective.size());
    }

    /** --------------------------------------------------------------
     *  6. start() parses a valid pattern and marks layout as started
     *  --------------------------------------------------------------*/
    @Test
    public void startWithValidPatternSetsStartedFlag() {
        layout.setPattern("%msg"); // a simple, valid pattern for Logback
        layout.start();

        assertTrue("Layout should be started after a valid pattern", layout.isStarted());
        assertNotNull("Head converter should be non‑null after successful start", layout.head);
    }

    /** --------------------------------------------------------------
     *  7. start() with an invalid pattern records an error and does not start
     *  --------------------------------------------------------------*/
    @Test
    public void startWithInvalidPatternDoesNotStartAndAddsError() {
        // an obviously malformed pattern – the parser will throw ScanException
        layout.setPattern("%unknown{"); // missing closing brace

        layout.start();

        assertFalse("Layout must not be started when pattern is invalid", layout.isStarted());
        // the SimpleStatusManager should have captured at least one error status
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.getCopyOfStatusList(), is(not(empty())));
    }

    /** --------------------------------------------------------------
     *  8. computeConverterName – with and without the “Converter” suffix
     *  --------------------------------------------------------------*/
    @Test
    public void computeConverterNameHandlesSuffixCorrectly() {
        // class name ends with “Converter”
        DummyConverter converterWithSuffix = new DummyConverter("dummy");
        // using an anonymous subclass whose simple name is “AnonymousConverter”
        Converter<String> withSuffix = new DummyConverter("x") {
            @Override public String toString() { return "AnonymousConverter"; }
        };
        // class name without the suffix
        Converter<String> withoutSuffix = new Converter<String>() {
            @Override public String convert(String event) { return ""; }
        };

        // reflection to invoke the protected method
        String name1 = invokeComputeConverterName(converterWithSuffix);
        String name2 = invokeComputeConverterName(withoutSuffix);

        // For a class named “DummyConverter” the result should be “Dummy”
        assertEquals("Dummy", name1);
        // For the anonymous class without “Converter” in its name the full simple name is returned
        assertThat(name2, containsString("Anonymous"));
    }

    private String invokeComputeConverterName(Converter<String> c) {
        try {
            java.lang.reflect.Method m = HTMLLayoutBase.class.getDeclaredMethod("computeConverterName", Converter.class);
            m.setAccessible(true);
            return (String) m.invoke(layout, c);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** --------------------------------------------------------------
     *  9. presentation header contains date, table start and a header row built from converters
     *  --------------------------------------------------------------*/
    @Test
    public void presentationHeaderContainsHeaderRowFromConverters() {
        // Build a small converter chain: FirstConverter -> SecondConverter
        DummyConverter first = new DummyConverter("first") {
            @Override public String toString() { return "FirstConverter"; }
        };
        DummyConverter second = new DummyConverter("second") {
            @Override public String toString() { return "SecondConverter"; }
        };
        first.setNext(second);
        layout.head = first; // directly set protected field

        String presHeader = layout.getPresentationHeader();

        // The header must contain the opening <table> tag
        assertThat(presHeader, containsString("<table cellspacing=\"0\">"));
        // It must contain a <tr class="header"> row
        assertThat(presHeader, containsString("<tr class=\"header\">"));
        // Each converter contributes a <td class="X">X</td> cell where X is the stripped name
        assertThat(presHeader, containsString("<td class=\"First\">First</td>"));
        assertThat(presHeader, containsString("<td class=\"Second\">Second</td>"));
    }

    /** --------------------------------------------------------------
     * 10. presentation footer simply closes the table
     * --------------------------------------------------------------*/
    @Test
    public void presentationFooterClosesTable() {
        assertEquals("</table>", layout.getPresentationFooter());
    }

    /** --------------------------------------------------------------
     * 11. file footer ends with </body></html>
     * --------------------------------------------------------------*/
    @Test
    public void fileFooterEndsWithBodyAndHtmlClose() {
        String footer = layout.getFileFooter();
        assertTrue(footer.trim().endsWith("</body></html>"));
    }

    /** --------------------------------------------------------------
     * 12. startNewTableIfLimitReached resets the counter and inserts a new table header
     * --------------------------------------------------------------*/
    @Test
    public void startNewTableIfLimitReachedCreatesNewTableWhenLimitExceeded() {
        // arrange: set counter just above the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        // a tiny converter chain so we can verify the header row is regenerated
        DummyConverter one = new DummyConverter("one") {
            @Override public String toString() { return "OneConverter"; }
        };
        layout.head = one;

        StringBuilder sb = new StringBuilder();
        layout.startNewTableIfLimitReached(sb);

        String result = sb.toString();

        // counter must have been reset to 0
        assertEquals(0, layout.counter);
        // the old table must be closed and a new one opened
        assertThat(result, containsString("</table>"));
        assertThat(result, containsString("<table cellspacing=\"0\">"));
        // the new header row must be present
        assertThat(result, containsString("<tr class=\"header\">"));
        assertThat(result, containsString("<td class=\"One\">One</td>"));
    }
}
