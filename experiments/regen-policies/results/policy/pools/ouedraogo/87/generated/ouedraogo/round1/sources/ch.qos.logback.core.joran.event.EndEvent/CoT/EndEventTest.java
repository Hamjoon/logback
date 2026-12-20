package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EndEventTest {

    /*** Helper to create a Locator with given line/column ***/
    private static Locator createLocator(int line, int column) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(line);
        loc.setColumnNumber(column);
        return loc;
    }

    /*** 1. List of public methods inherited / declared in EndEvent ***/
    // public String toString()
    // public String getLocalName()
    // public Locator getLocator()
    // public String getNamespaceURI()
    // public String getQName()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testGettersReturnConstructorValues() {
        String ns = "http://example.com/ns";
        String local = "localName";
        String qname = "prefix:localName";
        Locator locator = createLocator(5, 12);

        EndEvent event = new EndEvent(ns, local, qname, locator);

        assertEquals("Namespace URI getter failed", ns, event.getNamespaceURI());
        assertEquals("Local name getter failed", local, event.getLocalName());
        assertEquals("QName getter failed", qname, event.getQName());
        assertSame("Locator getter failed", locator, event.getLocator());
    }

    @Test
    public void testToStringProducesExpectedFormat() {
        String qname = "myElement";
        Locator locator = createLocator(10, 20);
        EndEvent event = new EndEvent("uri", "local", qname, locator);

        String expected = "  EndEvent(" + qname + ")  [10,20]";
        assertEquals("toString format is incorrect", expected, event.toString());
    }

    /*** 3. Edge‑case and exception tests ***/

    @Test
    public void testToStringWithNullQName() {
        Locator locator = createLocator(1, 1);
        EndEvent event = new EndEvent("uri", "local", null, locator);

        // String concatenation with null yields the literal "null"
        String expected = "  EndEvent(null)  [1,1]";
        assertEquals("toString should handle null qName", expected, event.toString());
    }

    @Test
    public void testToStringWithEmptyStrings() {
        Locator locator = createLocator(0, 0);
        EndEvent event = new EndEvent("", "", "", locator);

        String expected = "  EndEvent()  [0,0]";
        assertEquals("toString should handle empty strings", expected, event.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringThrowsWhenLocatorIsNull() {
        EndEvent event = new EndEvent("uri", "local", "qname", null);
        // This call must throw NPE because locator is dereferenced in toString()
        event.toString();
    }

    @Test
    public void testLocatorWithNegativeNumbers() {
        Locator locator = createLocator(-5, -10);
        EndEvent event = new EndEvent("uri", "local", "elem", locator);

        String expected = "  EndEvent(elem)  [-5,-10]";
        assertEquals("toString should reflect negative line/column numbers", expected, event.toString());
    }

    @Test
    public void testGettersWhenFieldsAreNull() {
        Locator locator = createLocator(3, 4);
        EndEvent event = new EndEvent(null, null, null, locator);

        assertNull("Namespace URI should be null", event.getNamespaceURI());
        assertNull("Local name should be null", event.getLocalName());
        assertNull("QName should be null", event.getQName());
        assertSame("Locator should be unchanged", locator, event.getLocator());
    }
}
