package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EndEventTest {

    /**
     * Simple concrete implementation of {@link Locator} used for testing.
     */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;
        private final String publicId;
        private final String systemId;
        private final String xmlVersion;

        SimpleLocator(int lineNumber, int columnNumber) {
            this(lineNumber, columnNumber, null, null, null);
        }

        SimpleLocator(int lineNumber, int columnNumber, String publicId,
                      String systemId, String xmlVersion) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.publicId = publicId;
            this.systemId = systemId;
            this.xmlVersion = xmlVersion;
        }

        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
        @Override public String getXMLVersion() { return xmlVersion; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
    }

    /**
     * Verify that the constructor correctly stores all supplied values and that
     * the inherited accessor methods return them unchanged.
     */
    @Test
    public void constructorAndAccessors_workAsExpected() {
        String ns = "http://example.com/ns";
        String local = "end";
        String qName = "ex:end";
        Locator locator = new SimpleLocator(12, 34);

        EndEvent event = new EndEvent(ns, local, qName, locator);

        // inherited fields are public final, but we still verify getters
        assertEquals("Namespace URI should be preserved", ns, event.getNamespaceURI());
        assertEquals("Local name should be preserved", local, event.getLocalName());
        assertEquals("Qualified name should be preserved", qName, event.getQName());
        assertSame("Locator instance should be the same object", locator, event.getLocator());

        // also verify the public final fields directly (they are part of SaxEvent)
        assertEquals(ns, event.namespaceURI);
        assertEquals(local, event.localName);
        assertEquals(qName, event.qName);
        assertSame(locator, event.locator);
    }

    /**
     * The {@code toString()} representation must follow the exact format:
     *   "  EndEvent(<qName>)  [<line>,<column>]"
     */
    @Test
    public void toString_producesCorrectFormat() {
        Locator locator = new SimpleLocator(7, 19);
        EndEvent event = new EndEvent("uri", "local", "my:end", locator);

        String expected = "  EndEvent(my:end)  [7,19]";
        assertEquals("toString format is incorrect", expected, event.toString());
    }

    /**
     * Verify that {@code toString()} correctly handles qNames that contain
     * whitespace or special characters – it should embed them verbatim.
     */
    @Test
    public void toString_handlesSpecialCharactersInQName() {
        Locator locator = new SimpleLocator(1, 2);
        String weirdQName = "sp ace:weird<name>";
        EndEvent event = new EndEvent("", "", weirdQName, locator);

        String expected = "  EndEvent(" + weirdQName + ")  [1,2]";
        assertEquals("toString should include the raw qName", expected, event.toString());
    }

    /**
     * Passing a {@code null} locator is allowed by the constructor (the
     * superclass does not guard against it), but calling {@code toString()}
     * should then throw a {@link NullPointerException} because the method
     * dereferences {@code locator}.
     */
    @Test(expected = NullPointerException.class)
    public void toString_withNullLocator_throwsNPE() {
        EndEvent event = new EndEvent("ns", "local", "qName", null);
        // This call is expected to throw NPE
        event.toString();
    }

    /**
     * Ensure that a {@code null} qName does not affect the other aspects of the
     * object. The {@code toString()} method will embed the string "null"
     * because of Java's concatenation rules.
     */
    @Test
    public void toString_withNullQName_embedsLiteralNull() {
        Locator locator = new SimpleLocator(3, 5);
        EndEvent event = new EndEvent("ns", "local", null, locator);

        String expected = "  EndEvent(null)  [3,5]";
        assertEquals("toString should display 'null' when qName is null", expected, event.toString());
    }
}
