package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class SaxEventTest {

    /**
     * Verify that all getters return the values supplied to the constructor
     * when non‑null arguments are used, and that the locator snapshot contains
     * the same line/column information as the original at construction time.
     */
    @Test
    public void testGettersWithNonNullValues() {
        LocatorImpl originalLocator = new LocatorImpl();
        originalLocator.setLineNumber(10);
        originalLocator.setColumnNumber(20);

        SaxEvent event = new SaxEvent("http://example.com/ns", "localName", "qName", originalLocator);

        assertEquals("http://example.com/ns", event.getNamespaceURI());
        assertEquals("localName", event.getLocalName());
        assertEquals("qName", event.getQName());

        Locator snapshot = event.getLocator();
        assertNotNull(snapshot);
        assertEquals(10, snapshot.getLineNumber());
        assertEquals(20, snapshot.getColumnNumber());

        // The snapshot must be a different instance (snapshot semantics)
        assertNotSame(originalLocator, snapshot);
    }

    /**
     * The three String arguments are allowed to be null. The corresponding
     * getters must therefore return null.
     */
    @Test
    public void testConstructorHandlesNullStrings() {
        LocatorImpl locator = new LocatorImpl(); // a valid (non‑null) locator
        SaxEvent event = new SaxEvent(null, null, null, locator);

        assertNull(event.getNamespaceURI());
        assertNull(event.getLocalName());
        assertNull(event.getQName());
        assertNotNull(event.getLocator()); // locator itself is still created
    }

    /**
     * Passing a null Locator to the constructor must result in a
     * NullPointerException because LocatorImpl’s copy‑constructor does not accept null.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenLocatorIsNull() {
        new SaxEvent("uri", "local", "qName", null);
    }

    /**
     * The locator stored inside SaxEvent must be a snapshot of the locator
     * state at construction time. Mutating the original locator afterwards
     * must not affect the snapshot.
     */
    @Test
    public void testLocatorSnapshotIsImmutable() {
        LocatorImpl mutableLocator = new LocatorImpl();
        mutableLocator.setLineNumber(5);
        mutableLocator.setColumnNumber(15);

        SaxEvent event = new SaxEvent("uri", "local", "qName", mutableLocator);

        // Change the original after the SaxEvent has been created
        mutableLocator.setLineNumber(100);
        mutableLocator.setColumnNumber(200);

        Locator snapshot = event.getLocator();

        // Snapshot should retain the original values (5, 15)
        assertEquals(5, snapshot.getLineNumber());
        assertEquals(15, snapshot.getColumnNumber());
    }
}
