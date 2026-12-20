package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBaseTest {

    /**
     * Minimal concrete subclass of {@link HTMLLayoutBase} for testing purposes.
     * Uses {@code String} as the event type.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        // expose protected helpers for testing
        public String publicComputeConverterName(Converter<String> c) {
            return computeConverterName(c);
        }

        public void publicStartNewTableIfLimitReached(StringBuilder sbuf) {
            startNewTableIfLimitReached(sbuf);
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            // a dummy entry – the actual class does not need to exist for the test
            map.put("msg", "ch.qos.logback.core.pattern.MessageConverter");
            return map;
        }

        @Override
        public String doLayout(String event) {
            // simple echo implementation – not used in these tests
            return event;
        }
    }

    /**
     * Simple {@link CssBuilder} implementation that appends a known CSS fragment.
     */
    private static class TestCssBuilder implements CssBuilder {
        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append("/* test css */");
        }
    }

    /**
     * Dummy converter whose simple class name ends with "Converter".
     */
    private static class DummyOneConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return "one";
        }
    }

    /**
     * Dummy converter whose simple class name does NOT end with "Converter".
     */
    private static class SimpleConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return "simple";
        }
    }

    /** -------------------------------------------------------------
     *  Basic getter / setter tests
     *  ------------------------------------------------------------- */
    @Test
    public void testPatternGetterSetter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertNull(layout.getPattern());

        layout.setPattern("%msg");
        assertEquals("%msg", layout.getPattern());
    }

    @Test
    public void testTitleGetterSetter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("Logback Log Messages", layout.getTitle());

        layout.setTitle("My Test Title");
        assertEquals("My Test Title", layout.getTitle());
    }

    @Test
    public void testCssBuilderGetterSetter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertNull(layout.getCssBuilder());

        CssBuilder builder = new TestCssBuilder();
        layout.setCssBuilder(builder);
        assertSame(builder, layout.getCssBuilder());
    }

    @Test
    public void testContentType() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("text/html", layout.getContentType());
    }

    /** -------------------------------------------------------------
     *  getFileHeader – verifies DOCTYPE, title and CSS injection
     *  ------------------------------------------------------------- */
    @Test
    public void testGetFileHeaderIncludesCssAndTitle() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setTitle("Header Test");
        layout.setCssBuilder(new TestCssBuilder());

        String header = layout.getFileHeader();

        assertTrue(header.contains("<!DOCTYPE html"));
        assertTrue(header.contains("<title>Header Test</title>"));
        assertTrue(header.contains("/* test css */"));
        // ensure the header ends with opening <body> tag
        assertTrue(header.trim().endsWith("<body>"));
    }

    /** -------------------------------------------------------------
     *  getPresentationHeader – basic structure check (date is dynamic)
     *  ------------------------------------------------------------- */
    @Test
    public void testGetPresentationHeaderStructure() {
        TestHTMLLayout layout = new TestHTMLLayout();
        String presHeader = layout.getPresentationHeader();

        assertTrue(presHeader.startsWith("<hr/>"));
        assertTrue(presHeader.contains("<table cellspacing=\"0\">"));
        assertTrue(presHeader.contains("<tr class=\"header\">"));
    }

    /** -------------------------------------------------------------
     *  getPresentationFooter – simple constant check
     *  ------------------------------------------------------------- */
    @Test
    public void testGetPresentationFooter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        assertEquals("</table>", layout.getPresentationFooter());
    }

    /** -------------------------------------------------------------
     *  getFileFooter – simple constant check
     *  ------------------------------------------------------------- */
    @Test
    public void testGetFileFooter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        String footer = layout.getFileFooter();
        assertTrue(footer.contains("</body></html>"));
    }

    /** -------------------------------------------------------------
     *  start() – successful parsing of a valid pattern
     *  ------------------------------------------------------------- */
    @Test
    public void testStartWithValidPattern() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%msg"); // a pattern that the real Parser can handle
        layout.start();

        assertTrue("Layout should be marked as started", layout.isStarted());
        assertNotNull("Head converter chain should be created", layout.head);
    }

    /**
     *  start() – when the pattern cannot be parsed, the layout must not be started.
     *  The pattern "%(" is syntactically incorrect and triggers a ScanException
     *  in the real Parser implementation.
     */
    @Test
    public void testStartWithInvalidPatternDoesNotStart() {
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setPattern("%("); // intentionally malformed pattern
        layout.start();

        assertFalse("Layout must NOT be started when pattern is invalid", layout.isStarted());
        // head should remain null because compilation failed
        assertNull(layout.head);
    }

    /** -------------------------------------------------------------
     *  getEffectiveConverterMap – merges default map (no context supplied)
     *  ------------------------------------------------------------- */
    @Test
    public void testEffectiveConverterMapMergesDefaultOnly() {
        TestHTMLLayout layout = new TestHTMLLayout();
        // No context is set, so only the default map should be present
        Map<String, String> effective = layout.getEffectiveConverterMap();

        assertNotNull(effective);
        assertEquals("MessageConverter", effective.get("msg"));
    }

    /** -------------------------------------------------------------
     *  computeConverterName – normal and edge cases
     *  ------------------------------------------------------------- */
    @Test
    public void testComputeConverterNameStripping() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Converter with "Converter" suffix
        DummyOneConverter dummy = new DummyOneConverter();
        String name = layout.publicComputeConverterName(dummy);
        assertEquals("DummyOne", name);

        // Converter without the suffix
        SimpleConverter simple = new SimpleConverter();
        String simpleName = layout.publicComputeConverterName(simple);
        assertEquals("SimpleConverter", simpleName);
    }

    /** -------------------------------------------------------------
     *  startNewTableIfLimitReached – table reset logic
     *  ------------------------------------------------------------- */
    @Test
    public void testStartNewTableIfLimitReachedResetsCounterAndAddsHeader() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Build a tiny converter chain: DummyOneConverter -> DummyTwoConverter
        DummyOneConverter first = new DummyOneConverter();
        DummyOneConverter second = new DummyOneConverter(); // reuse class for simplicity
        first.setNext(second);
        layout.head = first;

        // Force the counter to be at the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;

        StringBuilder sb = new StringBuilder();
        layout.publicStartNewTableIfLimitReached(sb);

        // Counter must be reset to 0
        assertEquals(0, layout.counter);

        // Verify the expected fragments are present
        String result = sb.toString();
        assertTrue(result.contains("</table>"));
        assertTrue(result.contains("<table cellspacing=\"0\">"));
        // Header row must be rebuilt – check for the <tr class="header">
        assertTrue(result.contains("<tr class=\"header\">"));
        // Verify that a <td> element for each converter exists with the stripped class name
        assertTrue(result.contains("<td class=\"DummyOne\">DummyOne</td>"));
        // The second converter has the same class name, so it should appear twice
        assertTrue(result.indexOf("<td class=\"DummyOne\">DummyOne</td>") != result.lastIndexOf("<td class=\"DummyOne\">DummyOne</td>"));
    }
}
