package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EndEvent}.
 *
 * <p>Steps performed (as required by the exercise):
 *
 * <ol>
 *   <li>Extracted public API (inherited from {@code SaxEvent}) and the {@code toString()} method.</li>
 *   <li>Created a basic test for each observable behaviour.</li>
 *   <li>Identified edge‑cases:
 *       <ul>
 *         <li> {@code qName} may be {@code null}.</li>
 *         <li> Locator line/column numbers may be negative.</li>
 *         <li> {@code locator} itself may be {@code null} – leads to NPE in {@code toString()}.</li>
 *         <li> Normal operation of inherited getters.</li>
 *       </ul>
 *   </li>
 *   <li>Added dedicated tests for each edge‑case / exception scenario.</li>
 *   <li>Combined everything into a single test class.</li>
 * </ol>
 *
 * <p>The constructor of {@code EndEvent} is package‑private, therefore the test class lives in the same
 * package so it can instantiate the class directly without reflection or mocking.</p>
 */
public class EndEventTest {

    /**
     * Helper method to build an {@code EndEvent} with a fully‑initialised {@link LocatorImpl}.
     *
     * @param namespaceURI the namespace URI (may be {@code null})
     * @param localName    the local name (may be {@code null})
     * @param qName        the qualified name (may be {@code null})
     * @param lineNumber   line number for the locator
     * @param columnNumber column number for the locator
     * @return a new {@code EndEvent} instance
     */
    private EndEvent createEndEvent(String namespaceURI,
                                    String localName,
                                    String qName,
                                    int lineNumber,
                                    int columnNumber) {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(lineNumber);
        locator.setColumnNumber(columnNumber);
        return new EndEvent(namespaceURI, localName, qName, locator);
    }

    /*** Basic functionality tests ***/

    @Test
    public void testToString_WithNormalValues() {
        EndEvent event = createEndEvent("http://example.com", "local", "myTag", 10, 20);
        String expected = "  EndEvent(myTag)  [10,20]";
        assertEquals("toString() should format correctly with normal values", expected, event.toString());
    }

    /*** Edge‑case tests ***/

    @Test
    public void testToString_WithNullQName() {
        EndEvent event = createEndEvent("ns", "ln", null, 1, 1);
        String expected = "  EndEvent(null)  [1,1]";
        assertEquals("toString() must handle a null qName", expected, event.toString());
    }

    @Test
    public void testToString_WithNegativeLineAndColumn() {
        EndEvent event = createEndEvent("", "", "tag", -5, -8);
        String expected = "  EndEvent(tag)  [-5,-8]";
        assertEquals("toString() should reflect negative line/column numbers", expected, event.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_WithNullLocatorThrowsNPE() {
        // Directly pass a null locator – the constructor accepts it, but toString() dereferences it.
        EndEvent event = new EndEvent("ns", "ln", "qName", null);
        // The following call must throw NPE
        event.toString();
    }

    /*** Inherited accessor tests ***/

    @Test
    public void testInheritedGetters() {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(100);
        locator.setColumnNumber(200);

        EndEvent event = new EndEvent("uri", "localName", "qName", locator);

        assertEquals("uri", event.getNamespaceURI());
        assertEquals("localName", event.getLocalName());
        assertEquals("qName", event.getQName());
        assertSame("Locator instance should be returned unchanged", locator, event.getLocator());
    }
}
