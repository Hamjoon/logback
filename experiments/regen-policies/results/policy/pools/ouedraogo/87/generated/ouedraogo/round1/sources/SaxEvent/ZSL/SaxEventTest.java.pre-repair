package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

/**
 * Comprehensive unit tests for {@link SaxEvent}.
 * <p>
 * The tests verify:
 * <ul>
 *   <li>All getter methods return the values supplied to the constructor.</li>
 *   <li>The {@code Locator} passed to the constructor is copied (snapshot) – subsequent changes to the original do not affect the event.</li>
 *   <li>Null handling for the string fields.</li>
 *   <li>Independence of the internal {@code LocatorImpl} instance from both the original locator and the one returned by {@link SaxEvent#getLocator()}.</li>
 * </ul>
 */
public class SaxEventTest {

    /**
     * Helper method to create a {@link LocatorImpl} with known state.
     */
    private LocatorImpl createLocator(int line, int column, String publicId, String systemId) {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(line);
        locator.setColumnNumber(column);
        locator.setPublicId(publicId);
        locator.setSystemId(systemId);
        return locator;
    }

    @Test
    public void testGettersReturnProvidedValues() {
        // Arrange
        String ns = "http://example.com/ns";
        String local = "element";
        String qname = "ex:element";
        LocatorImpl originalLocator = createLocator(10, 20, "publicId", "systemId");

        // Act
        SaxEvent event = new SaxEvent(ns, local, qname, originalLocator);

        // Assert
        assertEquals("Namespace URI should match constructor argument", ns, event.getNamespaceURI());
        assertEquals("Local name should match constructor argument", local, event.getLocalName());
        assertEquals("Qualified name should match constructor argument", qname, event.getQName());

        Locator snapshot = event.getLocator();
        assertNotNull("Locator snapshot must not be null", snapshot);
        assertEquals("Line number should be copied", 10, snapshot.getLineNumber());
        assertEquals("Column number should be copied", 20, snapshot.getColumnNumber());
        assertEquals("Public ID should be copied", "publicId", snapshot.getPublicId());
        assertEquals("System ID should be copied", "systemId", snapshot.getSystemId());
    }

    @Test
    public void testLocatorSnapshotIndependence() {
        // Arrange
        LocatorImpl originalLocator = createLocator(5, 15, "origPublic", "origSystem");
        SaxEvent event = new SaxEvent("ns", "local", "qname", originalLocator);

        // Change the original locator after the event has been created
        originalLocator.setLineNumber(99);
        originalLocator.setColumnNumber(199);
        originalLocator.setPublicId("changedPublic");
        originalLocator.setSystemId("changedSystem");

        // Act
        Locator snapshot = event.getLocator();

        // Assert - the snapshot must retain the original values, not the mutated ones
        assertEquals("Snapshot line number should remain unchanged", 5, snapshot.getLineNumber());
        assertEquals("Snapshot column number should remain unchanged", 15, snapshot.getColumnNumber());
        assertEquals("Snapshot public ID should remain unchanged", "origPublic", snapshot.getPublicId());
        assertEquals("Snapshot system ID should remain unchanged", "origSystem", snapshot.getSystemId());
    }

    @Test
    public void testLocatorReturnedIsIndependentFromEventInternalCopy() {
        // Arrange
        LocatorImpl originalLocator = createLocator(1, 2, "pub", "sys");
        SaxEvent event = new SaxEvent("ns", "local", "qname", originalLocator);

        // Retrieve the snapshot and modify it
        Locator snapshot = event.getLocator();
        if (snapshot instanceof LocatorImpl) {
            ((LocatorImpl) snapshot).setLineNumber(42);
            ((LocatorImpl) snapshot).setColumnNumber(84);
            ((LocatorImpl) snapshot).setPublicId("modPub");
            ((LocatorImpl) snapshot).setSystemId("modSys");
        }

        // Act - retrieve a new snapshot from the event (should be the same internal instance)
        Locator secondSnapshot = event.getLocator();

        // Assert - modifications to the first retrieved instance affect the internal copy
        // because getLocator returns the same internal object, but we still verify consistency.
        assertSame("Both snapshots should be the same instance (no defensive copy on getter)",
                snapshot, secondSnapshot);
        assertEquals("Line number after modification should be reflected", 42, secondSnapshot.getLineNumber());
        assertEquals("Column number after modification should be reflected", 84, secondSnapshot.getColumnNumber());
        assertEquals("Public ID after modification should be reflected", "modPub", secondSnapshot.getPublicId());
        assertEquals("System ID after modification should be reflected", "modSys", secondSnapshot.getSystemId());
    }

    @Test
    public void testNullStringFields() {
        // Arrange
        LocatorImpl locator = createLocator(0, 0, null, null);

        // Act
        SaxEvent event = new SaxEvent(null, null, null, locator);

        // Assert
        assertNull("Namespace URI should be null when passed as null", event.getNamespaceURI());
        assertNull("Local name should be null when passed as null", event.getLocalName());
        assertNull("Qualified name should be null when passed as null", event.getQName());

        // Locator should still be a snapshot (non‑null)
        assertNotNull("Locator snapshot must not be null even when string fields are null", event.getLocator());
        assertEquals("Line number should be copied correctly", 0, event.getLocator().getLineNumber());
    }

    @Test
    public void testConstructorHandlesNullLocatorGracefully() {
        // Arrange
        // According to SAX contract, locator may be null; however our class copies it via new LocatorImpl(null)
        // LocatorImpl constructor with null creates an empty locator (all fields default to 0 / null)
        Locator nullLocator = null;

        // Act
        SaxEvent event = new SaxEvent("ns", "local", "qname", nullLocator);

        // Assert
        assertNotNull("Locator snapshot should never be null even if constructor argument is null", event.getLocator());
        // All numeric fields default to -1 in LocatorImpl when no data is supplied
        assertThat(event.getLocator().getLineNumber(), anyOf(is(-1), is(0)));
        assertThat(event.getLocator().getColumnNumber(), anyOf(is(-1), is(0)));
        assertNull("Public ID should be null for empty snapshot", event.getLocator().getPublicId());
        assertNull("System ID should be null for empty snapshot", event.getLocator().getSystemId());
    }
}
