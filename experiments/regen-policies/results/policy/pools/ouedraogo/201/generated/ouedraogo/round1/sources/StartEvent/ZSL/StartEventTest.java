package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StartEventTest {

    /**
     * Simple concrete implementation of {@link Locator} used only for testing.
     */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getXMLVersion() { return null; }
    }

    /**
     * Helper that creates an {@link AttributesImpl} with the supplied name/value pairs.
     */
    private AttributesImpl createAttributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String localName = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            // uri, localName, qName, type, value
            attrs.addAttribute("", localName, localName, "CDATA", value);
        }
        return attrs;
    }

    @Test
    public void testConstructor_andGetters() {
        // Prepare element path: ["root","child"]
        List<String> pathElements = new ArrayList<>();
        pathElements.add("root");
        pathElements.add("child");
        ElementPath elementPath = new ElementPath(pathElements);

        // Prepare attributes
        AttributesImpl originalAttrs = createAttributes(
                "attr1", "value1",
                "attr2", "value2"
        );

        // Prepare locator
        SimpleLocator locator = new SimpleLocator(12, 34);

        // Create the StartEvent (package‑private constructor is visible because test is in the same package)
        StartEvent event = new StartEvent(elementPath, "http://example.com/ns", "local", "testQName", originalAttrs, locator);

        // Verify elementPath reference is the same object passed in
        assertSame("ElementPath reference should be preserved", elementPath, event.elementPath);

        // Verify attributes are a copy (modifying the original must not affect the event)
        assertNotSame("Attributes instance must be a copy", originalAttrs, event.attributes);
        assertEquals("Number of attributes must be preserved", originalAttrs.getLength(), event.attributes.getLength());

        // Change original and ensure event's copy stays unchanged
        originalAttrs.addAttribute("", "newAttr", "newAttr", "CDATA", "newValue");
        assertEquals("Event should still have original number of attributes",
                2, event.attributes.getLength());

        // Verify attribute content
        assertEquals("attr1", event.attributes.getLocalName(0));
        assertEquals("value1", event.attributes.getValue(0));
        assertEquals("attr2", event.attributes.getLocalName(1));
        assertEquals("value2", event.attributes.getValue(1));

        // Verify getters inherited from SaxEvent
        assertEquals("http://example.com/ns", event.getNamespaceURI());
        assertEquals("local", event.getLocalName());
        assertEquals("testQName", event.getQName());
        assertSame(locator, event.getLocator());
    }

    @Test
    public void testToString_formatAndImmutability() {
        ElementPath elementPath = new ElementPath(); // empty path is fine for this test

        AttributesImpl attrs = createAttributes(
                "first", "1st",
                "second", "2nd"
        );

        SimpleLocator locator = new SimpleLocator(5, 8);

        StartEvent event = new StartEvent(elementPath, "", "", "myTag", attrs, locator);

        // Expected string format:
        // StartEvent(myTag first="1st" second="2nd")  [5,8]
        String expected = "StartEvent(myTag first=\"1st\" second=\"2nd\")  [5,8]";
        assertEquals("toString must match expected format", expected, event.toString());

        // Mutate the original AttributesImpl after construction and ensure toString does NOT change
        attrs.addAttribute("", "third", "third", "CDATA", "3rd");
        String afterMutation = event.toString();
        assertEquals("toString must remain unchanged after original Attributes are mutated", expected, afterMutation);
    }

    @Test
    public void testElementPathBehavior() {
        // Build a path incrementally and verify the stored path reflects the same state
        ElementPath path = new ElementPath();
        path.push("a");
        path.push("b");
        path.push("c");

        AttributesImpl attrs = new AttributesImpl(); // no attributes needed for this test
        SimpleLocator locator = new SimpleLocator(1, 1);

        StartEvent event = new StartEvent(path, "", "", "elem", attrs, locator);

        // The stored path should be the same instance, therefore its size reflects pushes
        assertEquals(3, event.elementPath.size());
        assertEquals("c", event.elementPath.peekLast());
        assertEquals("a", event.elementPath.get(0));

        // Duplicate the path and ensure equality works
        ElementPath duplicate = event.elementPath.duplicate();
        assertEquals(event.elementPath, duplicate);
        assertNotSame(event.elementPath, duplicate);
    }
}
