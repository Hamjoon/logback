package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link EndEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct propagation of constructor arguments to the inherited {@link SaxEvent} fields.</li>
 *   <li>Behaviour of {@link EndEvent#toString()} with normal, null and edge‑case values.</li>
 *   <li>Verification that a {@code null} {@link Locator} causes a {@link NullPointerException}
 *       when {@code toString()} is invoked (the class does not guard against it).</li>
 * </ul>
 */
public class EndEventTest {

    private Locator locator;
    private final String NS_URI = "http://example.com/ns";
    private final String LOCAL_NAME = "end";
    private final String Q_NAME = "ex:end";

    @Before
    public void setUp() {
        // Create a mock Locator that returns deterministic line/column numbers.
        locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(42);
        Mockito.when(locator.getColumnNumber()).thenReturn(7);
    }

    @Test
    public void testConstructorAndInheritedGetters() {
        EndEvent event = new EndEvent(NS_URI, LOCAL_NAME, Q_NAME, locator);

        // Verify that the values passed to the constructor are exposed via the getters.
        assertEquals("Namespace URI should be stored", NS_URI, event.getNamespaceURI());
        assertEquals("Local name should be stored", LOCAL_NAME, event.getLocalName());
        assertEquals("Qualified name should be stored", Q_NAME, event.getQName());
        assertSame("Locator instance should be stored", locator, event.getLocator());
    }

    @Test
    public void testToStringWithTypicalValues() {
        EndEvent event = new EndEvent(NS_URI, LOCAL_NAME, Q_NAME, locator);
        String expected = "  EndEvent(" + Q_NAME + ")  [" + locator.getLineNumber() + "," + locator.getColumnNumber() + "]";
        assertEquals("toString() should format correctly", expected, event.toString());
    }

    @Test
    public void testToStringWithNullQualifiedName() {
        EndEvent event = new EndEvent(NS_URI, LOCAL_NAME, null, locator);
        String expected = "  EndEvent(null)  [" + locator.getLineNumber() + "," + locator.getColumnNumber() + "]";
        assertEquals("toString() must handle null qName gracefully", expected, event.toString());
    }

    @Test
    public void testToStringWithZeroLineAndColumn() {
        // Re‑configure the mock locator for edge values.
        Mockito.when(locator.getLineNumber()).thenReturn(0);
        Mockito.when(locator.getColumnNumber()).thenReturn(0);

        EndEvent event = new EndEvent(NS_URI, LOCAL_NAME, Q_NAME, locator);
        String expected = "  EndEvent(" + Q_NAME + ")  [0,0]";
        assertEquals("toString() should correctly display zero line/column numbers", expected, event.toString());
    }

    @Test
    public void testToStringWithNegativeLineAndColumn() {
        // Although unusual, the class does not prevent negative numbers.
        Mockito.when(locator.getLineNumber()).thenReturn(-5);
        Mockito.when(locator.getColumnNumber()).thenReturn(-10);

        EndEvent event = new EndEvent(NS_URI, LOCAL_NAME, Q_NAME, locator);
        String expected = "  EndEvent(" + Q_NAME + ")  [-5,-10]";
        assertEquals("toString() should reflect negative line/column numbers", expected, event.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringThrowsNPEWhenLocatorIsNull() {
        // Passing a null locator is allowed by the constructor (no check), but toString() dereferences it.
        EndEvent event = new EndEvent(NS_URI, LOCAL_NAME, Q_NAME, null);
        // This call must throw NPE.
        event.toString();
    }

    @Test
    public void testLocatorIsReturnedUnmodified() {
        EndEvent event = new EndEvent(NS_URI, LOCAL_NAME, Q_NAME, locator);
        // The locator retrieved from the event should be the same mock instance.
        Locator retrieved = event.getLocator();
        assertSame("Getter should return the exact locator instance supplied", locator, retrieved);
        // Verify that the mock behaves as expected when queried directly.
        assertThat(retrieved.getLineNumber(), is(42));
        assertThat(retrieved.getColumnNumber(), is(7));
    }

    @Test
    public void testMultipleEndEventInstancesAreIndependent() {
        Locator locator2 = Mockito.mock(Locator.class);
        Mockito.when(locator2.getLineNumber()).thenReturn(100);
        Mockito.when(locator2.getColumnNumber()).thenReturn(200);

        EndEvent event1 = new EndEvent("ns1", "local1", "q1", locator);
        EndEvent event2 = new EndEvent("ns2", "local2", "q2", locator2);

        assertNotSame("Different instances must have distinct locators", event1.getLocator(), event2.getLocator());
        assertEquals("First event line number", 42, event1.getLocator().getLineNumber());
        assertEquals("Second event line number", 100, event2.getLocator().getLineNumber());

        String expected1 = "  EndEvent(q1)  [42,7]";
        String expected2 = "  EndEvent(q2)  [100,200]";

        assertEquals(expected1, event1.toString());
        assertEquals(expected2, event2.toString());
    }
}
