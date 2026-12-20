package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test suite for {@link EndEvent}.
 */
public class EndEventTest {

    /**
     * Simple concrete implementation of {@link Location} used for testing.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;
        private final int characterOffset;
        private final int streamNumber;
        private final String systemId;
        private final String publicId;
        private final String name;

        SimpleLocation(int lineNumber, int columnNumber) {
            this(lineNumber, columnNumber, -1, -1, null, null, null);
        }

        SimpleLocation(int lineNumber, int columnNumber,
                       int characterOffset, int streamNumber,
                       String systemId, String publicId, String name) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.characterOffset = characterOffset;
            this.streamNumber = streamNumber;
            this.systemId = systemId;
            this.publicId = publicId;
            this.name = name;
        }

        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return characterOffset; }
        @Override public int getStreamNumber() { return streamNumber; }
        @Override public String getSystemId() { return systemId; }
        @Override public String getPublicId() { return publicId; }
        @Override public String getLocationName() { return name; }
    }

    // -------------------------------------------------------------------------
    //  List of public methods (including inherited)
    // -------------------------------------------------------------------------
    // 1. EndEvent(String name, Location location)          // constructor
    // 2. String toString()                                 // overrides Object
    // 3. String getName()                                  // inherited from StaxEvent
    // 4. Location getLocation()                            // inherited from StaxEvent

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorAndGetters_normalValues() {
        String expectedName = "sampleElement";
        SimpleLocation loc = new SimpleLocation(10, 20);
        EndEvent event = new EndEvent(expectedName, loc);

        assertEquals("Name should be stored correctly", expectedName, event.getName());
        assertSame("Location instance should be stored unchanged", loc, event.getLocation());
    }

    @Test
    public void testToString_normalValues() {
        String name = "myElement";
        SimpleLocation loc = new SimpleLocation(5, 15);
        EndEvent event = new EndEvent(name, loc);

        String expected = "EndEvent(" + name + ")  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]";
        assertEquals("toString should format according to specification", expected, event.toString());
    }

    @Test
    public void testToString_emptyName() {
        String name = "";
        SimpleLocation loc = new SimpleLocation(1, 1);
        EndEvent event = new EndEvent(name, loc);

        String expected = "EndEvent(" + name + ")  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]";
        assertEquals("toString should handle empty element name", expected, event.toString());
    }

    @Test
    public void testToString_nullName() {
        String name = null;
        SimpleLocation loc = new SimpleLocation(2, 3);
        EndEvent event = new EndEvent(name, loc);

        // The string concatenation with null yields the literal "null"
        String expected = "EndEvent(" + name + ")  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]";
        assertEquals("toString should gracefully handle null name", expected, event.toString());
    }

    // -------------------------------------------------------------------------
    //  Edge case / exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToString_nullLocation_throwsNPE() {
        // Passing null location is allowed by the constructor (no explicit check),
        // but toString dereferences it, leading to NPE.
        EndEvent event = new EndEvent("elem", null);
        // This call should trigger the NPE
        event.toString();
    }

    @Test
    public void testLocationWithNegativeLineAndColumn() {
        // Some XML parsers may report negative numbers for unknown positions.
        SimpleLocation loc = new SimpleLocation(-1, -1);
        EndEvent event = new EndEvent("negPos", loc);

        String expected = "EndEvent(negPos)  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]";
        assertEquals("toString should correctly display negative line/column numbers", expected, event.toString());
    }

    @Test
    public void testGetNameAfterConstructionWithNull() {
        EndEvent event = new EndEvent(null, new SimpleLocation(0, 0));
        assertNull("getName should return null when constructed with null name", event.getName());
    }

    @Test
    public void testGetLocationAfterConstructionWithNullLocation() {
        EndEvent event = new EndEvent("elem", null);
        assertNull("getLocation should return null when constructed with null location", event.getLocation());
    }
}
