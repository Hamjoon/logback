package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class SaxEventTest {

    /* --------------------------------------------------------------
     *  Basic “happy‑path” tests
     * -------------------------------------------------------------- */

    @Test
    public void basic_getLocalName_returnsSuppliedValue() {
        Locator loc = new LocatorImpl();
        SaxEvent ev = new SaxEvent("ns", "local", "qName", loc);
        assertEquals("local", ev.getLocalName());
    }

    @Test
    public void basic_getNamespaceURI_returnsSuppliedValue() {
        Locator loc = new LocatorImpl();
        SaxEvent ev = new SaxEvent("ns", "local", "qName", loc);
        assertEquals("ns", ev.getNamespaceURI());
    }

    @Test
    public void basic_getQName_returnsSuppliedValue() {
        Locator loc = new LocatorImpl();
        SaxEvent ev = new SaxEvent("ns", "local", "qName", loc);
        assertEquals("qName", ev.getQName());
    }

    @Test
    public void basic_getLocator_returnsSnapshot() {
        LocatorImpl original = new LocatorImpl();
        original.setLineNumber(12);
        original.setColumnNumber(34);
        SaxEvent ev = new SaxEvent("ns", "local", "qName", original);
        Locator snapshot = ev.getLocator();

        assertTrue(snapshot instanceof LocatorImpl);
        assertEquals(12, ((LocatorImpl) snapshot).getLineNumber());
        assertEquals(34, ((LocatorImpl) snapshot).getColumnNumber());
    }

    /* --------------------------------------------------------------
     *  Edge‑case / robustness tests
     * -------------------------------------------------------------- */

    @Test
    public void edge_nullStrings_returnNull() {
        Locator loc = new LocatorImpl();
        SaxEvent ev = new SaxEvent(null, null, null, loc);
        assertNull(ev.getNamespaceURI());
        assertNull(ev.getLocalName());
        assertNull(ev.getQName());
    }

    @Test
    public void edge_nullLocator_returnsNonNullSnapshotWithDefaults() {
        SaxEvent ev = new SaxEvent("ns", "local", "qName", null);
        Locator snapshot = ev.getLocator();
        assertNotNull(snapshot);
        // Default values of LocatorImpl are -1 for line/column numbers
        assertEquals(-1, ((LocatorImpl) snapshot).getLineNumber());
        assertEquals(-1, ((LocatorImpl) snapshot).getColumnNumber());
    }

    @Test
    public void edge_emptyStrings_arePreserved() {
        Locator loc = new LocatorImpl();
        SaxEvent ev = new SaxEvent("", "", "", loc);
        assertEquals("", ev.getNamespaceURI());
        assertEquals("", ev.getLocalName());
        assertEquals("", ev.getQName());
    }

    @Test
    public void edge_locatorSnapshotIsImmutableAfterConstruction() {
        LocatorImpl original = new LocatorImpl();
        original.setLineNumber(5);
        original.setColumnNumber(7);
        SaxEvent ev = new SaxEvent("ns", "local", "qName", original);

        // Mutate the original locator after the event has been created
        original.setLineNumber(99);
        original.setColumnNumber(88);

        Locator snapshot = ev.getLocator();
        assertEquals(5, ((LocatorImpl) snapshot).getLineNumber());
        assertEquals(7, ((LocatorImpl) snapshot).getColumnNumber());
    }

    @Test
    public void edge_getLocatorReturnsSameInstanceOnRepeatedCalls() {
        LocatorImpl loc = new LocatorImpl();
        SaxEvent ev = new SaxEvent("ns", "local", "qName", loc);
        Locator first = ev.getLocator();
        Locator second = ev.getLocator();
        assertSame(first, second);
    }
}
