package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

/**
 * Comprehensive JUnit 4 test suite for {@link SaxEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal usage – all fields are non‑null.</li>
 *   <li>Edge cases – fields (except the {@code Locator}) are {@code null}.</li>
 *   <li>Snapshot behaviour of the {@code Locator} – the internal {@code LocatorImpl}
 *       must be a copy taken at construction time.</li>
 *   <li>Error handling – passing a {@code null} {@code Locator} should raise a
 *       {@link NullPointerException}.</li>
 * </ul>
 *
 * Only APIs that appear in the source of {@link SaxEvent} or in the
 * documented signatures of {@code org.xml.sax.Locator} and
 * {@code org.xml.sax.helpers.LocatorImpl} are used. No mocking or subclassing
 * of library classes is performed.
 */
public class SaxEventTest {

    /**
     * Verify that all getter methods return the exact values supplied to the
     * constructor when those values are non‑null.
     */
    @Test
    public void testGettersReturnSuppliedValues() {
        // Arrange
        String ns = "http://example.com/ns";
        String local = "element";
        String qName = "ex:element";
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(12);
        locator.setColumnNumber(34);
        locator.setSystemId("file:/tmp/config.xml");

        // Act
        SaxEvent event = new SaxEvent(ns, local, qName, locator);

        // Assert
        assertEquals("Namespace URI should match constructor argument", ns, event.getNamespaceURI());
        assertEquals("Local name should match constructor argument", local, event.getLocalName());
        assertEquals("Qualified name should match constructor argument", qName, event.getQName());

        Locator eventLocator = event.getLocator();
        assertNotNull("Locator returned by event must not be null", eventLocator);
        assertEquals("Line number should be copied from original locator", 12, eventLocator.getLineNumber());
        assertEquals("Column number should be copied from original locator", 34, eventLocator.getColumnNumber());
        assertEquals("System ID should be copied from original locator", "file:/tmp/config.xml", eventLocator.getSystemId());
    }

    /**
     * The {@code SaxEvent} constructor must take a *snapshot* of the supplied
     * {@code Locator}.  Mutating the original after construction must not affect
     * the locator stored inside the event.
     */
    @Test
    public void testLocatorSnapshotIndependence() {
        // Arrange – original locator with initial state
        LocatorImpl original = new LocatorImpl();
        original.setLineNumber(5);
        original.setColumnNumber(7);
        original.setPublicId("public-id");
        original.setSystemId("system-id");

        // Act – create the event (snapshot is taken here)
        SaxEvent event = new SaxEvent("ns", "ln", "qn", original);

        // Mutate the original locator after the event has been created
        original.setLineNumber(99);
        original.setColumnNumber(88);
        original.setSystemId("changed-system-id");

        // Assert – the event's locator must retain the original values
        Locator snapshot = event.getLocator();
        assertEquals("Snapshot line number must remain unchanged", 5, snapshot.getLineNumber());
        assertEquals("Snapshot column number must remain unchanged", 7, snapshot.getColumnNumber());
        assertEquals("Snapshot system ID must remain unchanged", "system-id", snapshot.getSystemId());

        // Also ensure that the stored locator is not the same instance as the one passed in
        assertNotSame("Event should hold a copy, not the original Locator instance", original, snapshot);
    }

    /**
     * Passing a {@code null} {@code Locator} to the constructor should result in a
     * {@link NullPointerException}.  This is the only error scenario exposed by the
     * current implementation because all other fields accept {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullLocator() {
        // Arrange – a null locator
        Locator nullLocator = null;

        // Act – this should throw NullPointerException
        new SaxEvent("ns", "ln", "qn", nullLocator);
    }

    /**
     * Verify that the class gracefully handles {@code null} values for the
     * string fields.  The getters should simply return {@code null} for those
     * properties.
     */
    @Test
    public void testConstructorAcceptsNullStringFields() {
        // Arrange – a valid locator but all string arguments are null
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(1);
        locator.setColumnNumber(1);

        // Act
        SaxEvent event = new SaxEvent(null, null, null, locator);

        // Assert
        assertNull("Namespace URI should be null when supplied as null", event.getNamespaceURI());
        assertNull("Local name should be null when supplied as null", event.getLocalName());
        assertNull("Qualified name should be null when supplied as null", event.getQName());
        // The locator must still be correctly snapshot
        assertNotNull("Locator must still be present even if strings are null", event.getLocator());
        assertEquals(1, event.getLocator().getLineNumber());
        assertEquals(1, event.getLocator().getColumnNumber());
    }

    /**
     * Ensure that the {@code LocatorImpl} created inside the event is *functionally*
     * equivalent to a freshly constructed {@code LocatorImpl} with the same state.
     * This test indirectly checks that the constructor does not retain any hidden
     * references to the original locator that could be mutated via reflection.
     */
    @Test
    public void testInternalLocatorIsIndependentAndFullyInitialized() {
        // Arrange – original locator with a full set of properties
        LocatorImpl original = new LocatorImpl();
        original.setLineNumber(10);
        original.setColumnNumber(20);
        original.setPublicId("public-id");
        original.setSystemId("system-id");
        original.setXMLVersion("1.0");

        // Act
        SaxEvent event = new SaxEvent("ns", "ln", "qn", original);
        Locator snapshot = event.getLocator();

        // Assert – all properties are correctly copied
        assertEquals(10, snapshot.getLineNumber());
        assertEquals(20, snapshot.getColumnNumber());
        assertEquals("public-id", snapshot.getPublicId());
        assertEquals("system-id", snapshot.getSystemId());
        assertEquals("1.0", ((LocatorImpl) snapshot).getXMLVersion());

        // Ensure independence
        original.setLineNumber(999);
        original.setSystemId("modified");
        assertEquals(10, snapshot.getLineNumber());
        assertEquals("system-id", snapshot.getSystemId());
    }
}
