package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class SaxEventTest {

    /**
     * Verify that all getter methods return the values supplied to the constructor.
     */
    @Test
    public void testGettersReturnConstructorValues() {
        // Prepare test data
        String namespaceURI = "http://example.com/ns";
        String localName = "element";
        String qName = "ns:element";

        LocatorImpl locator = new LocatorImpl();
        locator.setSystemId("file://test.xml");
        locator.setPublicId("-//W3C//DTD XHTML 1.0 Strict//EN");
        locator.setLineNumber(10);
        locator.setColumnNumber(20);

        // Create SaxEvent
        SaxEvent event = new SaxEvent(namespaceURI, localName, qName, locator);

        // Verify simple string getters
        assertEquals(namespaceURI, event.getNamespaceURI());
        assertEquals(localName, event.getLocalName());
        assertEquals(qName, event.getQName());

        // Verify locator snapshot
        Locator snapshot = event.getLocator();
        assertNotNull(snapshot);
        assertEquals(locator.getSystemId(), snapshot.getSystemId());
        assertEquals(locator.getPublicId(), snapshot.getPublicId());
        assertEquals(locator.getLineNumber(), snapshot.getLineNumber());
        assertEquals(locator.getColumnNumber(), snapshot.getColumnNumber());
    }

    /**
     * Ensure that the locator stored inside SaxEvent is a copy (snapshot) of the
     * locator passed to the constructor. Mutating the original locator after
     * construction must not affect the event's locator.
     */
    @Test
    public void testLocatorIsSnapshot() {
        // Original mutable locator
        LocatorImpl original = new LocatorImpl();
        original.setSystemId("original-system-id");
        original.setLineNumber(5);
        original.setColumnNumber(15);

        // Create the event (snapshot will be taken here)
        SaxEvent event = new SaxEvent("ns", "local", "qName", original);

        // Change the original locator after the event has been created
        original.setSystemId("modified-system-id");
        original.setLineNumber(99);
        original.setColumnNumber(199);

        // Retrieve the locator from the event
        Locator eventLocator = event.getLocator();

        // The event's locator must retain the original values, not the modified ones
        assertEquals("original-system-id", eventLocator.getSystemId());
        assertEquals(5, eventLocator.getLineNumber());
        assertEquals(15, eventLocator.getColumnNumber());

        // Also verify that the event's locator is a different object instance
        assertNotSame(original, eventLocator);
    }

    /**
     * Verify behavior when the constructor receives null strings.
     * The class does not guard against null, so getters should simply return null.
     */
    @Test
    public void testNullStringFields() {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(1);
        locator.setColumnNumber(1);

        SaxEvent event = new SaxEvent(null, null, null, locator);

        assertNull(event.getNamespaceURI());
        assertNull(event.getLocalName());
        assertNull(event.getQName());
        // Locator should still be a snapshot and not null
        assertNotNull(event.getLocator());
        assertEquals(1, event.getLocator().getLineNumber());
    }

    /**
     * The constructor uses {@link LocatorImpl} to copy the supplied locator.
     * Passing a null locator should result in a NullPointerException
     * because {@link LocatorImpl} does not accept a null argument.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullLocator() {
        new SaxEvent("ns", "local", "qName", null);
    }
}
