package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.xml.stream.Location;

/**
 * Unit tests for {@link StaxEvent}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Correct retrieval of the {@code name} supplied at construction, including {@code null} and empty values.</li>
 *   <li>Correct retrieval of the {@code Location} object supplied at construction.</li>
 *   <li>Verification that the {@code Location} implementation returns the values it was created with.</li>
 * </ul>
 * No external libraries are used other than JUnit; a tiny concrete {@link Location} implementation is provided
 * inside the test class because {@code Location} is an interface.
 * </p>
 */
public class StaxEventTest {

    /**
     * Simple concrete implementation of {@link Location} used for testing.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;
        private final int characterOffset;
        private final String publicId;
        private final String systemId;

        SimpleLocation(int lineNumber, int columnNumber, int characterOffset,
                       String publicId, String systemId) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.characterOffset = characterOffset;
            this.publicId = publicId;
            this.systemId = systemId;
        }

        @Override
        public int getLineNumber() {
            return lineNumber;
        }

        @Override
        public int getColumnNumber() {
            return columnNumber;
        }

        @Override
        public int getCharacterOffset() {
            return characterOffset;
        }

        @Override
        public String getPublicId() {
            return publicId;
        }

        @Override
        public String getSystemId() {
            return systemId;
        }

        @Override
        public String toString() {
            return "SimpleLocation{" +
                    "lineNumber=" + lineNumber +
                    ", columnNumber=" + columnNumber +
                    ", characterOffset=" + characterOffset +
                    ", publicId='" + publicId + '\'' +
                    ", systemId='" + systemId + '\'' +
                    '}';
        }
    }

    @Test
    public void testGetNameReturnsExactStringProvided() {
        String expectedName = "myTestElement";
        StaxEvent event = new StaxEvent(expectedName, new SimpleLocation(1, 1, 0, null, null));
        assertEquals("The name returned by getName() should match the constructor argument", expectedName, event.getName());
    }

    @Test
    public void testGetNameWithEmptyString() {
        StaxEvent event = new StaxEvent("", new SimpleLocation(10, 20, 30, "pub", "sys"));
        assertEquals("Empty string name should be returned unchanged", "", event.getName());
    }

    @Test
    public void testGetNameWithNull() {
        StaxEvent event = new StaxEvent(null, new SimpleLocation(5, 5, 5, null, null));
        assertNull("When null is passed as name, getName() should return null", event.getName());
    }

    @Test
    public void testGetLocationReturnsSameInstance() {
        SimpleLocation location = new SimpleLocation(42, 7, 1234, "publicId", "systemId");
        StaxEvent event = new StaxEvent("element", location);
        assertSame("getLocation() should return the exact Location instance supplied to the constructor", location, event.getLocation());
    }

    @Test
    public void testLocationValuesArePreserved() {
        int line = 100;
        int column = 20;
        int offset = 555;
        String publicId = "public-id";
        String systemId = "system-id";

        SimpleLocation location = new SimpleLocation(line, column, offset, publicId, systemId);
        StaxEvent event = new StaxEvent("someName", location);
        Location returnedLocation = event.getLocation();

        assertEquals("Line number should be preserved", line, returnedLocation.getLineNumber());
        assertEquals("Column number should be preserved", column, returnedLocation.getColumnNumber());
        assertEquals("Character offset should be preserved", offset, returnedLocation.getCharacterOffset());
        assertEquals("Public ID should be preserved", publicId, returnedLocation.getPublicId());
        assertEquals("System ID should be preserved", systemId, returnedLocation.getSystemId());
    }

    @Test
    public void testMultipleEventsIndependent() {
        SimpleLocation loc1 = new SimpleLocation(1, 1, 0, null, null);
        SimpleLocation loc2 = new SimpleLocation(2, 2, 0, null, null);

        StaxEvent event1 = new StaxEvent("first", loc1);
        StaxEvent event2 = new StaxEvent("second", loc2);

        assertEquals("first", event1.getName());
        assertEquals("second", event2.getName());

        assertSame(loc1, event1.getLocation());
        assertSame(loc2, event2.getLocation());
        assertNotSame(event1.getLocation(), event2.getLocation());
    }
}
