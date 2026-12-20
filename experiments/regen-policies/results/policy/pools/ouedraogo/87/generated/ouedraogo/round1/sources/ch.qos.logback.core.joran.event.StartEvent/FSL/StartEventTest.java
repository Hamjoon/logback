package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import java.util.Arrays;

import static org.junit.Assert.*;

public class StartEventTest {

    /**
     * Helper to create a LocatorImpl with given line/column numbers.
     */
    private static Locator locator(int line, int column) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(line);
        loc.setColumnNumber(column);
        return loc;
    }

    /**
     * Helper to create an AttributesImpl with a set of name/value pairs.
     */
    private static AttributesImpl attributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            // Parameters: uri, localName, qName, type, value
            attrs.addAttribute("", name, name, "CDATA", value);
        }
        return attrs;
    }

    @Test
    public void testConstructorAndGetters() {
        // element path
        ElementPath path = new ElementPath(Arrays.asList("root", "child"));
        // attributes
        AttributesImpl attrs = attributes("id", "42", "type", "example");
        // locator
        Locator loc = locator(12, 34);

        StartEvent ev = new StartEvent(path, "http://ns", "local", "qName", attrs, loc);

        // verify stored elementPath is the same instance (no defensive copy required by spec)
        assertSame(path, ev.elementPath);

        // verify attributes are copied (different instance)
        assertNotSame(attrs, ev.getAttributes());
        assertEquals(attrs.getLength(), ev.getAttributes().getLength());
        for (int i = 0; i < attrs.getLength(); i++) {
            assertEquals(attrs.getLocalName(i), ev.getAttributes().getLocalName(i));
            assertEquals(attrs.getValue(i), ev.getAttributes().getValue(i));
        }

        // verify SaxEvent fields via getters
        assertEquals("http://ns", ev.getNamespaceURI());
        assertEquals("local", ev.getLocalName());
        assertEquals("qName", ev.getQName());
        assertSame(loc, ev.getLocator());
    }

    @Test
    public void testAttributesCopyIsIndependent() {
        AttributesImpl original = attributes("key", "value1");
        Locator loc = locator(1, 1);
        ElementPath path = new ElementPath();

        StartEvent ev = new StartEvent(path, "", "", "elem", original, loc);

        // modify original after construction
        original.addAttribute("", "key2", "key2", "CDATA", "value2");

        // the event's attributes must not see the new attribute
        Attributes eventAttrs = ev.getAttributes();
        assertEquals(1, eventAttrs.getLength());
        assertEquals("key", eventAttrs.getLocalName(0));
        assertEquals("value1", eventAttrs.getValue(0));
    }

    @Test
    public void testToStringWithMultipleAttributes() {
        ElementPath path = new ElementPath();
        AttributesImpl attrs = attributes("id", "123", "name", "John Doe");
        Locator loc = locator(5, 8);
        StartEvent ev = new StartEvent(path, "", "", "myElement", attrs, loc);

        String expected = "StartEvent(myElement id=\"123\" name=\"John Doe\")  [5,8]";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void testToStringWithoutAttributes() {
        ElementPath path = new ElementPath();
        AttributesImpl emptyAttrs = new AttributesImpl(); // no attributes
        Locator loc = locator(3, 7);
        StartEvent ev = new StartEvent(path, "", "", "emptyElem", emptyAttrs, loc);

        String expected = "StartEvent(emptyElem)  [3,7]";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void testElementPathBehaviour() {
        // Build a path, push a component, then create the event.
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("branch");

        AttributesImpl attrs = new AttributesImpl();
        Locator loc = locator(9, 2);
        StartEvent ev = new StartEvent(path, "", "", "branchElem", attrs, loc);

        // The stored path should reflect the same structure.
        assertEquals(2, ev.elementPath.size());
        assertEquals("root", ev.elementPath.get(0));
        assertEquals("branch", ev.elementPath.get(1));

        // Ensure duplicate creates an equal but distinct object.
        ElementPath dup = ev.elementPath.duplicate();
        assertEquals(ev.elementPath, dup);
        assertNotSame(ev.elementPath, dup);
    }

    @Test
    public void testLocatorValuesInToString() {
        Locator loc = locator(100, 200);
        StartEvent ev = new StartEvent(new ElementPath(), "", "", "testElem", new AttributesImpl(), loc);
        String s = ev.toString();

        // Verify that line and column numbers appear exactly as set.
        assertTrue(s.contains("[100,200]"));
    }
}
