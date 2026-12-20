package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBaseTest {

    /** Simple concrete implementation of the abstract HTMLLayoutBase for testing. */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        /** Returns an empty default converter map – sufficient for our tests. */
        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return Collections.emptyMap();
        }
    }

    /** Minimal Converter implementation used to build a header row. */
    private static class MessageConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /** Simple CssBuilder that appends a deterministic CSS fragment. */
    private static class SimpleCssBuilder implements CssBuilder {
        @Override
        public void addCss(StringBuilder sbuf) {
            sbuf.append("<style>/* test css */</style>");
        }
    }

    private TestHTMLLayout layout;
    private SimpleCssBuilder cssBuilder;

    @Before
    public void setUp() {
        layout = new TestHTMLLayout();
        cssBuilder = new SimpleCssBuilder();
        layout.setCssBuilder(cssBuilder);
        // set a single converter so that header rows can be generated
        layout.head = new MessageConverter();
    }

    @Test
    public void testPatternGetterSetter() {
        assertNull(layout.getPattern());
        layout.setPattern("%msg");
        assertEquals("%msg", layout.getPattern());
    }

    @Test
    public void testTitleGetterSetter() {
        assertEquals("Logback Log Messages", layout.getTitle());
        layout.setTitle("My Test Title");
        assertEquals("My Test Title", layout.getTitle());
    }

    @Test
    public void testContentType() {
        assertEquals("text/html", layout.getContentType());
    }

    @Test
    public void testFileHeaderContainsTitleAndCss() {
        layout.setTitle("Custom Title");
        String header = layout.getFileHeader();

        // Build the expected header manually using the same logic as the class
        StringBuilder expected = new StringBuilder();
        expected.append("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\"");
        expected.append(" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">");
        expected.append(CoreConstants.LINE_SEPARATOR);
        expected.append("<html>");
        expected.append(CoreConstants.LINE_SEPARATOR);
        expected.append("  <head>");
        expected.append(CoreConstants.LINE_SEPARATOR);
        expected.append("    <title>");
        expected.append("Custom Title");
        expected.append("</title>");
        expected.append(CoreConstants.LINE_SEPARATOR);
        cssBuilder.addCss(expected);
        expected.append(CoreConstants.LINE_SEPARATOR);
        expected.append("  </head>");
        expected.append(CoreConstants.LINE_SEPARATOR);
        expected.append("<body>");
        expected.append(CoreConstants.LINE_SEPARATOR);

        assertEquals(expected.toString(), header);
    }

    @Test
    public void testPresentationHeaderStructure() {
        String presHeader = layout.getPresentationHeader();

        // Basic parts that must be present
        assertThat(presHeader, startsWith("<hr/>"));
        assertThat(presHeader, containsString("<table cellspacing=\"0\">"));
        assertThat(presHeader, containsString("<tr class=\"header\">"));
        // The header row should contain a cell for our MessageConverter
        assertThat(presHeader, containsString("<td class=\"Message\">Message</td>"));
    }

    @Test
    public void testPresentationFooter() {
        assertEquals("</table>", layout.getPresentationFooter());
    }

    @Test
    public void testFileFooter() {
        String footer = layout.getFileFooter();
        StringBuilder expected = new StringBuilder();
        expected.append(CoreConstants.LINE_SEPARATOR);
        expected.append("</body></html>");
        assertEquals(expected.toString(), footer);
    }

    @Test
    public void testComputeConverterName() {
        // Class name ends with "Converter"
        MessageConverter mc = new MessageConverter();
        assertEquals("Message", layout.computeConverterName(mc));

        // Anonymous class without the suffix
        Converter<Object> anon = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };
        String simpleName = anon.getClass().getSimpleName(); // e.g. "HTMLLayoutBaseTest$1"
        assertEquals(simpleName, layout.computeConverterName(anon));
    }

    @Test
    public void testStartNewTableIfLimitReached() {
        // Force the counter to be exactly the limit
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;

        StringBuilder sb = new StringBuilder();
        // head is already set in setUp()
        layout.startNewTableIfLimitReached(sb);

        // Counter should have been reset
        assertEquals(0, layout.counter);

        // The builder must contain the closing table, a new empty paragraph,
        // a new opening table and the header row for the MessageConverter
        String result = sb.toString();
        assertThat(result, containsString("</table>"));
        assertThat(result, containsString("<p></p>"));
        assertThat(result, containsString("<table cellspacing=\"0\">"));
        assertThat(result, containsString("<td class=\"Message\">Message</td>"));
    }

    @Test
    public void testEffectiveConverterMapWithNoContext() {
        // No context is set, and default map is empty – result should be empty
        Map<String, Supplier<DynamicConverter>> map = layout.getEffectiveConverterMap();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testStartDoesNotThrowWhenPatternIsValid() {
        // Use a simple pattern that the Parser can handle without a real Context
        layout.setPattern("%msg");
        // The start method should complete without throwing an exception
        layout.start();
        // Since the pattern is simple and we have no default converters,
        // head will be null (Parser cannot resolve %msg), but the layout should be marked as started.
        assertTrue(layout.isStarted());
    }

    @Test
    public void testStartHandlesInvalidPatternGracefully() {
        // Supply a pattern that is syntactically invalid to trigger ScanException
        layout.setPattern("%invalid{");
        layout.start();
        // Even after an error the layout should NOT be marked as started
        assertFalse(layout.isStarted());
    }
}
