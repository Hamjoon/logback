package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link StartEvent}.
 * <p>
 * The tests verify:
 * <ul>
 *   <li>Attributes are correctly copied (the original {@link Attributes} instance can be mutated
 *       after construction without affecting the {@link StartEvent} instance).</li>
 *   <li>The {@link ElementPath} reference supplied to the constructor is stored as‑is.</li>
 *   <li>The {@link #toString()} representation matches the expected format for
 *       various combinations of attributes and locator information.</li>
 * </ul>
 */
public class StartEventTest {

    /**
     * Simple concrete implementation of {@link Locator} that allows us to set
     * line and column numbers. All other methods return default values.
     */
    private static class SimpleLocator implements Locator {
        private int lineNumber;
        private int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override
        public String getPublicId() {
            return null;
        }

        @Override
        public String getSystemId() {
            return null;
        }

        @Override
        public int getLineNumber() {
            return lineNumber;
        }

        @Override
        public int getColumnNumber() {
            return columnNumber;
        }

        @Override
        public int getCharacterOffset() {
            return -1;
        }
    }

    /**
     * Helper method that creates a {@link StartEvent} with the supplied
     * attribute set and locator.
     */
    private StartEvent createEvent(Attributes attrs, Locator locator) {
        ElementPath path = new ElementPath(); // an empty path is sufficient for our tests
        return new StartEvent(path,
                "http://example.com/ns",
                "localName",
                "qName",
                attrs,
                locator);
    }

    @Test
    public void testGetAttributesReturnsCopyAndIsImmutable() {
        // Prepare original attributes with a single entry
        AttributesImpl originalAttrs = new AttributesImpl();
        originalAttrs.addAttribute("", "attr1", "attr1", "CDATA", "value1");

        SimpleLocator locator = new SimpleLocator(1, 1);
        StartEvent event = createEvent(originalAttrs, locator);

        // Verify that the event holds the same data as the original at construction time
        Attributes eventAttrs = event.getAttributes();
        assertEquals("value1", eventAttrs.getValue("attr1"));
        assertEquals(1, eventAttrs.getLength());

        // Mutate the original AttributesImpl after event creation
        originalAttrs.addAttribute("", "attr2", "attr2", "CDATA", "value2");

        // The event must NOT see the new attribute (copy semantics)
        assertEquals("value1", eventAttrs.getValue("attr1"));
        assertNull(eventAttrs.getValue("attr2"));
        assertEquals(1, eventAttrs.getLength());
    }

    @Test
    public void testElementPathReferenceIsPreserved() {
        ElementPath path = new ElementPath();
        path.push("root");
        SimpleLocator locator = new SimpleLocator(2, 5);
        // Build the event with the prepared path
        StartEvent event = new StartEvent(path,
                "ns", "local", "qName",
                null, // no attributes
                locator);

        // The stored elementPath should be the exact same instance we passed
        assertSame("ElementPath reference should be preserved", path, event.elementPath);
    }

    @Test
    public void testToStringWithMultipleAttributes() {
        // Build attributes: attrA="A", attrB="B"
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attrA", "attrA", "CDATA", "A");
        attrs.addAttribute("", "attrB", "attrB", "CDATA", "B");

        SimpleLocator locator = new SimpleLocator(10, 20);
        StartEvent event = createEvent(attrs, locator);

        String expected = "StartEvent(qName attrA=\"A\" attrB=\"B\")  [10,20]";
        assertEquals("toString() should list all attributes in order and locator info",
                expected, event.toString());
    }

    @Test
    public void testToStringWithoutAttributes() {
        SimpleLocator locator = new SimpleLocator(7, 3);
        StartEvent event = createEvent(null, locator);

        String expected = "StartEvent(qName)  [7,3]";
        assertEquals("toString() should handle null attributes gracefully",
                expected, event.toString());
    }

    @Test
    public void testToStringReflectsLocatorSnapshot() {
        // Create a mutable locator that we will change after event construction
        SimpleLocator mutableLocator = new SimpleLocator(5, 5);
        StartEvent event = createEvent(null, mutableLocator);

        // Change the locator's line/column after the event has been created
        mutableLocator.lineNumber = 99;
        mutableLocator.columnNumber = 88;

        // The event's toString() must reflect the *current* state of the locator
        // because StartEvent stores the locator reference directly (no defensive copy).
        String expected = "StartEvent(qName)  [99,88]";
        assertEquals("toString() should reflect the locator's current values",
                expected, event.toString());
    }
}
