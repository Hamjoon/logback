package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Unit tests for {@link EndEvent}.
 *
 * <p>The tests focus on the behaviour inherited from {@link SaxEvent}
 * (field visibility and accessor correctness) and on the {@code toString()}
 * implementation which combines the qualified name with the line/column
 * information supplied by the {@link Locator}.</p>
 */
public class EndEventTest {

    /**
     * Helper that creates a {@link Locator} mock returning the supplied line
     * and column numbers.
     */
    private static Locator locator(int line, int column) {
        Locator loc = Mockito.mock(Locator.class);
        Mockito.when(loc.getLineNumber()).thenReturn(line);
        Mockito.when(loc.getColumnNumber()).thenReturn(column);
        return loc;
    }

    @Test
    public void toString_ShouldIncludeQNameAndLocation() {
        Locator loc = locator(42, 7);
        EndEvent event = new EndEvent("http://example.com", "local", "myElement", loc);

        String result = event.toString();

        // Expected format: "  EndEvent(myElement)  [42,7]"
        assertThat(result, is("  EndEvent(myElement)  [42,7]"));
    }

    @Test
    public void toString_ShouldHandleNullQNameGracefully() {
        Locator loc = locator(1, 1);
        EndEvent event = new EndEvent(null, null, null, loc);

        String result = event.toString();

        // When qName is null, String concatenation yields the literal "null"
        assertThat(result, is("  EndEvent(null)  [1,1]"));
    }

    @Test(expected = NullPointerException.class)
    public void toString_ShouldThrowNPE_WhenLocatorIsNull() {
        // Passing a null locator will cause a NPE inside toString()
        EndEvent event = new EndEvent("", "", "elem", null);
        event.toString(); // should throw
    }

    @Test
    public void saxEventFields_ShouldBeExposedAndImmutable() {
        Locator loc = locator(5, 10);
        EndEvent event = new EndEvent("ns", "local", "qName", loc);

        // Verify the public final fields are correctly set
        assertEquals("ns", event.namespaceURI);
        assertEquals("local", event.localName);
        assertEquals("qName", event.qName);
        assertSame(loc, event.locator);

        // Verify the accessor methods delegate to the same values
        assertEquals("ns", event.getNamespaceURI());
        assertEquals("local", event.getLocalName());
        assertEquals("qName", event.getQName());
        assertSame(loc, event.getLocator());
    }

    @Test
    public void endEventIsInstanceOfSaxEvent() {
        Locator loc = locator(3, 4);
        EndEvent event = new EndEvent("ns", "ln", "qn", loc);

        assertTrue(event instanceof SaxEvent);
        // The class hierarchy should not be broken
        assertEquals(SaxEvent.class, event.getClass().getSuperclass());
    }

    @Test
    public void multipleInstances_ShouldMaintainIndependentState() {
        Locator loc1 = locator(11, 22);
        Locator loc2 = locator(33, 44);

        EndEvent e1 = new EndEvent("ns1", "ln1", "qn1", loc1);
        EndEvent e2 = new EndEvent("ns2", "ln2", "qn2", loc2);

        assertThat(e1.toString(), is("  EndEvent(qn1)  [11,22]"));
        assertThat(e2.toString(), is("  EndEvent(qn2)  [33,44]"));
        assertNotSame(e1.getLocator(), e2.getLocator());
    }
}
