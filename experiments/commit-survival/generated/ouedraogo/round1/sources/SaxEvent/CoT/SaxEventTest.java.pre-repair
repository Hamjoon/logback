package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class SaxEventTest {

    /**
     * Helper method to create a populated LocatorImpl instance.
     */
    private LocatorImpl createSampleLocator() {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(10);
        locator.setColumnNumber(20);
        locator.setSystemId("system-id");
        locator.setPublicId("public-id");
        return locator;
    }

    // ----------------------------------------------------------------------
    //  Basic getter tests – verify that constructor arguments are returned
    // ----------------------------------------------------------------------

    @Test
    public void testGettersWithNonNullValues() {
        LocatorImpl original = createSampleLocator();

        String ns = "http://example.com/ns";
        String local = "localName";
        String qName = "prefix:localName";

        SaxEvent event = new SaxEvent(ns, local, qName, original);

        assertEquals("Namespace URI should be returned unchanged", ns, event.getNamespaceURI());
        assertEquals("Local name should be returned unchanged", local, event.getLocalName());
        assertEquals("Qualified name should be returned unchanged", qName, event.getQName());

        // The locator returned must be a snapshot (different instance) with identical content
        Locator snapshot = event.getLocator();
        assertNotNull("Locator snapshot must not be null", snapshot);
        assertNotSame("Locator snapshot must be a different instance from the original", original, snapshot);
        assertEquals("Line number should be copied", original.getLineNumber(), snapshot.getLineNumber());
        assertEquals("Column number should be copied", original.getColumnNumber(), snapshot.getColumnNumber());
        assertEquals("System ID should be copied", original.getSystemId(), snapshot.getSystemId());
        assertEquals("Public ID should be copied", original.getPublicId(), snapshot.getPublicId());
    }

    @Test
    public void testGettersWithNullStringValues() {
        LocatorImpl original = createSampleLocator();

        SaxEvent event = new SaxEvent(null, null, null, original);

        assertNull("Namespace URI should be null when passed null", event.getNamespaceURI());
        assertNull("Local name should be null when passed null", event.getLocalName());
        assertNull("Qualified name should be null when passed null", event.getQName());

        // Locator handling should still work
        assertNotNull("Locator should still be present even if string arguments are null", event.getLocator());
    }

    // ----------------------------------------------------------------------
    //  Edge‑case & exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenLocatorIsNull() {
        // According to LocatorImpl's copy‑constructor contract, a null argument
        // results in a NullPointerException.
        new SaxEvent("ns", "local", "qName", null);
    }

    @Test
    public void testLocatorSnapshotIsImmutableAfterConstruction() {
        LocatorImpl mutableLocator = createSampleLocator();

        SaxEvent event = new SaxEvent("ns", "local", "qName", mutableLocator);

        // Change the original locator after the event has been created
        mutableLocator.setLineNumber(999);
        mutableLocator.setColumnNumber(888);
        mutableLocator.setSystemId("changed-system-id");
        mutableLocator.setPublicId("changed-public-id");

        // Verify that the event's locator still reflects the original values
        Locator snapshot = event.getLocator();
        assertEquals("Snapshot line number must remain unchanged", 10, snapshot.getLineNumber());
        assertEquals("Snapshot column number must remain unchanged", 20, snapshot.getColumnNumber());
        assertEquals("Snapshot system ID must remain unchanged", "system-id", snapshot.getSystemId());
        assertEquals("Snapshot public ID must remain unchanged", "public-id", snapshot.getPublicId());
    }

    @Test
    public void testLocatorIsIndependentObject() {
        LocatorImpl original = createSampleLocator();
        SaxEvent event = new SaxEvent("ns", "local", "qName", original);

        // The locator returned by the event should be an instance of LocatorImpl
        // (the concrete class used for the snapshot)
        assertTrue("Returned locator should be an instance of LocatorImpl",
                event.getLocator() instanceof LocatorImpl);

        // Verify that modifications through the API of the returned locator do not affect the original
        LocatorImpl returned = (LocatorImpl) event.getLocator();
        returned.setLineNumber(12345);
        assertEquals("Original locator line number must stay unchanged", 10, original.getLineNumber());
    }
}
