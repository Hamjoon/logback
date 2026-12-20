package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EndEventTest {

    /** Simple concrete implementation of {@link Locator} used only for testing. */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;
        private final String publicId;
        private final String systemId;

        SimpleLocator(int lineNumber, int columnNumber) {
            this(lineNumber, columnNumber, null, null);
        }

        SimpleLocator(int lineNumber, int columnNumber, String publicId, String systemId) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.publicId = publicId;
            this.systemId = systemId;
        }

        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public String getXMLVersion() { return null; }
        @Override public String getEncoding() { return null; }
        @Override public boolean isStandalone() { return false; }
        @Override public String getNamespaceURI(String prefix) { return null; }
        @Override public String getPrefix(String uri) { return null; }
        @Override public int getDepth() { return 0; }
        @Override public String getBaseURI() { return null; }
    }

    /** Helper to create an EndEvent with the supplied parameters. */
    private EndEvent createEndEvent(String namespaceURI, String localName, String qName, Locator locator) {
        // The constructor is package‑private, therefore the test class (in the same package) can call it directly.
        return new EndEvent(namespaceURI, localName, qName, locator);
    }

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testToStringNormalValues() {
        Locator locator = new SimpleLocator(10, 20);
        EndEvent event = createEndEvent("http://example.com/ns", "local", "myElement", locator);

        String expected = "  EndEvent(myElement)  [10,20]";
        assertEquals("toString should format correctly with normal values", expected, event.toString());
    }

    @Test
    public void testGetterMethodsReturnSuppliedValues() {
        Locator locator = new SimpleLocator(1, 2);
        EndEvent event = createEndEvent("nsURI", "localName", "qNameValue", locator);

        assertThat(event.getNamespaceURI(), is("nsURI"));
        assertThat(event.getLocalName(), is("localName"));
        assertThat(event.getQName(), is("qNameValue"));
        assertThat(event.getLocator(), sameInstance(locator));
    }

    // -------------------------------------------------------------------------
    //  Edge‑case and exception tests
    // -------------------------------------------------------------------------

    @Test
    public void testToStringWithNullQName() {
        Locator locator = new SimpleLocator(5, 7);
        EndEvent event = createEndEvent("ns", "local", null, locator);

        String expected = "  EndEvent(null)  [5,7]";
        assertEquals("toString should handle a null qName gracefully", expected, event.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullLocatorThrowsNPE() {
        // Passing null for locator – the constructor accepts it, but toString dereferences it.
        EndEvent event = createEndEvent("ns", "local", "name", null);
        // The following call must raise NPE.
        event.toString();
    }

    @Test
    public void testToStringWithNegativeLineAndColumnNumbers() {
        Locator locator = new SimpleLocator(-1, -42);
        EndEvent event = createEndEvent("ns", "local", "elem", locator);

        String expected = "  EndEvent(elem)  [-1,-42]";
        assertEquals("toString should reflect negative line/column numbers as‑is", expected, event.toString());
    }

    @Test
    public void testConstructorAcceptsAllNullParametersExceptLocator() {
        // Only locator is required for toString; the other strings may be null.
        Locator locator = new SimpleLocator(0, 0);
        EndEvent event = createEndEvent(null, null, null, locator);

        assertNull(event.getNamespaceURI());
        assertNull(event.getLocalName());
        assertNull(event.getQName());
        assertThat(event.getLocator(), sameInstance(locator));

        // toString must still work (qName is null, line/column are 0)
        String expected = "  EndEvent(null)  [0,0]";
        assertEquals(expected, event.toString());
    }
}
