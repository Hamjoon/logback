package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

/**
 * Unit tests for {@link SaxEvent}.
 */
public class SaxEventTest {

    @Test
    public void testConstructorAndGetters() {
        // Prepare input data
        String ns = "http://example.com/ns";
        String local = "localName";
        String q = "prefix:localName";

        LocatorImpl loc = new LocatorImpl();
        loc.setPublicId("publicId");
        loc.setSystemId("systemId");
        loc.setLineNumber(42);
        loc.setColumnNumber(7);

        // Create SaxEvent
        SaxEvent event = new SaxEvent(ns, local, q, loc);

        // Verify public fields
        assertEquals(ns, event.namespaceURI);
        assertEquals(local, event.localName);
        assertEquals(q, event.qName);
        assertNotNull(event.locator);

        // Verify getters
        assertEquals(local, event.getLocalName());
        assertEquals(ns, event.getNamespaceURI());
        assertEquals(q, event.getQName());
        assertSame(event.locator, event.getLocator());

        // Verify locator snapshot values
        assertEquals("publicId", event.getLocator().getPublicId());
        assertEquals("systemId", event.getLocator().getSystemId());
        assertEquals(42, event.getLocator().getLineNumber());
        assertEquals(7, event.getLocator().getColumnNumber());
    }

    @Test
    public void testLocatorSnapshotIsIndependent() {
        // Original locator that will be mutated after SaxEvent creation
        LocatorImpl original = new LocatorImpl();
        original.setPublicId("origPublic");
        original.setSystemId("origSystem");
        original.setLineNumber(10);
        original.setColumnNumber(20);

        SaxEvent event = new SaxEvent("ns", "ln", "qn", original);

        // Mutate the original locator
        original.setPublicId("newPublic");
        original.setSystemId("newSystem");
        original.setLineNumber(99);
        original.setColumnNumber(88);

        // SaxEvent's locator must retain the snapshot values, not the mutated ones
        Locator snapshot = event.getLocator();
        assertEquals("origPublic", snapshot.getPublicId());
        assertEquals("origSystem", snapshot.getSystemId());
        assertEquals(10, snapshot.getLineNumber());
        assertEquals(20, snapshot.getColumnNumber());
    }

    @Test
    public void testNullArguments() {
        // Pass null for all string arguments and for the locator
        SaxEvent event = new SaxEvent(null, null, null, null);

        // Public fields should be null
        assertNull(event.namespaceURI);
        assertNull(event.localName);
        assertNull(event.qName);

        // Getter methods should return null as well
        assertNull(event.getNamespaceURI());
        assertNull(event.getLocalName());
        assertNull(event.getQName());

        // Locator should be a non‑null instance (LocatorImpl creates an empty snapshot)
        assertNotNull(event.getLocator());

        // The snapshot locator should have default values (null IDs and -1 for line/column)
        Locator loc = event.getLocator();
        assertNull(loc.getPublicId());
        assertNull(loc.getSystemId());
        assertEquals(-1, loc.getLineNumber());
        assertEquals(-1, loc.getColumnNumber());
    }

    @Test
    public void testLocatorReferenceIsImmutable() {
        // Create a locator and a SaxEvent
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(1);
        SaxEvent event = new SaxEvent("ns", "ln", "qn", loc);

        // Attempt to cast the returned locator to LocatorImpl and modify it
        // (This should affect only the snapshot, not the original locator reference)
        LocatorImpl returned = (LocatorImpl) event.getLocator();
        returned.setLineNumber(999);

        // The snapshot inside the event reflects the change because it is the same object,
        // but the original locator passed to the constructor remains unchanged.
        assertEquals(999, event.getLocator().getLineNumber());
        assertEquals(1, loc.getLineNumber());
    }
}
