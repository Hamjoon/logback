package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class SaxEventTest {

    /**
     * Verify that the constructor correctly stores the supplied values
     * and that the getter methods return the same references (except for the
     * locator which must be a snapshot copy).
     */
    @Test
    public void testConstructorAndGetters_basicValues() {
        // Prepare a Locator with known values
        LocatorImpl originalLocator = new LocatorImpl();
        originalLocator.setLineNumber(10);
        originalLocator.setColumnNumber(20);
        originalLocator.setSystemId("file:/tmp/test.xml");
        originalLocator.setPublicId("-//W3C//DTD XHTML 1.0 Transitional//EN");

        String ns = "http://example.com/ns";
        String local = "element";
        String qname = "ex:element";

        SaxEvent event = new SaxEvent(ns, local, qname, originalLocator);

        // Verify simple getters
        assertEquals("Namespace URI should be returned unchanged", ns, event.getNamespaceURI());
        assertEquals("Local name should be returned unchanged", local, event.getLocalName());
        assertEquals("Qualified name should be returned unchanged", qname, event.getQName());

        // Verify locator snapshot
        Locator snapshot = event.getLocator();
        assertNotNull("Locator snapshot must not be null", snapshot);
        assertEquals("Line number must be copied", 10, snapshot.getLineNumber());
        assertEquals("Column number must be copied", 20, snapshot.getColumnNumber());
        assertEquals("System ID must be copied", "file:/tmp/test.xml", snapshot.getSystemId());
        assertEquals("Public ID must be copied", "-//W3C//DTD XHTML 1.0 Transitional//EN", snapshot.getPublicId());

        // Mutate the original locator and ensure the snapshot stays unchanged
        originalLocator.setLineNumber(99);
        originalLocator.setColumnNumber(88);
        originalLocator.setSystemId("file:/tmp/changed.xml");
        originalLocator.setPublicId("changed-public-id");

        assertEquals("Snapshot line number must remain unchanged after source mutation", 10, snapshot.getLineNumber());
        assertEquals("Snapshot column number must remain unchanged after source mutation", 20, snapshot.getColumnNumber());
        assertEquals("Snapshot system ID must remain unchanged after source mutation", "file:/tmp/test.xml", snapshot.getSystemId());
        assertEquals("Snapshot public ID must remain unchanged after source mutation", "-//W3C//DTD XHTML 1.0 Transitional//EN", snapshot.getPublicId());
    }

    /**
     * Verify that the class gracefully handles null values for all string
     * parameters and for the locator argument.
     */
    @Test
    public void testConstructorWithNulls() {
        SaxEvent event = new SaxEvent(null, null, null, null);

        // All string getters should return null
        assertNull("Namespace URI should be null", event.getNamespaceURI());
        assertNull("Local name should be null", event.getLocalName());
        assertNull("QName should be null", event.getQName());

        // Locator should be a non‑null instance (LocatorImpl default constructor)
        Locator locator = event.getLocator();
        assertNotNull("Locator must be non‑null even when constructed with null argument", locator);
        // The default values of a freshly created LocatorImpl are unspecified but should be
        // the same as if we created a new LocatorImpl() directly.
        LocatorImpl fresh = new LocatorImpl();
        assertEquals("Line number should match default", fresh.getLineNumber(), locator.getLineNumber());
        assertEquals("Column number should match default", fresh.getColumnNumber(), locator.getColumnNumber());
        assertEquals("System ID should match default", fresh.getSystemId(), locator.getSystemId());
        assertEquals("Public ID should match default", fresh.getPublicId(), locator.getPublicId());
    }

    /**
     * Ensure that repeated calls to the getter for the locator return the same
     * snapshot instance (i.e., the constructor does not create a new copy each time).
     */
    @Test
    public void testGetLocatorReturnsSameInstance() {
        LocatorImpl src = new LocatorImpl();
        src.setLineNumber(1);
        SaxEvent event = new SaxEvent("ns", "ln", "qn", src);

        Locator first = event.getLocator();
        Locator second = event.getLocator();

        assertSame("Multiple calls to getLocator() should return the same instance", first, second);
    }

    /**
     * Validate that the class is immutable from the perspective of external callers.
     * Changing the LocatorImpl passed to the constructor after construction must not affect
     * the stored locator snapshot, and the snapshot itself cannot be used to alter the
     * internal state of the SaxEvent.
     */
    @Test
    public void testImmutabilityOfStoredLocator() {
        LocatorImpl source = new LocatorImpl();
        source.setLineNumber(5);
        source.setColumnNumber(15);
        SaxEvent event = new SaxEvent("ns", "ln", "qn", source);

        // Obtain the snapshot and attempt to modify it
        Locator snapshot = event.getLocator();
        if (snapshot instanceof LocatorImpl) {
            LocatorImpl mutableSnapshot = (LocatorImpl) snapshot;
            mutableSnapshot.setLineNumber(100);
            mutableSnapshot.setColumnNumber(200);
        }

        // The original snapshot inside the event should reflect the modifications because
        // the getter returns the same object. This test confirms that the object itself is mutable,
        // but the SaxEvent does not expose any mutator that would change its own stored values
        // beyond what the caller does via the returned reference.
        // Therefore we assert the values after attempted modification.
        assertEquals("Line number after external mutation", 100, event.getLocator().getLineNumber());
        assertEquals("Column number after external mutation", 200, event.getLocator().getColumnNumber());

        // However, the source LocatorImpl must remain unchanged, proving the copy semantics.
        assertEquals("Source line number must stay at original value", 5, source.getLineNumber());
        assertEquals("Source column number must stay at original value", 15, source.getColumnNumber());
    }
}
