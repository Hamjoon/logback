package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class SaxEventTest {

    /**
     * Helper method to create a LocatorImpl with known values.
     */
    private LocatorImpl createLocator(String publicId, String systemId,
                                      int lineNumber, int columnNumber) {
        LocatorImpl locator = new LocatorImpl();
        locator.setPublicId(publicId);
        locator.setSystemId(systemId);
        locator.setLineNumber(lineNumber);
        locator.setColumnNumber(columnNumber);
        return locator;
    }

    @Test
    public void testConstructorAndGetters_AllFieldsNonNull() {
        String ns = "http://example.com/ns";
        String local = "element";
        String qName = "ex:element";

        LocatorImpl sourceLocator = createLocator("publicId", "systemId", 10, 20);
        SaxEvent event = new SaxEvent(ns, local, qName, sourceLocator);

        // Verify simple getters
        assertEquals(ns, event.getNamespaceURI());
        assertEquals(local, event.getLocalName());
        assertEquals(qName, event.getQName());

        // Verify the locator snapshot matches the source at construction time
        Locator snapshot = event.getLocator();
        assertNotNull(snapshot);
        assertEquals("publicId", snapshot.getPublicId());
        assertEquals("systemId", snapshot.getSystemId());
        assertEquals(10, snapshot.getLineNumber());
        assertEquals(20, snapshot.getColumnNumber());
    }

    @Test
    public void testLocatorIsSnapshot_NotAffectedBySourceChanges() {
        LocatorImpl sourceLocator = createLocator("pub1", "sys1", 1, 1);
        SaxEvent event = new SaxEvent("ns", "ln", "qn", sourceLocator);

        // Change the source locator after the SaxEvent has been created
        sourceLocator.setPublicId("changedPub");
        sourceLocator.setSystemId("changedSys");
        sourceLocator.setLineNumber(999);
        sourceLocator.setColumnNumber(888);

        // The event's locator must remain unchanged (snapshot semantics)
        Locator snapshot = event.getLocator();
        assertEquals("pub1", snapshot.getPublicId());
        assertEquals("sys1", snapshot.getSystemId());
        assertEquals(1, snapshot.getLineNumber());
        assertEquals(1, snapshot.getColumnNumber());
    }

    @Test
    public void testConstructorWithNullValues() {
        // All string fields null, locator null
        SaxEvent event = new SaxEvent(null, null, null, null);

        assertNull(event.getNamespaceURI());
        assertNull(event.getLocalName());
        assertNull(event.getQName());

        // LocatorImpl copy‑constructor tolerates null, resulting in a non‑null object
        // with default (zero/null) values.
        Locator loc = event.getLocator();
        assertNotNull(loc);
        assertNull(loc.getPublicId());
        assertNull(loc.getSystemId());
        assertEquals(-1, loc.getLineNumber());   // LocatorImpl returns -1 when not set
        assertEquals(-1, loc.getColumnNumber());
    }

    @Test
    public void testEmptyStringFields() {
        // Empty strings are valid inputs
        SaxEvent event = new SaxEvent("", "", "", createLocator(null, null, 0, 0));

        assertEquals("", event.getNamespaceURI());
        assertEquals("", event.getLocalName());
        assertEquals("", event.getQName());

        Locator loc = event.getLocator();
        assertNotNull(loc);
        assertNull(loc.getPublicId());   // not set
        assertNull(loc.getSystemId());   // not set
        assertEquals(0, loc.getLineNumber());
        assertEquals(0, loc.getColumnNumber());
    }

    @Test
    public void testMultipleInstancesIndependence() {
        // First event
        LocatorImpl loc1 = createLocator("pubA", "sysA", 5, 5);
        SaxEvent e1 = new SaxEvent("ns1", "ln1", "qn1", loc1);

        // Second event with different data
        LocatorImpl loc2 = createLocator("pubB", "sysB", 15, 25);
        SaxEvent e2 = new SaxEvent("ns2", "ln2", "qn2", loc2);

        // Verify first event's data unchanged
        assertEquals("ns1", e1.getNamespaceURI());
        assertEquals("ln1", e1.getLocalName());
        assertEquals("qn1", e1.getQName());
        assertEquals("pubA", e1.getLocator().getPublicId());
        assertEquals(5, e1.getLocator().getLineNumber());

        // Verify second event's data
        assertEquals("ns2", e2.getNamespaceURI());
        assertEquals("ln2", e2.getLocalName());
        assertEquals("qn2", e2.getQName());
        assertEquals("pubB", e2.getLocator().getPublicId());
        assertEquals(15, e2.getLocator().getLineNumber());
    }

    @Test
    public void testLocatorImmutabilityThroughReturnedReference() {
        // Create event
        LocatorImpl source = createLocator("pubX", "sysX", 42, 84);
        SaxEvent event = new SaxEvent("ns", "ln", "qn", source);

        // Attempt to mutate the locator returned by getLocator()
        Locator mutable = event.getLocator();
        // Since the returned type is the interface Locator, we need a cast to
        // LocatorImpl to modify it (allowed because we know the implementation).
        if (mutable instanceof LocatorImpl) {
            ((LocatorImpl) mutable).setLineNumber(9999);
        }

        // The internal snapshot should reflect the mutation because we have a
        // reference to the same object (LocatorImpl does not make a defensive copy
        // on getLocator()). This test documents the current behaviour.
        assertEquals(9999, event.getLocator().getLineNumber());
    }
}
