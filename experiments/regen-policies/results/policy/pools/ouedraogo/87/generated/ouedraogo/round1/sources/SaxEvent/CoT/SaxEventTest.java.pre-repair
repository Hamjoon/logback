package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SaxEventTest {

    /**
     * Public methods extracted from SaxEvent:
     *
     * 1. public String getLocalName()
     * 2. public Locator getLocator()
     * 3. public String getNamespaceURI()
     * 4. public String getQName()
     */

    /**
     * Helper method to create a simple LocatorImpl with given line/column numbers.
     */
    private Locator createLocator(int lineNumber, int columnNumber) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(lineNumber);
        loc.setColumnNumber(columnNumber);
        return loc;
    }

    @Test
    public void testGettersReturnValuesProvidedInConstructor() {
        String ns = "http://example.com/ns";
        String local = "localName";
        String q = "prefix:localName";
        Locator originalLocator = createLocator(10, 20);

        SaxEvent event = new SaxEvent(ns, local, q, originalLocator);

        assertEquals("Namespace URI should be returned unchanged", ns, event.getNamespaceURI());
        assertEquals("Local name should be returned unchanged", local, event.getLocalName());
        assertEquals("QName should be returned unchanged", q, event.getQName());

        Locator returnedLocator = event.getLocator();
        assertNotNull("Locator returned by getLocator() must not be null", returnedLocator);
        assertEquals("Line number should match original locator at creation time", 10, returnedLocator.getLineNumber());
        assertEquals("Column number should match original locator at creation time", 20, returnedLocator.getColumnNumber());
    }

    @Test
    public void testLocatorIsSnapshotNotReference() {
        LocatorImpl mutableLocator = new LocatorImpl();
        mutableLocator.setLineNumber(1);
        mutableLocator.setColumnNumber(2);

        SaxEvent event = new SaxEvent("ns", "local", "qName", mutableLocator);

        // Change the original locator after SaxEvent construction
        mutableLocator.setLineNumber(99);
        mutableLocator.setColumnNumber(88);

        Locator snapshot = event.getLocator();

        // The snapshot must retain the original values, not the mutated ones
        assertEquals("Snapshot line number should be the value at construction time", 1, snapshot.getLineNumber());
        assertEquals("Snapshot column number should be the value at construction time", 2, snapshot.getColumnNumber());
    }

    @Test
    public void testConstructorWithNullStrings() {
        Locator loc = createLocator(5, 5);
        SaxEvent event = new SaxEvent(null, null, null, loc);

        assertNull("Namespace URI should be null when passed as null", event.getNamespaceURI());
        assertNull("Local name should be null when passed as null", event.getLocalName());
        assertNull("QName should be null when passed as null", event.getQName());
        assertNotNull("Locator should still be non‑null even if other args are null", event.getLocator());
    }

    @Test
    public void testConstructorWithEmptyStrings() {
        Locator loc = createLocator(0, 0);
        SaxEvent event = new SaxEvent("", "", "", loc);

        assertEquals("Namespace URI empty string should be preserved", "", event.getNamespaceURI());
        assertEquals("Local name empty string should be preserved", "", event.getLocalName());
        assertEquals("QName empty string should be preserved", "", event.getQName());
    }

    @Test
    public void testConstructorWithNullLocator() {
        // According to LocatorImpl implementation, passing null creates a locator with default values
        SaxEvent event = new SaxEvent("ns", "local", "qName", null);

        assertNotNull("Locator should never be null even if constructor receives null", event.getLocator());

        Locator loc = event.getLocator();
        // Default values for line/column in LocatorImpl are -1 according to the SAX spec
        assertEquals("Default line number should be -1 when locator is null", -1, loc.getLineNumber());
        assertEquals("Default column number should be -1 when locator is null", -1, loc.getColumnNumber());
    }

    @Test
    public void testGettersWithSpecialCharacters() {
        String ns = "http://example.com/åß∂ƒ©";
        String local = "łocalNåme🚀";
        String q = "préƒix:łocalNåme🚀";
        Locator loc = createLocator(42, 24);

        SaxEvent event = new SaxEvent(ns, local, q, loc);

        assertThat(event.getNamespaceURI(), is(ns));
        assertThat(event.getLocalName(), is(local));
        assertThat(event.getQName(), is(q));
        assertThat(event.getLocator().getLineNumber(), is(42));
        assertThat(event.getLocator().getColumnNumber(), is(24));
    }

    @Test
    public void testMultipleInstancesIndependence() {
        Locator loc1 = createLocator(1, 1);
        Locator loc2 = createLocator(2, 2);

        SaxEvent e1 = new SaxEvent("ns1", "local1", "q1", loc1);
        SaxEvent e2 = new SaxEvent("ns2", "local2", "q2", loc2);

        // Verify each instance holds its own data
        assertEquals("ns1", e1.getNamespaceURI());
        assertEquals("local1", e1.getLocalName());
        assertEquals("q1", e1.getQName());
        assertEquals(1, e1.getLocator().getLineNumber());

        assertEquals("ns2", e2.getNamespaceURI());
        assertEquals("local2", e2.getLocalName());
        assertEquals("q2", e2.getQName());
        assertEquals(2, e2.getLocator().getLineNumber());
    }
}
