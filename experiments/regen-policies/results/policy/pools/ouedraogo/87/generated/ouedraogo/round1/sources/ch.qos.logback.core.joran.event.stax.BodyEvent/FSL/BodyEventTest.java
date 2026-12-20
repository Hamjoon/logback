package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import javax.xml.stream.Location;

/**
 * Unit tests for {@link BodyEvent}.
 * The tests cover construction, getters, mutation via {@code append},
 * and the {@code toString} representation which incorporates the
 * underlying {@link Location}.
 */
public class BodyEventTest {

    /**
     * Minimal concrete implementation of {@link Location} used for testing.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocation(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public int getLineNumber() { return lineNumber; }

        @Override public int getColumnNumber() { return columnNumber; }

        // The remaining methods are not needed for the current tests.
        @Override public int getCharacterOffset() { return -1; }

        @Override public String getPublicId() { return null; }

        @Override public String getSystemId() { return null; }

        @Override public String getStreamName() { return null; }

        @Override public boolean isStartDocument() { return false; }

        @Override public boolean isEndDocument() { return false; }
    }

    @Test
    public void testGetText_initialValue() {
        Location loc = new SimpleLocation(1, 1);
        BodyEvent ev = new BodyEvent("initial", loc);
        assertEquals("initial", ev.getText());
    }

    @Test
    public void testAppend_nonNullString() {
        Location loc = new SimpleLocation(2, 3);
        BodyEvent ev = new BodyEvent("a", loc);
        ev.append("bc");
        assertEquals("abc", ev.getText());
    }

    @Test
    public void testAppend_nullStringResultsInLiteralNull() {
        Location loc = new SimpleLocation(3, 4);
        BodyEvent ev = new BodyEvent("a", loc);
        ev.append(null);
        // Java's string concatenation turns null into the literal "null"
        assertEquals("anull", ev.getText());
    }

    @Test
    public void testToString_formatMatchesSpecification() {
        Location loc = new SimpleLocation(10, 20);
        BodyEvent ev = new BodyEvent("data", loc);
        String expected = "BodyEvent(data)10,20";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void testToString_reflectsAppendedText() {
        Location loc = new SimpleLocation(5, 7);
        BodyEvent ev = new BodyEvent("x", loc);
        ev.append("y");
        String expected = "BodyEvent(xy)5,7";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void testConstructor_withNullText() {
        Location loc = new SimpleLocation(8, 9);
        BodyEvent ev = new BodyEvent(null, loc);
        assertNull(ev.getText());

        // toString should display the literal "null" for the text part
        String expected = "BodyEvent(null)8,9";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void testInheritedStaxEvent_nameIsNull() {
        Location loc = new SimpleLocation(12, 34);
        BodyEvent ev = new BodyEvent("anything", loc);
        // The BodyEvent constructor passes null as the name to the super class.
        assertNull(ev.getName());
    }

    @Test
    public void testLocationReturnedByGetLocation_isSameInstance() {
        SimpleLocation loc = new SimpleLocation(15, 25);
        BodyEvent ev = new BodyEvent("text", loc);
        assertSame(loc, ev.getLocation());
    }

    @Test
    public void testMultipleAppendsAccumulateCorrectly() {
        Location loc = new SimpleLocation(1, 2);
        BodyEvent ev = new BodyEvent("", loc);
        ev.append("first");
        ev.append("second");
        ev.append("third");
        assertEquals("firstsecondthird", ev.getText());
        assertEquals("BodyEvent(firstsecondthird)1,2", ev.toString());
    }

    @Test
    public void testAppendEmptyStringDoesNotChangeText() {
        Location loc = new SimpleLocation(6, 6);
        BodyEvent ev = new BodyEvent("stable", loc);
        ev.append("");
        assertEquals("stable", ev.getText());
    }
}
