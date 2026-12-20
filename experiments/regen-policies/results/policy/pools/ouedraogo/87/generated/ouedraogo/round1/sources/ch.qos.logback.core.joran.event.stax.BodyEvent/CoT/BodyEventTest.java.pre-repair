package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link BodyEvent}.
 */
public class BodyEventTest {

    /**
     * Helper method to create a mock {@link Location} with the given line and column numbers.
     */
    private Location mockLocation(int line, int column) {
        Location loc = Mockito.mock(Location.class);
        Mockito.when(loc.getLineNumber()).thenReturn(line);
        Mockito.when(loc.getColumnNumber()).thenReturn(column);
        return loc;
    }

    // ------------------------------------------------------------------------
    // Public method signatures extracted from BodyEvent
    // ------------------------------------------------------------------------
    // public String getText()
    // public String toString()

    // ------------------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testGetText_ReturnsInitialText() {
        Location loc = mockLocation(10, 20);
        BodyEvent be = new BodyEvent("initial", loc);
        assertEquals("initial", be.getText());
    }

    @Test
    public void testAppend_AppendsTextCorrectly() {
        Location loc = mockLocation(1, 1);
        BodyEvent be = new BodyEvent("hello", loc);
        be.append(" world");
        assertEquals("hello world", be.getText());
    }

    @Test
    public void testToString_FormatsCorrectly() {
        Location loc = mockLocation(5, 15);
        BodyEvent be = new BodyEvent("sample", loc);
        String expected = "BodyEvent(sample)5,15";
        assertEquals(expected, be.toString());
    }

    // ------------------------------------------------------------------------
    // Edge case and exception handling tests
    // ------------------------------------------------------------------------

    @Test
    public void testConstructor_AllowsNullText() {
        Location loc = mockLocation(2, 3);
        BodyEvent be = new BodyEvent(null, loc);
        assertNull(be.getText());
    }

    @Test
    public void testAppend_WithNullArgument_AppendsLiteralNull() {
        Location loc = mockLocation(7, 8);
        BodyEvent be = new BodyEvent("start", loc);
        be.append(null);
        // In Java, "string" + null results in the literal "null"
        assertEquals("startnull", be.getText());
    }

    @Test
    public void testAppend_WhenInitialTextIsNull_AppendsCorrectly() {
        Location loc = mockLocation(9, 10);
        BodyEvent be = new BodyEvent(null, loc);
        be.append("after");
        // null + "after" => "nullafter"
        assertEquals("nullafter", be.getText());
    }

    @Test
    public void testToString_WithNullText_IncludesLiteralNull() {
        Location loc = mockLocation(3, 4);
        BodyEvent be = new BodyEvent(null, loc);
        String expected = "BodyEvent(null)3,4";
        assertEquals(expected, be.toString());
    }

    @Test
    public void testToString_WithEmptyText() {
        Location loc = mockLocation(11, 22);
        BodyEvent be = new BodyEvent("", loc);
        String expected = "BodyEvent()11,22";
        assertEquals(expected, be.toString());
    }

    @Test
    public void testLocationLineAndColumnNumbers_AreReflectedInToString() {
        Location loc = mockLocation(123, 456);
        BodyEvent be = new BodyEvent("data", loc);
        assertThat(be.toString(), containsString("123,456"));
    }

    @Test
    public void testMultipleAppends_AccumulateCorrectly() {
        Location loc = mockLocation(0, 0);
        BodyEvent be = new BodyEvent("a", loc);
        be.append("b");
        be.append("c");
        be.append("");
        be.append(null);
        // Expected: "a" + "b" + "c" + "" + "null" = "abcnull"
        assertEquals("abcnull", be.getText());
    }
}
