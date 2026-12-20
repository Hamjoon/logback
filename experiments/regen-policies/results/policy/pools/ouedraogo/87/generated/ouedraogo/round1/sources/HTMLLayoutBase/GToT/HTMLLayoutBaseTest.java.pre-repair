package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.html.CssBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class HTMLLayoutBaseTest {

    /** --------------------------------------------------------------------
     *  Minimal concrete subclass of HTMLLayoutBase used for testing.
     *  ----------------------------------------------------------------- */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        private final Map<String, String> defaultMap;

        TestHTMLLayout() {
            this.defaultMap = new HashMap<String, String>();
        }

        TestHTMLLayout(Map<String, String> defaultMap) {
            this.defaultMap = defaultMap;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        // expose protected members for the test suite
        public void setHead(Converter<String> h) {
            this.head = h;
        }

        public Converter<String> getHead() {
            return this.head;
        }

        public void setCounter(long c) {
            this.counter = c;
        }

        public long getCounter() {
            return this.counter;
        }

        public String publicComputeConverterName(Converter<String> c) {
            return computeConverterName(c);
        }

        public void publicStartNewTableIfLimitReached(StringBuilder sb) {
            startNewTableIfLimitReached(sb);
        }
    }

    /** --------------------------------------------------------------------
     *  Simple CssBuilder implementation that appends a known CSS snippet.
     *  ----------------------------------------------------------------- */
    private static class SimpleCssBuilder implements CssBuilder {
        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append("<style>body{background:#fff;}</style>");
        }
    }

    /** --------------------------------------------------------------------
     *  Dummy converters used to verify header‑row generation and name extraction.
     *  ----------------------------------------------------------------- */
    private static class FirstConverter extends Converter<String> {
        @Override
        public String convert(String event) { return ""; }
    }

    private static class SecondConverter extends Converter<String> {
        @Override
        public String convert(String event) { return ""; }
    }

    private static class NoSuffix extends Converter<String> {
        @Override
        public String convert(String event) { return ""; }
    }

    /** --------------------------------------------------------------------
     *  1. setPattern / getPattern basic behaviour
     *  ----------------------------------------------------------------- */
    @Test
    public void testPatternSetGet() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%msg");
        assertEquals("%msg", layout.getPattern());

        layout.setPattern(null);
        assertNull(layout.getPattern());
    }

    /** --------------------------------------------------------------------
     *  2. CssBuilder getter / setter
     *  ----------------------------------------------------------------- */
    @Test
    public void testCssBuilderSetGet() {
        TestHTMLLayout layout = new TestHTMLLayout();
        CssBuilder builder = new SimpleCssBuilder();
        layout.setCssBuilder(builder);
        assertSame(builder, layout.getCssBuilder());
    }

    /** --------------------------------------------------------------------
     *  3. start() – valid pattern should initialise the layout
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartWithValidPattern() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%msg");
        layout.start();
        assertTrue(layout.isStarted());
        assertNotNull("head must be initialised for a valid pattern", layout.getHead());
    }

    /** --------------------------------------------------------------------
     *  4. start() – invalid pattern must leave the layout stopped
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartWithInvalidPattern() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // a pattern that the Parser cannot parse (unbalanced '(')
        layout.setPattern("%(");
        layout.start();
        assertFalse("Layout must not be started when pattern is invalid", layout.isStarted());
        assertNull("head must stay null after a parsing error", layout.getHead());
    }

    /** --------------------------------------------------------------------
     *  5. getEffectiveConverterMap – default map only (no context)
     *  ----------------------------------------------------------------- */
    @Test
    public void testEffectiveConverterMapDefaultOnly() {
        Map<String, String> defaults = new HashMap<String, String>();
        defaults.put("foo", "bar");
        TestHTMLLayout layout = new TestHTMLLayout(defaults);
        Map<String, String> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertEquals("bar", effective.get("foo"));
    }

    /** --------------------------------------------------------------------
     *  6. Title handling
     *  ----------------------------------------------------------------- */
    @Test
    public void testTitleSetGet() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("My Test Title");
        assertEquals("My Test Title", layout.getTitle());
    }

    /** --------------------------------------------------------------------
     *  7. Content type constant
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetContentType() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("text/html", layout.getContentType());
    }

    /** --------------------------------------------------------------------
     *  8. getFileHeader – must contain title and CSS supplied by CssBuilder
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetFileHeader() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("HeaderTitle");
        layout.setCssBuilder(new SimpleCssBuilder());

        String header = layout.getFileHeader();
        assertTrue(header.contains("<title>HeaderTitle</title>"));
        assertTrue(header.contains("<style>body{background:#fff;}</style>"));
        assertTrue(header.startsWith("<!DOCTYPE html"));
    }

    /** --------------------------------------------------------------------
     *  9. getPresentationHeader – must contain the table header row built from converters
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetPresentationHeader() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // chain two converters: FirstConverter -> SecondConverter
        FirstConverter first = new FirstConverter();
        SecondConverter second = new SecondConverter();
        first.setNext(second);
        layout.setHead(first);

        String presentationHeader = layout.getPresentationHeader();

        // verify that the generated header row contains the expected column names
        assertTrue(presentationHeader.contains("<td class=\"First\">First</td>"));
        assertTrue(presentationHeader.contains("<td class=\"Second\">Second</td>"));
        assertTrue(presentationHeader.contains("<table"));
    }

    /** --------------------------------------------------------------------
     *  10. getPresentationFooter – simple constant
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetPresentationFooter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("</table>", layout.getPresentationFooter());
    }

    /** --------------------------------------------------------------------
     *  11. getFileFooter – simple constant
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetFileFooter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        String footer = layout.getFileFooter();
        assertTrue(footer.contains("</body></html>"));
    }

    /** --------------------------------------------------------------------
     *  12. startNewTableIfLimitReached – counter below limit (no change)
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartNewTableIfLimitReachedBelowLimit() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setCounter(CoreConstants.TABLE_ROW_LIMIT - 1);
        StringBuilder sb = new StringBuilder("existing");
        layout.publicStartNewTableIfLimitReached(sb);
        assertEquals("existing", sb.toString());
    }

    /** --------------------------------------------------------------------
     *  13. startNewTableIfLimitReached – counter at/above limit (new table inserted)
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartNewTableIfLimitReachedAtLimit() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setCounter(CoreConstants.TABLE_ROW_LIMIT);
        StringBuilder sb = new StringBuilder("prefix");
        layout.publicStartNewTableIfLimitReached(sb);
        String result = sb.toString();

        assertTrue(result.startsWith("prefix</table>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
        // after a reset the counter must be zero
        assertEquals(0L, layout.getCounter());
    }

    /** --------------------------------------------------------------------
     *  14. computeConverterName – typical “XXXConverter” name
     *  ----------------------------------------------------------------- */
    @Test
    public void testComputeConverterNameWithSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();
        FirstConverter conv = new FirstConverter();
        String name = layout.publicComputeConverterName(conv);
        assertEquals("First", name);
    }

    /** --------------------------------------------------------------------
     *  15. computeConverterName – class name without “Converter” suffix
     *  ----------------------------------------------------------------- */
    @Test
    public void testComputeConverterNameWithoutSuffix() {
        TestHTMLLayout layout = new TestHTMLLayout();
        NoSuffix conv = new NoSuffix();
        String name = layout.publicComputeConverterName(conv);
        // the simple class name is “NoSuffix”
        assertEquals("NoSuffix", name);
    }
}
