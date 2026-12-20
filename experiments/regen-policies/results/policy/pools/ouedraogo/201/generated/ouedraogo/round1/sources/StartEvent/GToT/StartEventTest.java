package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class StartEventTest {

    /** Helper to create a simple Locator with given line/column numbers. */
    private LocatorImpl createLocator(int line, int column) {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(line);
        locator.setColumnNumber(column);
        return locator;
    }

    /** Helper to create an AttributesImpl with the supplied name/value pairs. */
    private AttributesImpl createAttributes(String... nameValuePairs) {
        AttributesImpl atts = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            // Using empty URI and qName for simplicity.
            atts.addAttribute("", name, name, "CDATA", value);
        }
        return atts;
    }

    /** 1. Verify that the constructor stores a defensive copy of the supplied Attributes. */
    @Test
    public void testGetAttributes_DefensiveCopy() {
        AttributesImpl original = createAttributes("attr1", "value1");
        ElementPath path = new ElementPath();
        LocatorImpl locator = createLocator(10, 20);

        StartEvent event = new StartEvent(path, "ns", "local", "qName", original, locator);

        // Modify the original after construction
        original.addAttribute("", "attr2", "attr2", "CDATA", "value2");

        // The event's attributes should NOT contain the newly added attribute
        Attributes eventAttrs = event.getAttributes();
        assertEquals("Number of attributes should be 1 (defensive copy)", 1, eventAttrs.getLength());
        assertEquals("attr1", eventAttrs.getLocalName(0));
        assertEquals("value1", eventAttrs.getValue(0));
    }

    /** 2. Verify that toString() correctly formats the output when attributes are present. */
    @Test
    public void testToString_WithAttributes() {
        AttributesImpl attrs = createAttributes("id", "123", "name", "test");
        ElementPath path = new ElementPath();
        LocatorImpl locator = createLocator(5, 15);

        StartEvent event = new StartEvent(path, "http://example.com", "local", "myElement", attrs, locator);

        String result = event.toString();

        // Expected format:
        // StartEvent(myElement id="123" name="test")[5,15]
        // Note: there is a space before each attribute pair.
        assertTrue(result.startsWith("StartEvent(myElement"));
        assertTrue(result.contains(" id=\"123\""));
        assertTrue(result.contains(" name=\"test\""));
        assertTrue(result.endsWith("[5,15]"));
    }

    /** 3. Verify that toString() works correctly when there are no attributes. */
    @Test
    public void testToString_NoAttributes() {
        AttributesImpl attrs = new AttributesImpl(); // empty
        ElementPath path = new ElementPath();
        LocatorImpl locator = createLocator(1, 1);

        StartEvent event = new StartEvent(path, "", "", "emptyElem", attrs, locator);

        String result = event.toString();

        // Should contain only the element name and location, no extra spaces for attributes
        assertEquals("StartEvent(emptyElem)  [1,1]", result);
    }

    /** 4. Verify that the constructor throws NullPointerException when a null Attributes object is supplied. */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullAttributes_ThrowsNPE() {
        ElementPath path = new ElementPath();
        LocatorImpl locator = createLocator(0, 0);
        // This should throw NPE because AttributesImpl(null) is not allowed.
        new StartEvent(path, "ns", "local", "qName", null, locator);
    }

    /** 5. Verify inherited getter methods return the values passed to the constructor. */
    @Test
    public void testInheritedGetters() {
        AttributesImpl attrs = createAttributes("a", "b");
        ElementPath path = new ElementPath();
        LocatorImpl locator = createLocator(42, 99);

        StartEvent event = new StartEvent(path, "urn:test", "localName", "qualifiedName", attrs, locator);

        // SaxEvent fields are public, but getters are also defined.
        assertEquals("urn:test", event.getNamespaceURI());
        assertEquals("localName", event.getLocalName());
        assertEquals("qualifiedName", event.getQName());
        assertSame(locator, event.getLocator());
    }

    /** 6. Verify that the stored ElementPath instance is the same object that was supplied. */
    @Test
    public void testElementPathReference() {
        ElementPath path = new ElementPath();
        path.push("root");
        LocatorImpl locator = createLocator(3, 7);
        AttributesImpl attrs = new AttributesImpl();

        StartEvent event = new StartEvent(path, "", "", "elem", attrs, locator);

        // The elementPath field is public final, we can access it directly.
        assertSame("ElementPath should be the same instance supplied to the constructor",
                path, event.elementPath);
    }

    /** 7. Verify that modifying the Attributes object returned by getAttributes() affects the stored state
     * (since the copy is not immutable), but does not affect the original Attributes passed to the constructor. */
    @Test
    public void testAttributesMutableAfterRetrieval() {
        AttributesImpl original = createAttributes("x", "1");
        ElementPath path = new ElementPath();
        LocatorImpl locator = createLocator(8, 8);

        StartEvent event = new StartEvent(path, "", "", "elem", original, locator);

        // Retrieve and modify the stored attributes
        AttributesImpl retrieved = (AttributesImpl) event.getAttributes();
        retrieved.addAttribute("", "y", "y", "CDATA", "2");

        // Verify the event now sees both attributes
        assertEquals(2, event.getAttributes().getLength());

        // The original should still have only one attribute
        assertEquals(1, original.getLength());
    }
}
