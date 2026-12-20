package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EndEventTest {

    /** Helper method to create a simple Locator implementation. */
    private Locator createLocator(final int line, final int column) {
        return new Locator() {
            @Override public String getPublicId() { return null; }
            @Override public String getSystemId() { return null; }
            @Override public int getLineNumber() { return line; }
            @Override public int getColumnNumber() { return column; }
            @Override public int getCharacterOffset() { return -1; }
            @Override public String getXMLVersion() { return null; }
        };
    }

    // -------------------------------------------------------------------------
    // 1. List of public methods (including inherited ones) in EndEvent
    // -------------------------------------------------------------------------
    // EndEvent(String namespaceURI, String localName, String qName, Locator locator)   // package‑private ctor
    // public String getNamespaceURI()
    // public String getLocalName()
    // public String getQName()
    // public Locator getLocator()
    // public String toString()
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorAndInheritedGetters() {
        String ns = "http://example.com/ns";
        String local = "end";
        String qName = "ex:end";
        Locator loc = createLocator(5, 12);

        EndEvent event = new EndEvent(ns, local, qName, loc);

        assertEquals("Namespace URI should be stored", ns, event.getNamespaceURI());
        assertEquals("Local name should be stored", local, event.getLocalName());
        assertEquals("Qualified name should be stored", qName, event.getQName());
        assertSame("Locator instance should be the same", loc, event.getLocator());
    }

    @Test
    public void testToStringNormalValues() {
        Locator loc = createLocator(7, 3);
        EndEvent event = new EndEvent("urn:test", "testLocal", "test:qName", loc);

        String expected = "  EndEvent(test:qName)  [7,3]";
        assertEquals("toString should format correctly", expected, event.toString());
    }

    @Test
    public void testToStringWithNullQName() {
        Locator loc = createLocator(1, 1);
        EndEvent event = new EndEvent("urn:test", "local", null, loc);

        String expected = "  EndEvent(null)  [1,1]";
        assertEquals("toString must handle null qName", expected, event.toString());
    }

    @Test
    public void testToStringWithNegativeLineAndColumn() {
        Locator loc = createLocator(-10, -20);
        EndEvent event = new EndEvent("urn:test", "local", "q:name", loc);

        String expected = "  EndEvent(q:name)  [-10,-20]";
        assertEquals("toString should include negative line/column numbers", expected, event.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullLocatorThrowsNPE() {
        // The constructor accepts a null locator; toString() dereferences it,
        // therefore a NullPointerException is expected.
        EndEvent event = new EndEvent("urn:test", "local", "q:name", null);
        // Trigger the NPE
        event.toString();
    }

    @Test
    public void testEmptyStringsInConstructor() {
        Locator loc = createLocator(2, 4);
        EndEvent event = new EndEvent("", "", "", loc);

        assertEquals("", event.getNamespaceURI());
        assertEquals("", event.getLocalName());
        assertEquals("", event.getQName());

        String expected = "  EndEvent()  [2,4]";
        assertEquals("toString should handle empty qName gracefully", expected, event.toString());
    }

    @Test
    public void testGetterConsistencyAfterMultipleCalls() {
        Locator loc = createLocator(15, 30);
        EndEvent event = new EndEvent("ns", "ln", "qn", loc);

        // Call getters repeatedly and ensure they always return the same values
        for (int i = 0; i < 5; i++) {
            assertEquals("ns", event.getNamespaceURI());
            assertEquals("ln", event.getLocalName());
            assertEquals("qn", event.getQName());
            assertSame(loc, event.getLocator());
        }
    }
}
