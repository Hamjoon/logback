package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class StartEventTest {

    /** Simple concrete implementation of {@link Locator} for testing purposes. */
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

        @Override public String getXMLVersion() { return null; }
    }

    /** Helper to create an AttributesImpl with a single name/value pair. */
    private AttributesImpl createAttributes(String name, String value) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", name, name, "CDATA", value);
        return attrs;
    }

    /* --------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorInitialisesAllFields() {
        ElementPath ep = new ElementPath("root");
        AttributesImpl attrs = createAttributes("attr", "val");
        SimpleLocator loc = new SimpleLocator(10, 20);

        StartEvent ev = new StartEvent(ep, "ns", "local", "qName", attrs, loc);

        // inherited getters
        assertEquals("ns", ev.getNamespaceURI());
        assertEquals("local", ev.getLocalName());
        assertEquals("qName", ev.getQName());
        assertSame(loc, ev.getLocator());

        // own getters
        assertNotNull(ev.getAttributes());
        assertEquals(1, ev.getAttributes().getLength());
        assertEquals("attr", ev.getAttributes().getLocalName(0));
        assertEquals("val", ev.getAttributes().getValue(0));
        assertSame(ep, ev.elementPath);
    }

    @Test
    public void testAttributesDefensiveCopy() {
        AttributesImpl original = createAttributes("a", "1");
        SimpleLocator loc = new SimpleLocator(1, 1);
        StartEvent ev = new StartEvent(new ElementPath("root"), "", "", "e", original, loc);

        // mutate original after construction
        original.clear();

        // the event must still contain the original attribute
        Attributes stored = ev.getAttributes();
        assertEquals(1, stored.getLength());
        assertEquals("a", stored.getLocalName(0));
        assertEquals("1", stored.getValue(0));
    }

    @Test
    public void testToStringWithAttributes() {
        ElementPath ep = new ElementPath("root");
        AttributesImpl attrs = createAttributes("name", "value");
        SimpleLocator loc = new SimpleLocator(5, 8);
        StartEvent ev = new StartEvent(ep, "", "", "myElement", attrs, loc);

        String s = ev.toString();

        // basic structure
        assertTrue(s.startsWith("StartEvent(myElement"));
        // attribute part
        assertTrue(s.contains(" name=\"value\""));
        // locator part
        assertTrue(s.endsWith("]"));
        assertTrue(s.contains("[5,8]"));
    }

    @Test
    public void testToStringWithoutAttributes() {
        ElementPath ep = new ElementPath("root");
        AttributesImpl emptyAttrs = new AttributesImpl(); // no attributes
        SimpleLocator loc = new SimpleLocator(2, 3);
        StartEvent ev = new StartEvent(ep, "", "", "empty", emptyAttrs, loc);

        String s = ev.toString();

        // No stray spaces after the element name
        assertEquals("StartEvent(empty)  [2,3]", s);
    }

    @Test
    public void testToStringWithMultipleAttributesAndSpecialChars() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "first", "first", "CDATA", "val1");
        attrs.addAttribute("", "second", "second", "CDATA", "val with spaces");
        attrs.addAttribute("", "third", "third", "CDATA", "val&<>'\"");

        SimpleLocator loc = new SimpleLocator(12, 34);
        StartEvent ev = new StartEvent(new ElementPath("root"), "", "", "multi", attrs, loc);

        String s = ev.toString();

        assertTrue(s.contains(" first=\"val1\""));
        assertTrue(s.contains(" second=\"val with spaces\""));
        assertTrue(s.contains(" third=\"val&<>'\\\"\""));
        assertTrue(s.endsWith("[12,34]"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenAttributesAreNull() {
        // AttributesImpl copy‑constructor will NPE if argument is null
        new StartEvent(new ElementPath("root"), "", "", "test", null, new SimpleLocator(1, 1));
    }

    @Test
    public void testConstructorAcceptsNullElementPath() {
        AttributesImpl attrs = createAttributes("a", "b");
        SimpleLocator loc = new SimpleLocator(7, 9);
        StartEvent ev = new StartEvent(null, "ns", "ln", "qn", attrs, loc);

        assertNull(ev.elementPath);
        // other behaviour must stay normal
        assertEquals("qn", ev.getQName());
        assertEquals("b", ev.getAttributes().getValue(0));
        assertEquals("[7,9]", ev.toString().substring(ev.toString().lastIndexOf('[')));
    }

    /* --------------------------------------------------------------
     *  Inherited accessor sanity checks (not exhaustive, just sanity)
     * -------------------------------------------------------------- */

    @Test
    public void testInheritedAccessorsReturnValuesProvidedToConstructor() {
        SimpleLocator loc = new SimpleLocator(11, 22);
        StartEvent ev = new StartEvent(new ElementPath("root"), "uri", "local", "qName", new AttributesImpl(), loc);

        assertEquals("uri", ev.getNamespaceURI());
        assertEquals("local", ev.getLocalName());
        assertEquals("qName", ev.getQName());
        assertSame(loc, ev.getLocator());
    }
}
