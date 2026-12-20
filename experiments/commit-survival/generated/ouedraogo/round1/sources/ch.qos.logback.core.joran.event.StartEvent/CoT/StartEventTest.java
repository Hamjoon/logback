package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StartEventTest {

    /**
     * Simple {@link Locator} implementation used only for testing.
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
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
        @Override public void setLineNumber(int lineNumber) {}
        @Override public void setColumnNumber(int columnNumber) {}
        @Override public void setCharacterOffset(int offset) {}
    }

    /**
     * Helper method to create a StartEvent with the given parameters.
     */
    private StartEvent createEvent(String qName, Attributes attrs, Locator locator) {
        // elementPath is not used in the tested behaviour, a simple empty one is fine.
        ElementPath elementPath = new ElementPath();
        return new StartEvent(elementPath,
                "namespaceURI",
                "localName",
                qName,
                attrs,
                locator);
    }

    // ----------------------------------------------------------------------
    //  List of public methods in StartEvent (including inherited ones)
    // ----------------------------------------------------------------------
    // public Attributes getAttributes()
    // public String toString()
    // public String getLocalName()          // from SaxEvent
    // public Locator getLocator()           // from SaxEvent
    // public String getNamespaceURI()       // from SaxEvent
    // public String getQName()              // from SaxEvent

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testGetAttributesReturnsExactCopy() {
        AttributesImpl original = new AttributesImpl();
        original.addAttribute("", "attr1", "attr1", "CDATA", "value1");
        original.addAttribute("", "attr2", "attr2", "CDATA", "value2");

        Locator locator = new SimpleLocator(10, 20);
        StartEvent event = createEvent("testElement", original, locator);

        Attributes attrsFromEvent = event.getAttributes();
        assertNotNull(attrsFromEvent);
        assertEquals(2, attrsFromEvent.getLength());
        assertEquals("attr1", attrsFromEvent.getLocalName(0));
        assertEquals("value1", attrsFromEvent.getValue(0));
        assertEquals("attr2", attrsFromEvent.getLocalName(1));
        assertEquals("value2", attrsFromEvent.getValue(1));
    }

    @Test
    public void testAttributesAreDefensiveCopied() {
        AttributesImpl original = new AttributesImpl();
        original.addAttribute("", "attr", "attr", "CDATA", "initial");

        Locator locator = new SimpleLocator(1, 1);
        StartEvent event = createEvent("elem", original, locator);

        // modify the original after construction
        original.addAttribute("", "attr2", "attr2", "CDATA", "newValue");

        Attributes attrsFromEvent = event.getAttributes();
        // The event must still contain only the original attribute
        assertEquals(1, attrsFromEvent.getLength());
        assertEquals("attr", attrsFromEvent.getLocalName(0));
        assertEquals("initial", attrsFromEvent.getValue(0));
    }

    @Test
    public void testToStringWithoutAttributes() {
        Attributes emptyAttrs = new AttributesImpl(); // no attributes
        Locator locator = new SimpleLocator(5, 15);
        StartEvent event = createEvent("emptyElem", emptyAttrs, locator);

        String s = event.toString();
        // Expected format: StartEvent(qName)  [line,column]
        assertThat(s, startsWith("StartEvent(emptyElem"));
        assertThat(s, containsString("[5,15]"));
        // No attribute part (i.e. no '=' character)
        assertFalse(s.contains("="));
    }

    @Test
    public void testToStringWithAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        attrs.addAttribute("", "name", "name", "CDATA", "John \"Doe\"");

        Locator locator = new SimpleLocator(7, 22);
        StartEvent event = createEvent("person", attrs, locator);

        String s = event.toString();

        // Basic checks
        assertThat(s, startsWith("StartEvent(person"));
        assertThat(s, containsString("id=\"123\""));
        // Verify that special characters are kept as‑is (the toString does not escape them)
        assertThat(s, containsString("name=\"John \"Doe\"\""));
        assertThat(s, endsWith("[7,22]"));
    }

    @Test
    public void testInheritedGetters() {
        AttributesImpl attrs = new AttributesImpl();
        Locator locator = new SimpleLocator(3, 8);
        StartEvent event = createEvent("myElem", attrs, locator);

        assertEquals("namespaceURI", event.getNamespaceURI());
        assertEquals("localName", event.getLocalName());
        assertEquals("myElem", event.getQName());
        assertSame(locator, event.getLocator());
    }

    // ----------------------------------------------------------------------
    //  Edge case & exception handling tests
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullAttributes() {
        Locator locator = new SimpleLocator(1, 1);
        // This should throw NPE because AttributesImpl constructor does not accept null
        createEvent("elem", null, locator);
    }

    @Test
    public void testToStringThrowsNPEWhenLocatorIsNull() {
        AttributesImpl attrs = new AttributesImpl();
        // Construct event with a null locator – the constructor itself does not fail
        StartEvent event = new StartEvent(new ElementPath(),
                "ns", "local", "qName", attrs, null);

        try {
            event.toString();
            fail("Expected NullPointerException when locator is null");
        } catch (NullPointerException e) {
            // expected – the toString implementation dereferences locator
        }
    }

    @Test
    public void testAttributesWithEmptyNamesAndValues() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "", "CDATA", ""); // empty name and value

        Locator locator = new SimpleLocator(12, 34);
        StartEvent event = createEvent("emptyAttrElem", attrs, locator);

        String s = event.toString();

        // The attribute part should appear as =""
        assertThat(s, containsString("=\"\""));
        assertThat(s, endsWith("[12,34]"));
    }
}
