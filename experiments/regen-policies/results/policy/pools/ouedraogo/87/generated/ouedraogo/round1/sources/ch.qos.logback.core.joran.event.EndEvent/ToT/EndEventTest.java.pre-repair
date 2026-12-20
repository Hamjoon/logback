package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;

/**
 * Unit tests for {@link EndEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical construction and {@code toString()} output.</li>
 *   <li>Behaviour with empty or special‑character values.</li>
 *   <li>Verification that the inherited {@link SaxEvent} fields and getters are correctly populated.</li>
 *   <li>Failure scenario when {@code locator} is {@code null} (the class does not guard against it).</li>
 * </ul>
 */
public class EndEventTest {

    /**
     * Minimal concrete implementation of {@link Locator} used only for testing.
     */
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
        @Override public String getXMLVersion() { return null; }
    }

    /**
     * Verify that a normal {@code EndEvent} produces the expected string representation
     * and that all inherited fields are correctly initialised.
     */
    @Test
    public void testToStringTypical() {
        // arrange
        String ns = "http://example.org/ns";
        String local = "end";
        String qName = "ex:end";
        Locator locator = new SimpleLocator(12, 34);

        EndEvent event = new EndEvent(ns, local, qName, locator);

        // act
        String result = event.toString();

        // assert
        String expected = "  EndEvent(" + qName + ")  [" + locator.getLineNumber() + "," + locator.getColumnNumber() + "]";
        assertEquals("toString() should follow the defined format", expected, result);

        // also verify the inherited fields / getters
        assertEquals(ns, event.namespaceURI);
        assertEquals(local, event.localName);
        assertEquals(qName, event.qName);
        assertSame(locator, event.locator);

        assertEquals(local, event.getLocalName());
        assertEquals(qName, event.getQName());
        assertEquals(ns, event.getNamespaceURI());
        assertSame(locator, event.getLocator());
    }

    /**
     * Verify behaviour when empty strings and unusual characters are supplied.
     * The class does not perform validation, so the output must reflect the raw values.
     */
    @Test
    public void testToStringWithEmptyAndSpecialChars() {
        // arrange
        String ns = "";
        String local = "";
        String qName = "Ω-∑/\\\"'"; // contains Unicode, dash, slash, back‑slash and quotes
        Locator locator = new SimpleLocator(0, 0);

        EndEvent event = new EndEvent(ns, local, qName, locator);

        // act
        String result = event.toString();

        // assert
        String expected = "  EndEvent(" + qName + ")  [" + locator.getLineNumber() + "," + locator.getColumnNumber() + "]";
        assertEquals(expected, result);
    }

    /**
     * The implementation assumes {@code locator} is non‑null.
     * Supplying {@code null} should result in a {@link NullPointerException}
     * when {@code toString()} is invoked.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullLocatorThrows() {
        // arrange
        EndEvent event = new EndEvent("ns", "local", "qName", null);

        // act – this call must throw NPE because the code accesses locator.getLineNumber()
        event.toString();
    }
}
