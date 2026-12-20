package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.helpers.LocatorImpl;
import org.xml.sax.Locator;

/**
 * Comprehensive unit tests for {@link SaxEvent}.
 */
public class SaxEventTest {

    /**
     * Verify that the getter methods return exactly the values supplied to the constructor.
     */
    @Test
    public void testGettersReturnSuppliedValues() {
        // Prepare a locator with identifiable state
        LocatorImpl originalLocator = new LocatorImpl();
        originalLocator.setSystemId("systemId");
        originalLocator.setPublicId("publicId");
        originalLocator.setLineNumber(42);
        originalLocator.setColumnNumber(7);

        // Create the SaxEvent
        SaxEvent event = new SaxEvent("http://example.com/ns", "localName", "qName", originalLocator);

        // Verify simple getters
        assertEquals("http://example.com/ns", event.getNamespaceURI());
        assertEquals("localName", event.getLocalName());
        assertEquals("qName", event.getQName());

        // Verify that the locator snapshot contains the same data as the original at construction time
        Locator snapshot = event.getLocator();
        assertNotNull(snapshot);
        assertEquals("systemId", snapshot.getSystemId());
        assertEquals("publicId", snapshot.getPublicId());
        assertEquals(42, snapshot.getLineNumber());
        assertEquals(7, snapshot.getColumnNumber());

        // The snapshot must be a different instance from the original LocatorImpl
        assertNotSame("Locator snapshot should be a different object", originalLocator, snapshot);
    }

    /**
     * Ensure that changes to the original {@link LocatorImpl} after construction do NOT affect the
     * snapshot stored inside {@link SaxEvent}.
     */
    @Test
    public void testLocatorSnapshotIsIndependent() {
        LocatorImpl mutableLocator = new LocatorImpl();
        mutableLocator.setSystemId("firstSystemId");
        mutableLocator.setLineNumber(1);
        mutableLocator.setColumnNumber(1);

        SaxEvent event = new SaxEvent(null, null, null, mutableLocator);

        // Change the original locator after the SaxEvent has been created
        mutableLocator.setSystemId("secondSystemId");
        mutableLocator.setLineNumber(99);
        mutableLocator.setColumnNumber(99);

        // The event must still hold the original values
        Locator snapshot = event.getLocator();
        assertEquals("firstSystemId", snapshot.getSystemId());
        assertEquals(1, snapshot.getLineNumber());
        assertEquals(1, snapshot.getColumnNumber());
    }

    /**
     * Verify that the class tolerates {@code null} for the string arguments.
     * The locator itself must be non‑null; passing a {@code null} locator should raise a
     * {@link NullPointerException}.
     */
    @Test
    public void testNullStringArguments() {
        LocatorImpl locator = new LocatorImpl(); // a valid, empty locator

        SaxEvent event = new SaxEvent(null, null, null, locator);

        assertNull(event.getNamespaceURI());
        assertNull(event.getLocalName());
        assertNull(event.getQName());
        assertNotNull(event.getLocator()); // locator itself is still present
    }

    /**
     * Passing a {@code null} {@link Locator} to the constructor should result in a
     * {@link NullPointerException} because {@link LocatorImpl} copy constructor does not accept {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testNullLocatorThrowsException() {
        // The constructor is expected to throw NPE when locator is null
        new SaxEvent("ns", "local", "qName", null);
    }

    /**
     * The {@link LocatorImpl} stored inside {@link SaxEvent} should behave like a normal
     * {@link Locator}. This test checks a few additional methods for completeness.
     */
    @Test
    public void testLocatorMethodsBehaviour() {
        LocatorImpl original = new LocatorImpl();
        original.setSystemId("sysId");
        original.setPublicId("pubId");
        original.setLineNumber(10);
        original.setColumnNumber(20);
        original.setXMLVersion("1.1");

        SaxEvent event = new SaxEvent("ns", "local", "qName", original);
        Locator loc = event.getLocator();

        // Verify that the snapshot correctly reports all supported fields
        assertEquals("sysId", loc.getSystemId());
        assertEquals("pubId", loc.getPublicId());
        assertEquals(10, loc.getLineNumber());
        assertEquals(20, loc.getColumnNumber());
        // Locator interface does not expose XML version, but we can cast back to LocatorImpl
        if (loc instanceof LocatorImpl) {
            assertEquals("1.1", ((LocatorImpl) loc).getXMLVersion());
        }
    }
}
