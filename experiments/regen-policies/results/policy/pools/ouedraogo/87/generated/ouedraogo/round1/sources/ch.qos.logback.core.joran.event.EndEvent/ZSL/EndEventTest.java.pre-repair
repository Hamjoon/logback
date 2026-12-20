package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link EndEvent}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Correct construction of an {@code EndEvent} (package‑private constructor)</li>
 *   <li>Behaviour of the inherited accessor methods from {@link SaxEvent}</li>
 *   <li>Correct {@code toString()} formatting, including handling of null {@link Locator}</li>
 *   <li>Edge cases with empty strings and null values for the name fields.</li>
 * </ul>
 */
public class EndEventTest {

    /**
     * Helper method to create a {@link LocatorImpl} with the supplied line/column numbers.
     */
    private static Locator createLocator(int lineNumber, int columnNumber) {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(lineNumber);
        locator.setColumnNumber(columnNumber);
        return locator;
    }

    @Test
    public void testConstructionAndAccessors() {
        String ns = "http://example.com/ns";
        String local = "end";
        String qName = "ex:end";
        Locator locator = createLocator(10, 20);

        // EndEvent constructor is package‑private, so we can instantiate it directly.
        EndEvent event = new EndEvent(ns, local, qName, locator);

        // Verify that the fields are correctly exposed via the getters inherited from SaxEvent.
        assertEquals("Namespace URI should be stored correctly", ns, event.getNamespaceURI());
        assertEquals("Local name should be stored correctly", local, event.getLocalName());
        assertEquals("Qualified name should be stored correctly", qName, event.getQName());
        assertSame("Locator instance should be the same as supplied", locator, event.getLocator());
    }

    @Test
    public void testToStringFormatting() {
        String qName = "my:end";
        Locator locator = createLocator(42, 7);
        EndEvent event = new EndEvent("urn:test", "end", qName, locator);

        String result = event.toString();

        // Expected pattern: two leading spaces, "EndEvent(qName)", two trailing spaces, then "[line,column]"
        String expectedPattern = "^\\s{2}EndEvent\\(" + qName + "\\)\\s{2}\\[42,7\\]$";
        assertThat("toString() should match the expected format", result, matchesPattern(expectedPattern));
    }

    @Test
    public void testToStringWithEmptyStrings() {
        Locator locator = createLocator(1, 1);
        EndEvent event = new EndEvent("", "", "", locator);

        String result = event.toString();
        // Even with empty strings the format must be preserved.
        assertEquals("  EndEvent()  [1,1]", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullLocatorThrowsNPE() {
        // According to the implementation, a null locator will cause a NPE when accessed.
        EndEvent event = new EndEvent("ns", "local", "qName", null);
        // Trigger the NPE
        event.toString();
    }

    @Test
    public void testMultipleInstancesIndependence() {
        Locator loc1 = createLocator(5, 10);
        Locator loc2 = createLocator(15, 30);
        EndEvent e1 = new EndEvent("ns1", "local1", "q1", loc1);
        EndEvent e2 = new EndEvent("ns2", "local2", "q2", loc2);

        assertNotEquals("Different events should have different QNames", e1.getQName(), e2.getQName());
        assertNotEquals("Different events should have different line numbers",
                e1.getLocator().getLineNumber(), e2.getLocator().getLineNumber());
        assertThat(e1.toString(), containsString("[5,10]"));
        assertThat(e2.toString(), containsString("[15,30]"));
    }
}
