package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;

public class StaxEventTest {

    /**
     * Simple concrete implementation of {@link Location} used only for testing.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;
        private final int characterOffset;
        private final String publicId;
        private final String systemId;
        private final String xmlVersion;

        SimpleLocation(int lineNumber, int columnNumber, int characterOffset,
                       String publicId, String systemId, String xmlVersion) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.characterOffset = characterOffset;
            this.publicId = publicId;
            this.systemId = systemId;
            this.xmlVersion = xmlVersion;
        }

        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return characterOffset; }
        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
        @Override public String getXMLVersion() { return xmlVersion; }
    }

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetNameReturnsProvidedName() {
        String expectedName = "sampleEvent";
        StaxEvent event = new StaxEvent(expectedName, new SimpleLocation(1, 1, 0, null, null, null));
        assertEquals("getName() should return the name supplied to the constructor",
                expectedName, event.getName());
    }

    @Test
    public void testGetLocationReturnsProvidedLocation() {
        SimpleLocation expectedLocation = new SimpleLocation(10, 20, 30,
                "publicId", "systemId", "1.0");
        StaxEvent event = new StaxEvent("event", expectedLocation);
        assertSame("getLocation() should return the exact Location instance supplied",
                expectedLocation, event.getLocation());
    }

    // -------------------------------------------------------------------------
    // Edge‑case tests (null handling, empty strings, etc.)
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorAcceptsNullName() {
        SimpleLocation loc = new SimpleLocation(0, 0, 0, null, null, null);
        StaxEvent event = new StaxEvent(null, loc);
        assertNull("Name should be null when null is passed to the constructor", event.getName());
        assertSame("Location should still be the instance supplied", loc, event.getLocation());
    }

    @Test
    public void testConstructorAcceptsNullLocation() {
        String name = "onlyName";
        StaxEvent event = new StaxEvent(name, null);
        assertEquals("Name should be preserved even when location is null", name, event.getName());
        assertNull("Location should be null when null is passed to the constructor", event.getLocation());
    }

    @Test
    public void testConstructorAcceptsBothNull() {
        StaxEvent event = new StaxEvent(null, null);
        assertNull("Name should be null", event.getName());
        assertNull("Location should be null", event.getLocation());
    }

    @Test
    public void testEmptyStringName() {
        String empty = "";
        SimpleLocation loc = new SimpleLocation(5, 5, 5, null, null, null);
        StaxEvent event = new StaxEvent(empty, loc);
        assertEquals("Empty string name should be returned unchanged", empty, event.getName());
        assertSame(loc, event.getLocation());
    }

    @Test
    public void testLocationFieldsArePreserved() {
        SimpleLocation loc = new SimpleLocation(42, 24, 100,
                "publicIdValue", "systemIdValue", "1.1");
        StaxEvent event = new StaxEvent("testEvent", loc);
        Location returned = event.getLocation();

        assertEquals(42, returned.getLineNumber());
        assertEquals(24, returned.getColumnNumber());
        assertEquals(100, returned.getCharacterOffset());
        assertEquals("publicIdValue", returned.getPublicId());
        assertEquals("systemIdValue", returned.getSystemId());
        assertEquals("1.1", returned.getXMLVersion());
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void testImmutabilityOfReturnedName() {
        String name = new String("immutableTest"); // ensure a distinct String instance
        StaxEvent event = new StaxEvent(name, null);
        assertSame("Returned name reference should be the same as supplied (String is immutable)",
                name, event.getName());
    }

    @Test
    public void testImmutabilityOfReturnedLocationReference() {
        SimpleLocation loc = new SimpleLocation(1, 2, 3, "pub", "sys", "1.0");
        StaxEvent event = new StaxEvent("event", loc);
        assertSame("Returned location reference should be the same instance supplied",
                loc, event.getLocation());
    }
}
