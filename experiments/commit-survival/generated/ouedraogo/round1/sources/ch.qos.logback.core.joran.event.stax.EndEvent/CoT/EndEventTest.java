package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Unit tests for {@link EndEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>public constructor and inherited getters</li>
 *   <li>the {@code toString()} representation</li>
 *   <li>edge‑cases such as empty name and {@code null} location</li>
 * </ul>
 */
public class EndEventTest {

    /**
     * Simple immutable {@link Location} implementation used for testing.
     */
    private static final class SimpleLocation implements Location {
        private final int line;
        private final int column;
        private final long charOffset;
        private final String publicId;
        private final String systemId;

        SimpleLocation(int line, int column) {
            this(line, column, -1, null, null);
        }

        SimpleLocation(int line, int column, long charOffset, String publicId, String systemId) {
            this.line = line;
            this.column = column;
            this.charOffset = charOffset;
            this.publicId = publicId;
            this.systemId = systemId;
        }

        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public long getCharacterOffset() { return charOffset; }
        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
    }

    /*** 1. List of public methods ***/
    // Constructor: EndEvent(String name, Location location)
    // Inherited from StaxEvent:
    //   String getName()
    //   Location getLocation()
    // Overridden:
    //   String toString()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testConstructorAndGetters() {
        String name = "testElement";
        Location loc = new SimpleLocation(10, 20);
        EndEvent event = new EndEvent(name, loc);

        assertEquals("getName() should return the name supplied to the constructor", name, event.getName());
        assertSame("getLocation() should return the same Location instance supplied to the constructor", loc, event.getLocation());
    }

    @Test
    public void testToStringFormat() {
        String name = "myTag";
        Location loc = new SimpleLocation(5, 15);
        EndEvent event = new EndEvent(name, loc);

        String str = event.toString();
        // Expected format: EndEvent(name)  [line,column]
        String expectedPrefix = "EndEvent(" + name + ")  [";
        assertThat(str, startsWith(expectedPrefix));
        assertThat(str, endsWith("," + loc.getColumnNumber() + "]"));
        // Verify the numbers inside the brackets are exactly the line and column numbers
        String inside = str.substring(str.indexOf('[') + 1, str.indexOf(']'));
        assertEquals("Line and column should be correctly placed", loc.getLineNumber() + "," + loc.getColumnNumber(), inside);
    }

    /*** 3. Edge‑case and exception tests ***/

    @Test
    public void testToStringWithEmptyName() {
        String emptyName = "";
        Location loc = new SimpleLocation(1, 1);
        EndEvent event = new EndEvent(emptyName, loc);

        String str = event.toString();
        assertTrue("String representation should contain empty name between parentheses",
                str.matches("^EndEvent\\(\\)  \\[\\d+,\\d+\\]$"));
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullLocationThrowsNPE() {
        String name = "nullLoc";
        // Pass null location – the constructor accepts it (no explicit check in StaxEvent),
        // but toString() dereferences it, causing NPE.
        EndEvent event = new EndEvent(name, null);
        // Trigger toString which should throw NPE
        event.toString();
    }

    @Test
    public void testNegativeLineAndColumnNumbers() {
        String name = "negativeCoords";
        // Some XML parsers may return negative numbers for unknown positions.
        Location loc = new SimpleLocation(-1, -5);
        EndEvent event = new EndEvent(name, loc);

        String str = event.toString();
        // Verify that the negative numbers are rendered as‑is.
        assertThat(str, containsString("[" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]"));
    }

    @Test
    public void testLargeLineAndColumnNumbers() {
        String name = "bigNumbers";
        Location loc = new SimpleLocation(Integer.MAX_VALUE, Integer.MAX_VALUE);
        EndEvent event = new EndEvent(name, loc);

        String str = event.toString();
        assertThat(str, containsString("[" + Integer.MAX_VALUE + "," + Integer.MAX_VALUE + "]"));
    }
}
