package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class SaxEventTest {

    /* --------------------------------------------------------------
     * Helper method – creates a simple LocatorImpl with known values.
     * -------------------------------------------------------------- */
    private LocatorImpl createLocator(int line, int column, String systemId, String publicId) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(line);
        loc.setColumnNumber(column);
        loc.setSystemId(systemId);
        loc.setPublicId(publicId);
        return loc;
    }

    /* --------------------------------------------------------------
     * 1. Basic “happy‑path” test – all fields non‑null and non‑empty.
     * -------------------------------------------------------------- */
    @Test
    public void testBasicConstructionAndGetters() {
        String ns = "http://example.com/ns";
        String local = "element";
        String qName = "ex:element";
        LocatorImpl originalLocator = createLocator(10, 20, "file.xml", "publicId");

        SaxEvent event = new SaxEvent(ns, local, qName, originalLocator);

        assertEquals("Namespace URI should be returned unchanged", ns, event.getNamespaceURI());
        assertEquals("Local name should be returned unchanged", local, event.getLocalName());
        assertEquals("QName should be returned unchanged", qName, event.getQName());

        Locator snapshot = event.getLocator();
        assertNotNull("Locator snapshot must not be null", snapshot);
        assertEquals("Line number should be copied", 10, snapshot.getLineNumber());
        assertEquals("Column number should be copied", 20, snapshot.getColumnNumber());
        assertEquals("System ID should be copied", "file.xml", snapshot.getSystemId());
        assertEquals("Public ID should be copied", "publicId", snapshot.getPublicId());
    }

    /* --------------------------------------------------------------
     * 2. Edge case – null strings for the three textual fields.
     * -------------------------------------------------------------- */
    @Test
    public void testNullStringFields() {
        LocatorImpl loc = createLocator(1, 1, null, null);

        SaxEvent event = new SaxEvent(null, null, null, loc);

        assertNull("Namespace URI should be null", event.getNamespaceURI());
        assertNull("Local name should be null", event.getLocalName());
        assertNull("QName should be null", event.getQName());

        // Locator handling is still normal
        Locator snapshot = event.getLocator();
        assertNotNull(snapshot);
        assertEquals(1, snapshot.getLineNumber());
    }

    /* --------------------------------------------------------------
     * 3. Edge case – empty strings.
     * -------------------------------------------------------------- */
    @Test
    public void testEmptyStringFields() {
        LocatorImpl loc = createLocator(2, 2, "empty.xml", null);

        SaxEvent event = new SaxEvent("", "", "", loc);

        assertEquals("Empty namespace URI should be returned", "", event.getNamespaceURI());
        assertEquals("Empty local name should be returned", "", event.getLocalName());
        assertEquals("Empty QName should be returned", "", event.getQName());
    }

    /* --------------------------------------------------------------
     * 4. Exception scenario – null locator should cause NPE.
     * -------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullLocatorThrowsNPE() {
        // All string arguments are irrelevant for this test.
        new SaxEvent("ns", "local", "qName", null);
    }

    /* --------------------------------------------------------------
     * 5. Locator snapshot independence – mutating the original locator
     *    after construction must NOT affect the stored snapshot.
     * -------------------------------------------------------------- */
    @Test
    public void testLocatorSnapshotIsIndependent() {
        LocatorImpl original = createLocator(5, 15, "original.xml", "origPublic");
        SaxEvent event = new SaxEvent("ns", "local", "qName", original);

        // Change the original locator after the SaxEvent has been created
        original.setLineNumber(99);
        original.setColumnNumber(199);
        original.setSystemId("changed.xml");
        original.setPublicId("changedPublic");

        Locator snapshot = event.getLocator();

        // Snapshot must still hold the *original* values
        assertEquals("Snapshot line number must remain unchanged", 5, snapshot.getLineNumber());
        assertEquals("Snapshot column number must remain unchanged", 15, snapshot.getColumnNumber());
        assertEquals("Snapshot system ID must remain unchanged", "original.xml", snapshot.getSystemId());
        assertEquals("Snapshot public ID must remain unchanged", "origPublic", snapshot.getPublicId());
    }

    /* --------------------------------------------------------------
     * 6. Multiple instances – ensure each instance keeps its own data.
     * -------------------------------------------------------------- */
    @Test
    public void testMultipleInstancesAreIndependent() {
        LocatorImpl loc1 = createLocator(1, 1, "one.xml", null);
        LocatorImpl loc2 = createLocator(2, 2, "two.xml", null);

        SaxEvent ev1 = new SaxEvent("ns1", "local1", "qName1", loc1);
        SaxEvent ev2 = new SaxEvent("ns2", "local2", "qName2", loc2);

        // Verify first instance
        assertEquals("ns1", ev1.getNamespaceURI());
        assertEquals("local1", ev1.getLocalName());
        assertEquals("qName1", ev1.getQName());
        assertEquals(1, ev1.getLocator().getLineNumber());

        // Verify second instance
        assertEquals("ns2", ev2.getNamespaceURI());
        assertEquals("local2", ev2.getLocalName());
        assertEquals("qName2", ev2.getQName());
        assertEquals(2, ev2.getLocator().getLineNumber());
    }
}
