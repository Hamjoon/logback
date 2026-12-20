package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;

/**
 * Unit tests for {@link EndEvent}.
 *
 * The tests verify:
 * <ul>
 *   <li>Correct string representation produced by {@code toString()}.</li>
 *   <li>Behaviour when {@code qName} is {@code null}.</li>
 *   <li>That a {@code NullPointerException} is thrown if the {@code Locator} is {@code null}
 *       (the implementation accesses {@code locator.getLineNumber()} directly).</li>
 *   <li>Inherited accessor methods return the values supplied to the constructor.</li>
 * </ul>
 */
public class EndEventTest {

    /** Simple concrete implementation of {@link Locator} used in the tests. */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
        @Override public void setLineNumber(int lineNumber) {}
        @Override public void setColumnNumber(int columnNumber) {}
        @Override public void setCharacterOffset(int offset) {}
    }

    /** Helper to create an {@link EndEvent} with the given parameters. */
    private EndEvent create(String namespaceURI, String localName, String qName,
                            int line, int column) {
        Locator locator = new SimpleLocator(line, column);
        // The constructor is package‑private, so we can invoke it directly from the same package.
        return new EndEvent(namespaceURI, localName, qName, locator);
    }

    @Test
    public void toStringProducesExpectedFormat() {
        EndEvent ev = create("http://example.com", "myLocal", "my:qName", 42, 7);
        String expected = "  EndEvent(my:qName)  [42,7]";
        assertEquals("toString() should match the required format", expected, ev.toString());
    }

    @Test
    public void toStringHandlesNullQName() {
        EndEvent ev = create("ns", "local", null, 1, 1);
        // When qName is null, String concatenation yields the literal "null".
        String expected = "  EndEvent(null)  [1,1]";
        assertEquals("toString() should gracefully handle a null qName", expected, ev.toString());
    }

    @Test(expected = NullPointerException.class)
    public void toStringThrowsWhenLocatorIsNull() {
        // Directly invoke the superclass constructor with a null locator.
        // The EndEvent class does not guard against a null locator,
        // so calling toString() must result in NPE.
        EndEvent ev = new EndEvent("ns", "local", "qName", null);
        ev.toString(); // should throw NPE
    }

    @Test
    public void gettersReturnConstructorValues() {
        String ns = "urn:test";
        String local = "localName";
        String qName = "prefix:localName";
        int line = 10;
        int column = 20;

        EndEvent ev = create(ns, local, qName, line, column);

        assertEquals("Namespace URI getter should return the value passed to the constructor",
                ns, ev.getNamespaceURI());

        assertEquals("Local name getter should return the value passed to the constructor",
                local, ev.getLocalName());

        assertEquals("QName getter should return the value passed to the constructor",
                qName, ev.getQName());

        Locator loc = ev.getLocator();
        assertNotNull("Locator getter should not be null", loc);
        assertEquals("Locator line number should match the value passed to the constructor",
                line, loc.getLineNumber());
        assertEquals("Locator column number should match the value passed to the constructor",
                column, loc.getColumnNumber());
    }
}
