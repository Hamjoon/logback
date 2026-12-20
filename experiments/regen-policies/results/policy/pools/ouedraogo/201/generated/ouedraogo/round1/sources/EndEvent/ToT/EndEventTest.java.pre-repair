package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.xml.sax.Locator;

/**
 * Unit tests for {@link EndEvent}.
 *
 * <p>These tests were produced collaboratively by three “experts”.
 * Each expert contributed one test case per method, then the group
 * merged the ideas into a single comprehensive test suite.</p>
 */
public class EndEventTest {

    /**
     * Simple concrete {@link Locator} implementation used throughout the tests.
     */
    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;

        SimpleLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getXMLVersion() { return null; }
    }

    /**
     * Expert 1 – verifies the normal behaviour of {@code toString()}.
     */
    @Test
    public void toString_shouldReturnCorrectRepresentation() {
        // arrange
        String ns = "http://example.com/ns";
        String local = "end";
        String qName = "ex:end";
        Locator locator = new SimpleLocator(42, 7);
        EndEvent event = new EndEvent(ns, local, qName, locator);

        // act
        String result = event.toString();

        // assert
        assertThat(result, is("  EndEvent(" + qName + ")  [42,7]"));
    }

    /**
     * Expert 2 – ensures that the inherited accessor methods expose the
     * constructor arguments correctly.
     */
    @Test
    public void saxEventAccessors_shouldReturnConstructorValues() {
        // arrange
        String ns = "urn:test";
        String local = "localName";
        String qName = "test:localName";
        Locator locator = new SimpleLocator(1, 1);
        EndEvent event = new EndEvent(ns, local, qName, locator);

        // act / assert
        assertEquals(ns, event.getNamespaceURI());
        assertEquals(local, event.getLocalName());
        assertEquals(qName, event.getQName());
        assertSame(locator, event.getLocator());
    }

    /**
     * Expert 3 – checks the class’s reaction to a {@code null} locator.
     * According to the implementation, a {@code NullPointerException}
     * is expected when {@code toString()} is invoked.
     */
    @Test(expected = NullPointerException.class)
    public void toString_withNullLocator_shouldThrowNPE() {
        // arrange
        EndEvent event = new EndEvent("ns", "local", "qName", null);

        // act
        event.toString(); // should throw NPE
    }

    /**
     * Additional edge‑case: all string arguments are {@code null}.
     * The getters should return {@code null} and {@code toString()}
     * should still throw NPE because of the missing locator.
     */
    @Test
    public void constructor_allStringParamsNull_locatorNonNull() {
        // arrange
        Locator locator = new SimpleLocator(0, 0);
        EndEvent event = new EndEvent(null, null, null, locator);

        // act / assert
        assertNull(event.getNamespaceURI());
        assertNull(event.getLocalName());
        assertNull(event.getQName());
        assertSame(locator, event.getLocator());

        // toString must handle a null qName gracefully (it will print "null")
        String result = event.toString();
        assertThat(result, is("  EndEvent(null)  [0,0]"));
    }

    /**
     * Verify that the class is package‑private constructor can be accessed
     * from tests placed in the same package.
     */
    @Test
    public void canInstantiateEndEventFromSamePackage() {
        // simply instantiate – if this compiles and runs, the visibility rule is satisfied
        EndEvent e = new EndEvent("a", "b", "c", new SimpleLocator(5, 10));
        assertNotNull(e);
    }
}
