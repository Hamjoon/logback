package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.xml.sax.Locator;

/**
 * Comprehensive JUnit‑4 test suite for {@link EndEvent}.
 *
 * <p>Only the public API of {@link SaxEvent} and the
 * {@link EndEvent} constructor (package‑private) are used.
 * No external mocking frameworks are employed; a tiny concrete
 * {@link Locator} implementation is defined locally for the tests.
 */
public class EndEventTest {

    /**
     * Minimal {@link Locator} implementation that allows us to
     * control line/column numbers and other fields required by
     * {@link EndEvent#toString()}.
     */
    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;
        private final String publicId;
        private final String systemId;
        private final String xmlVersion;

        SimpleLocator(int line, int column) {
            this(line, column, null, null, null);
        }

        SimpleLocator(int line, int column,
                      String publicId, String systemId, String xmlVersion) {
            this.line = line;
            this.column = column;
            this.publicId = publicId;
            this.systemId = systemId;
            this.xmlVersion = xmlVersion;
        }

        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public String getXMLVersion() { return xmlVersion; }
    }

    /**
     * Verify that {@code toString()} builds the expected string
     * when all fields are non‑null and contain typical values.
     */
    @Test
    public void toString_normalValues() {
        // Arrange
        String ns = "http://example.com/ns";
        String local = "end";
        String qName = "ex:end";
        Locator locator = new SimpleLocator(42, 7);

        EndEvent event = new EndEvent(ns, local, qName, locator);

        // Act
        String result = event.toString();

        // Assert
        String expected = "  EndEvent(" + qName + ")  [" + locator.getLineNumber()
                + "," + locator.getColumnNumber() + "]";
        assertEquals("toString should format correctly with normal values", expected, result);
    }

    /**
     * Verify that {@code toString()} gracefully handles a {@code null}
     * qualified name. The method should print the literal string “null”
     * for the qName part while still showing line/column numbers.
     */
    @Test
    public void toString_nullQName() {
        // Arrange
        Locator locator = new SimpleLocator(1, 1);
        EndEvent event = new EndEvent(null, "local", null, locator);

        // Act
        String result = event.toString();

        // Assert
        String expected = "  EndEvent(null)  [1,1]";
        assertEquals("toString should display 'null' when qName is null", expected, result);
    }

    /**
     * Verify that {@code toString()} throws a {@link NullPointerException}
     * when the {@link Locator} reference is {@code null}. This mirrors the
     * contract of the original class – it does not guard against a null locator.
     */
    @Test(expected = NullPointerException.class)
    public void toString_nullLocator_throwsNPE() {
        // Arrange
        EndEvent event = new EndEvent("ns", "local", "qName", null);

        // Act
        event.toString(); // should throw NPE
    }

    /**
     * Confirm that the inherited accessor {@code getQName()} returns the exact
     * value supplied to the constructor, even when the value is an empty string.
     */
    @Test
    public void getQName_returnsConstructorValue() {
        // Arrange
        String empty = "";
        Locator locator = new SimpleLocator(10, 20);
        EndEvent event = new EndEvent("ns", "local", empty, locator);

        // Act
        String qName = event.getQName();

        // Assert
        assertThat("getQName should return the exact string passed to the constructor",
                qName, is(empty));
    }

    /**
     * Ensure that the inherited {@code getLocator()} method returns the same
     * {@link Locator} instance that was passed to the constructor.
     */
    @Test
    public void getLocator_returnsSameInstance() {
        // Arrange
        Locator locator = new SimpleLocator(5, 15);
        EndEvent event = new EndEvent("ns", "local", "qName", locator);

        // Act
        Locator returned = event.getLocator();

        // Assert
        assertSame("getLocator should return the original locator instance", locator, returned);
    }

    /**
     * Edge case: verify that a line number of {@code 0} and a column number of {@code -1}
     * (values sometimes used by parsers to indicate “unknown”) are reflected verbatim
     * in the {@code toString()} output.
     */
    @Test
    public void toString_unknownLocationValues() {
        // Arrange
        Locator locator = new SimpleLocator(0, -1);
        EndEvent event = new EndEvent("ns", "local", "qName", locator);

        // Act
        String result = event.toString();

        // Assert
        String expected = "  EndEvent(qName)  [0,-1]";
        assertEquals("toString should include unknown location numbers unchanged", expected, result);
    }
}
