package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link EndEvent}.
 * <p>
 * The tests verify:
 * <ul>
 *   <li>Constructor correctly stores the name and {@link Location}.</li>
 *   <li>{@link EndEvent#toString()} produces the expected format for various inputs.</li>
 *   <li>Behaviour when the name is {@code null} and when line/column numbers are zero.</li>
 * </ul>
 */
public class EndEventTest {

    /**
     * Simple {@link Location} implementation used by the tests.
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

        // The remaining methods are not needed for the tests; return sensible defaults.
        @Override public int getCharacterOffset() { return -1; }

        @Override public String getPublicId() { return null; }

        @Override public String getSystemId() { return null; }
    }

    @Test
    public void constructorStoresNameAndLocation() {
        Location loc = new SimpleLocation(10, 20);
        EndEvent event = new EndEvent("myElement", loc);

        assertEquals("myElement", event.getName());
        assertSame("Location instance should be the same as supplied", loc, event.getLocation());
    }

    @Test
    public void toStringFormatsCorrectly() {
        Location loc = new SimpleLocation(15, 30);
        EndEvent event = new EndEvent("testTag", loc);

        String expected = "EndEvent(testTag)  [15,30]";
        assertEquals("toString should match the expected format", expected, event.toString());
    }

    @Test
    public void toStringHandlesNullName() {
        Location loc = new SimpleLocation(1, 2);
        EndEvent event = new EndEvent(null, loc);

        String expected = "EndEvent(null)  [1,2]";
        assertEquals("toString must represent a null name as the string \"null\"", expected, event.toString());
    }

    @Test
    public void toStringHandlesZeroLineAndColumn() {
        Location loc = new SimpleLocation(0, 0);
        EndEvent event = new EndEvent("zeroCoords", loc);

        String expected = "EndEvent(zeroCoords)  [0,0]";
        assertEquals("toString should correctly display zero line/column numbers", expected, event.toString());
    }

    @Test
    public void multipleEventsIndependence() {
        Location loc1 = new SimpleLocation(5, 8);
        Location loc2 = new SimpleLocation(12, 3);
        EndEvent e1 = new EndEvent("first", loc1);
        EndEvent e2 = new EndEvent("second", loc2);

        assertEquals("EndEvent(first)  [5,8]", e1.toString());
        assertEquals("EndEvent(second)  [12,3]", e2.toString());

        // Ensure that changing the reference after construction does not affect the events.
        // (SimpleLocation is immutable, but this also checks that the objects are stored, not recomputed.)
        assertSame(loc1, e1.getLocation());
        assertSame(loc2, e2.getLocation());
    }

    @Test(expected = NullPointerException.class)
    public void toStringThrowsWhenLocationIsNull() {
        // StaxEvent does not guard against a null location; invoking toString should NPE.
        EndEvent event = new EndEvent("noLocation", null);
        // The following call is expected to throw NPE because the implementation accesses location.getLineNumber()
        event.toString();
    }
}
