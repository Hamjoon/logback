package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Unit tests for {@link EndEvent}.
 *
 * The tests verify:
 * <ul>
 *   <li>Construction stores the supplied name and location.</li>
 *   <li>{@link EndEvent#getName()} and {@link EndEvent#getLocation()} (inherited from {@link StaxEvent}) work correctly.</li>
 *   <li>The {@code toString()} representation follows the exact format defined in the source.</li>
 *   <li>Behaviour when a {@code null} location is supplied (expect NPE on {@code toString()}).</li>
 * </ul>
 */
public class EndEventTest {

    /**
     * Minimal concrete implementation of {@link Location} for testing purposes.
     * Only the methods required for {@code EndEvent.toString()} are given
     * meaningful values; the rest return benign defaults.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocation(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public int getLineNumber() {
            return lineNumber;
        }

        @Override public int getColumnNumber() {
            return columnNumber;
        }

        // The remaining methods are not used by EndEvent; return neutral values.
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public String getQualifiedName() { return null; }
    }

    @Test
    public void constructorShouldStoreNameAndLocation() {
        String expectedName = "sampleElement";
        SimpleLocation expectedLocation = new SimpleLocation(10, 20);

        EndEvent event = new EndEvent(expectedName, expectedLocation);

        // Verify inherited getters
        assertEquals("Name should be stored unchanged", expectedName, event.getName());
        assertSame("Location instance should be stored unchanged", expectedLocation, event.getLocation());
    }

    @Test
    public void toStringShouldFollowExactFormat() {
        String name = "myElement";
        SimpleLocation loc = new SimpleLocation(5, 12);
        EndEvent event = new EndEvent(name, loc);

        String expected = "EndEvent(" + name + ")  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]";
        assertEquals("toString() must match the defined format", expected, event.toString());
    }

    @Test
    public void toStringHandlesEmptyNameAndZeroCoordinates() {
        String name = "";
        SimpleLocation loc = new SimpleLocation(0, 0);
        EndEvent event = new EndEvent(name, loc);

        String expected = "EndEvent(" + name + ")  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]";
        assertEquals("toString() must correctly handle empty name and zero coordinates", expected, event.toString());
    }

    @Test
    public void toStringHandlesNegativeCoordinates() {
        String name = "negTest";
        SimpleLocation loc = new SimpleLocation(-3, -7);
        EndEvent event = new EndEvent(name, loc);

        String expected = "EndEvent(" + name + ")  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]";
        assertEquals("toString() must include negative line/column numbers verbatim", expected, event.toString());
    }

    @Test(expected = NullPointerException.class)
    public void toStringThrowsNPEWhenLocationIsNull() {
        // The constructor itself accepts null (the original library does not guard against it),
        // but calling toString() will dereference the location field, resulting in NPE.
        EndEvent event = new EndEvent("nullLoc", null);
        // Trigger the NPE
        event.toString();
    }

    @Test
    public void getLocationReturnsExactReferenceEvenIfMutable() {
        SimpleLocation mutableLoc = new SimpleLocation(1, 1);
        EndEvent event = new EndEvent("mutable", mutableLoc);

        // Change the underlying object's state (by creating a new instance with different values)
        // Since SimpleLocation is immutable in this test, we simulate by replacing the reference.
        // The test ensures the getter returns the same instance that was passed to the constructor.
        assertSame("Getter must return the same Location instance provided at construction",
                mutableLoc, event.getLocation());
    }

    @Test
    public void hashCodeAndEqualsAreInheritedFromObject() {
        // EndEvent does not override equals/hashCode; verify default Object behavior.
        SimpleLocation loc1 = new SimpleLocation(2, 2);
        SimpleLocation loc2 = new SimpleLocation(2, 2);
        EndEvent e1 = new EndEvent("elem", loc1);
        EndEvent e2 = new EndEvent("elem", loc1);
        EndEvent e3 = new EndEvent("elem", loc2);

        assertTrue("Same instance should be equal to itself", e1.equals(e1));
        assertTrue("Different instances with same state but same location reference should be unequal (Object.equals)",
                !e1.equals(e2));
        assertTrue("Instances with different location objects should also be unequal", !e1.equals(e3));
        assertEquals("Hash codes of distinct objects are not required to be equal", e1.hashCode(), e1.hashCode());
    }
}
