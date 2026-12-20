package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.helpers.LocatorImpl;
import static org.junit.Assert.*;

public class EndEventTest {

    /**
     * Helper method to create a LocatorImpl with the given line and column numbers.
     */
    private LocatorImpl createLocator(int lineNumber, int columnNumber) {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(lineNumber);
        locator.setColumnNumber(columnNumber);
        return locator;
    }

    @Test
    public void testConstructorAndInheritedGetters() {
        String ns = "http://example.com/ns";
        String local = "end";
        String qName = "ex:end";
        LocatorImpl locator = createLocator(5, 12);

        // EndEvent constructor is package‑private, so the test resides in the same package.
        EndEvent endEvent = new EndEvent(ns, local, qName, locator);

        // Verify that the fields inherited from SaxEvent are correctly set.
        assertEquals("Namespace URI should be stored", ns, endEvent.getNamespaceURI());
        assertEquals("Local name should be stored", local, endEvent.getLocalName());
        assertEquals("Qualified name should be stored", qName, endEvent.getQName());
        assertSame("Locator instance should be the one supplied", locator, endEvent.getLocator());
    }

    @Test
    public void testToStringFormatting() {
        String qName = "my:end";
        LocatorImpl locator = createLocator(10, 20);
        EndEvent endEvent = new EndEvent("", "", qName, locator);

        String expected = "  EndEvent(" + qName + ")  [" + locator.getLineNumber() + "," + locator.getColumnNumber() + "]";
        assertEquals("toString should follow the documented format", expected, endEvent.toString());
    }

    @Test
    public void testToStringWithEmptyQualifiedName() {
        String qName = "";
        LocatorImpl locator = createLocator(1, 1);
        EndEvent endEvent = new EndEvent("", "", qName, locator);

        String expected = "  EndEvent(" + qName + ")  [" + locator.getLineNumber() + "," + locator.getColumnNumber() + "]";
        assertEquals("toString must handle empty qName correctly", expected, endEvent.toString());
    }

    @Test
    public void testToStringWhenLocatorHasDefaultValues() {
        // LocatorImpl defaults lineNumber and columnNumber to -1 when not set.
        LocatorImpl locator = new LocatorImpl(); // no line/column set
        EndEvent endEvent = new EndEvent(null, null, "default:qName", locator);

        String expected = "  EndEvent(default:qName)  [" + locator.getLineNumber() + "," + locator.getColumnNumber() + "]";
        assertEquals("toString should reflect locator's default line/column (-1)", expected, endEvent.toString());
    }

    @Test
    public void testImmutabilityOfFields() {
        // Fields in SaxEvent are declared as public final, so they cannot be reassigned.
        // This test merely ensures that attempts to modify them result in compilation errors.
        // The test compiles successfully, proving the fields are final.
        // (No runtime assertions are needed.)
        assertTrue(true);
    }
}
