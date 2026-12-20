package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.xml.stream.Location;

/**
 * Unit tests for {@link StaxEvent}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Retrieval of the element name (including {@code null} handling)</li>
 *   <li>Retrieval of the {@link Location} instance (including {@code null} handling)</li>
 *   <li>Verification that the {@link Location} object returned is the exact instance supplied</li>
 *   <li>Verification that the values inside a custom {@link Location} implementation are preserved</li>
 * </ul>
 */
public class StaxEventTest {

    /**
     * Minimal concrete implementation of {@link Location} used for testing.
     * All methods simply return the values supplied via the constructor.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;
        private final long characterOffset;
        private final String publicId;
        private final String systemId;

        SimpleLocation(int lineNumber, int columnNumber, long characterOffset,
                       String publicId, String systemId) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.characterOffset = characterOffset;
            this.publicId = publicId;
            this.systemId = systemId;
        }

        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public long getCharacterOffset() { return characterOffset; }
        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
    }

    @Test
    public void testGetNameReturnsProvidedValue() {
        String expectedName = "sampleElement";
        StaxEvent event = new StaxEvent(expectedName,
                new SimpleLocation(1, 2, 3L, "publicId", "systemId"));
        assertEquals("getName() should return the name supplied to the constructor",
                expectedName, event.getName());
    }

    @Test
    public void testGetNameReturnsNullWhenConstructedWithNull() {
        StaxEvent event = new StaxEvent(null,
                new SimpleLocation(0, 0, 0L, null, null));
        assertNull("getName() should return null when the name supplied is null",
                event.getName());
    }

    @Test
    public void testGetLocationReturnsProvidedInstance() {
        SimpleLocation location = new SimpleLocation(10, 20, 30L, "pubId", "sysId");
        StaxEvent event = new StaxEvent("elem", location);
        assertSame("getLocation() should return the exact Location instance supplied to the constructor",
                location, event.getLocation());
    }

    @Test
    public void testGetLocationReturnsNullWhenConstructedWithNull() {
        StaxEvent event = new StaxEvent("elem", null);
        assertNull("getLocation() should return null when the location supplied is null",
                event.getLocation());
    }

    @Test
    public void testLocationPropertiesArePreserved() {
        SimpleLocation location = new SimpleLocation(5, 6, 7L, "publicId", "systemId");
        StaxEvent event = new StaxEvent("elem", location);
        Location retrieved = event.getLocation();

        assertEquals(5, retrieved.getLineNumber());
        assertEquals(6, retrieved.getColumnNumber());
        assertEquals(7L, retrieved.getCharacterOffset());
        assertEquals("publicId", retrieved.getPublicId());
        assertEquals("systemId", retrieved.getSystemId());
    }
}
