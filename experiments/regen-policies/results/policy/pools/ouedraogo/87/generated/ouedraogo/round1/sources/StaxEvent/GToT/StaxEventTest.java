package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;

public class StaxEventTest {

    /**
     * Simple {@link Location} implementation used for testing.
     */
    private static class DummyLocation implements Location {
        private final int line;
        private final int column;
        private final long charOffset;
        private final String publicId;
        private final String systemId;

        DummyLocation(int line, int column, long charOffset, String publicId, String systemId) {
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

    /*** 1. Basic functionality tests ***/

    @Test
    public void getName_ShouldReturnNameProvidedToConstructor() {
        String expectedName = "testElement";
        StaxEvent event = new StaxEvent(expectedName, null);
        assertEquals("getName() should return the name passed to the constructor", expectedName, event.getName());
    }

    @Test
    public void getLocation_ShouldReturnLocationProvidedToConstructor() {
        Location loc = new DummyLocation(10, 20, 30L, "publicId", "systemId");
        StaxEvent event = new StaxEvent("anyName", loc);
        assertSame("getLocation() should return the exact Location instance passed to the constructor", loc, event.getLocation());
    }

    /*** 2. Edge‑case tests ***/

    @Test
    public void constructor_ShouldAcceptNullName() {
        StaxEvent event = new StaxEvent(null, null);
        assertNull("getName() should return null when null was supplied to the constructor", event.getName());
    }

    @Test
    public void constructor_ShouldAcceptNullLocation() {
        StaxEvent event = new StaxEvent("nameOnly", null);
        assertNull("getLocation() should return null when null was supplied to the constructor", event.getLocation());
    }

    @Test
    public void getName_ShouldHandleEmptyString() {
        StaxEvent event = new StaxEvent("", null);
        assertEquals("Empty string name should be returned unchanged", "", event.getName());
    }

    @Test
    public void getLocation_ShouldPreserveAllLocationProperties() {
        DummyLocation expected = new DummyLocation(-1, -5, -100L, null, null);
        StaxEvent event = new StaxEvent("elem", expected);
        Location actual = event.getLocation();

        assertEquals("Line number should be preserved", expected.getLineNumber(), actual.getLineNumber());
        assertEquals("Column number should be preserved", expected.getColumnNumber(), actual.getColumnNumber());
        assertEquals("Character offset should be preserved", expected.getCharacterOffset(), actual.getCharacterOffset());
        assertEquals("Public ID should be preserved", expected.getPublicId(), actual.getPublicId());
        assertEquals("System ID should be preserved", expected.getSystemId(), actual.getSystemId());
    }

    /*** 3. Immutability verification ***/

    @Test
    public void fields_ShouldBeFinalAndImmutable() {
        String name = "immutableTest";
        DummyLocation loc = new DummyLocation(1, 2, 3L, "pub", "sys");
        StaxEvent event = new StaxEvent(name, loc);

        // The only way to check immutability here is to ensure getters always return the original references.
        assertSame(name, event.getName());
        assertSame(loc, event.getLocation());
    }
}
