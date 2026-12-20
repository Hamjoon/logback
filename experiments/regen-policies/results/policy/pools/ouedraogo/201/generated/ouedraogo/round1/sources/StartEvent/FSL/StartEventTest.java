package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class StartEventTest {

    private LocatorImpl makeLocator(int line, int column) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(line);
        loc.setColumnNumber(column);
        return loc;
    }

    @Test
    public void constructorCopiesAttributes() {
        // original attribute set
        AttributesImpl original = new AttributesImpl();
        original.addAttribute("", "id", "id", "CDATA", "42");
        original.addAttribute("", "name", "name", "CDATA", "test");

        ElementPath path = new ElementPath();
        LocatorImpl loc = makeLocator(5, 12);
        StartEvent ev = new StartEvent(path, "uri", "local", "qName", original, loc);

        // modify original after construction – the event must keep its own copy
        original.setValue(0, "999");
        original.removeAttribute(1);

        Attributes copy = ev.getAttributes();
        assertEquals(2, copy.getLength());
        assertEquals("id", copy.getLocalName(0));
        assertEquals("42", copy.getValue(0));
        assertEquals("name", copy.getLocalName(1));
        assertEquals("test", copy.getValue(1));
    }

    @Test
    public void getAttributesReturnsSameInstance() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "key", "key", "CDATA", "value");

        StartEvent ev = new StartEvent(new ElementPath(), "", "", "elem", attrs, makeLocator(1, 1));
        // the returned reference should be the same object stored inside the event
        assertSame(ev.attributes, ev.getAttributes());
    }

    @Test
    public void toStringFormatsWithAttributesAndLocator() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        attrs.addAttribute("", "type", "type", "CDATA", "alpha");

        ElementPath path = new ElementPath();
        LocatorImpl loc = makeLocator(10, 20);
        StartEvent ev = new StartEvent(path, "", "", "myTag", attrs, loc);

        String expected = "StartEvent(myTag id=\"123\" type=\"alpha\")  [10,20]";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void toStringHandlesNullAttributesGracefully() {
        ElementPath path = new ElementPath();
        LocatorImpl loc = makeLocator(7, 3);
        StartEvent ev = new StartEvent(path, "", "", "emptyTag", null, loc);

        String expected = "StartEvent(emptyTag)  [7,3]";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void elementPathIsStoredUnmodified() {
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");

        StartEvent ev = new StartEvent(path, "", "", "elem", null, makeLocator(2, 2));

        // The stored path must be the same instance passed to the constructor
        assertSame(path, ev.elementPath);
        assertEquals(2, ev.elementPath.size());
        assertEquals("root", ev.elementPath.get(0));
        assertEquals("child", ev.elementPath.get(1));
    }

    @Test
    public void toStringEscapesSpecialCharactersInAttributeValues() {
        // Attribute values may contain spaces and quotes – they are printed as‑is.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "msg", "msg", "CDATA", "a \"quoted\" value");

        StartEvent ev = new StartEvent(new ElementPath(), "", "", "tag", attrs,
                makeLocator(15, 30));

        String expected = "StartEvent(tag msg=\"a \"quoted\" value\")  [15,30]";
        // The expected string contains the raw quotes; the test verifies that toString does not alter them.
        assertEquals(expected, ev.toString());
    }
}
