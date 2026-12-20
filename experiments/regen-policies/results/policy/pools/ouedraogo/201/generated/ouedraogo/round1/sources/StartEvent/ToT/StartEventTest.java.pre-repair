package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StartEventTest {

    /**
     * Simple concrete implementation of {@link Locator} used only for testing.
     */
    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;

        SimpleLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public int getCharacterOffset() { return -1; }
    }

    /**
     * Helper method that creates an {@link AttributesImpl} instance populated with the
     * supplied name/value pairs.
     */
    private AttributesImpl createAttributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            // The AttributesImpl API used here mimics the way SAX parsers populate it.
            attrs.addAttribute("", name, name, "CDATA", value);
        }
        return attrs;
    }

    @Test
    public void constructor_and_getters_work_correctly() {
        // ----- arrange -----
        List<String> parts = new ArrayList<>();
        parts.add("root");
        parts.add("child");
        ElementPath elementPath = new ElementPath(parts);

        AttributesImpl originalAttrs = createAttributes("attr1", "value1", "attr2", "value2");
        SimpleLocator locator = new SimpleLocator(12, 34);

        // ----- act -----
        StartEvent event = new StartEvent(
                elementPath,
                "http://example.com/ns",
                "local",
                "qName",
                originalAttrs,
                locator);

        // ----- assert -----
        // basic SaxEvent fields
        assertEquals("http://example.com/ns", event.namespaceURI);
        assertEquals("local", event.localName);
        assertEquals("qName", event.qName);
        assertSame(locator, event.locator);

        // elementPath must be the same instance passed to the constructor
        assertSame(elementPath, event.elementPath);

        // attributes must be a *copy* of the original (AttributesImpl copies on construction)
        Attributes attrsFromEvent = event.getAttributes();
        assertNotSame(originalAttrs, attrsFromEvent);
        assertEquals(2, attrsFromEvent.getLength());
        assertEquals("attr1", attrsFromEvent.getLocalName(0));
        assertEquals("value1", attrsFromEvent.getValue(0));
        assertEquals("attr2", attrsFromEvent.getLocalName(1));
        assertEquals("value2", attrsFromEvent.getValue(1));

        // mutating the original after construction must NOT affect the event's attributes
        originalAttrs.addAttribute("", "newAttr", "newAttr", "CDATA", "newValue");
        assertEquals(2, attrsFromEvent.getLength()); // still 2
    }

    @Test
    public void toString_without_attributes_formats_correctly() {
        // ----- arrange -----
        ElementPath elementPath = new ElementPath(); // empty path – not used in toString()
        AttributesImpl emptyAttrs = new AttributesImpl(); // no attributes
        SimpleLocator locator = new SimpleLocator(1, 1);

        StartEvent event = new StartEvent(
                elementPath,
                "",
                "",
                "myElement",
                emptyAttrs,
                locator);

        // ----- act -----
        String result = event.toString();

        // ----- assert -----
        // Expected pattern: StartEvent(qName)  [line,column]
        assertThat(result, matchesPattern("^StartEvent\\(myElement\\)  \\[1,1\\]$"));
    }

    @Test
    public void toString_with_multiple_attributes_includes_all_name_value_pairs() {
        // ----- arrange -----
        ElementPath elementPath = new ElementPath();
        AttributesImpl attrs = createAttributes(
                "id", "123",
                "type", "widget",
                "empty", ""
        );
        SimpleLocator locator = new SimpleLocator(99, 7);

        StartEvent event = new StartEvent(
                elementPath,
                "",
                "",
                "widgetElement",
                attrs,
                locator);

        // ----- act -----
        String result = event.toString();

        // ----- assert -----
        // The order of attributes in the string must follow the order stored in AttributesImpl
        String expectedPrefix = "StartEvent(widgetElement)";
        assertTrue("Result should start with the expected prefix", result.startsWith(expectedPrefix));

        // Verify each attribute appears exactly once with the correct formatting
        assertThat(result, containsString(" id=\"123\""));
        assertThat(result, containsString(" type=\"widget\""));
        assertThat(result, containsString(" empty=\"\""));

        // Verify locator information at the end
        assertTrue(result.endsWith("[99,7]"));
    }

    @Test
    public void toString_handles_null_attribute_collection_gracefully() {
        // ----- arrange -----
        // Directly pass null for attributes – the constructor wraps it in AttributesImpl,
        // which treats a null argument as an empty attribute set.
        ElementPath elementPath = new ElementPath();
        SimpleLocator locator = new SimpleLocator(5, 10);

        StartEvent event = new StartEvent(
                elementPath,
                "",
                "",
                "nullAttrElement",
                null,
                locator);

        // ----- act -----
        String result = event.toString();

        // ----- assert -----
        // Should not throw and should behave like an empty attribute list
        assertThat(result, matchesPattern("^StartEvent\\(nullAttrElement\\)  \\[5,10\\]$"));
    }
}
