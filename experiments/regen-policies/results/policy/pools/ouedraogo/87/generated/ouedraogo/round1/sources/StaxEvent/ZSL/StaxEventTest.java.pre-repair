package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.MalformedURLException;
import javax.xml.stream.Location;

/**
 * Unit tests for {@link StaxEvent}.
 *
 * The tests focus on the behaviour of the public accessor methods and
 * verify that the constructor correctly stores the supplied arguments.
 *
 * The {@link Location} interface is part of the JDK (javax.xml.stream) and
 * does not have a public concrete implementation that is convenient to use.
 * For the purpose of these tests we provide a simple private implementation
 * that returns deterministic values.
 */
public class StaxEventTest {

    /**
     * Minimal concrete implementation of {@link Location} used only for testing.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;
        private final int characterOffset;
        private final String publicId;
        private final String systemId;
        private final URL url;

        SimpleLocation(int lineNumber, int columnNumber, int characterOffset,
                       String publicId, String systemId, String urlString) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.characterOffset = characterOffset;
            this.publicId = publicId;
            this.systemId = systemId;
            URL tmp = null;
            if (urlString != null) {
                try {
                    tmp = new URL(urlString);
                } catch (MalformedURLException e) {
                    // For test purposes, we treat malformed URLs as null.
                    tmp = null;
                }
            }
            this.url = tmp;
        }

        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return characterOffset; }
        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
        @Override public URL getURL() { return url; }
    }

    /**
     * Verify that the constructor correctly stores the name and location,
     * and that the getter methods return the exact same objects.
     */
    @Test
    public void testConstructorAndGetters() {
        String expectedName = "elementName";
        SimpleLocation expectedLocation = new SimpleLocation(
                10, 20, 30, "publicId", "systemId", "http://example.com");

        // StaxEvent's constructor is package‑private, therefore this test resides
        // in the same package and can invoke it directly.
        StaxEvent event = new StaxEvent(expectedName, expectedLocation);

        assertEquals("The name returned by getName() must match the constructor argument",
                expectedName, event.getName());

        assertSame("The Location returned by getLocation() must be the same instance passed to the constructor",
                expectedLocation, event.getLocation());
    }

    /**
     * Ensure that passing {@code null} for name and location does not cause
     * unexpected exceptions and that the getters return {@code null}.
     */
    @Test
    public void testNullArguments() {
        StaxEvent event = new StaxEvent(null, null);
        assertNull("getName() should return null when constructed with null name", event.getName());
        assertNull("getLocation() should return null when constructed with null location", event.getLocation());
    }

    /**
     * Verify that two distinct {@link StaxEvent} instances with identical
     * data are independent objects (no shared mutable state).
     */
    @Test
    public void testDistinctInstances() {
        SimpleLocation loc1 = new SimpleLocation(1, 2, 3, "pub1", "sys1", null);
        SimpleLocation loc2 = new SimpleLocation(1, 2, 3, "pub1", "sys1", null);

        StaxEvent eventA = new StaxEvent("sameName", loc1);
        StaxEvent eventB = new StaxEvent("sameName", loc2);

        // They should not be the same instance
        assertNotSame("Two StaxEvent objects must be different instances", eventA, eventB);

        // Their internal state (name) is equal, but the Location objects are different instances
        assertEquals(eventA.getName(), eventB.getName());
        assertNotSame("Location objects should be different instances even if their content is equal",
                eventA.getLocation(), eventB.getLocation());
    }

    /**
     * Confirm that the {@link Location} information is preserved and can be
     * retrieved through the StaxEvent accessor.
     */
    @Test
    public void testLocationDataPreserved() {
        SimpleLocation location = new SimpleLocation(
                42, 7, 12345, "publicIdValue", "systemIdValue", "https://test.org/resource");

        StaxEvent event = new StaxEvent("testElement", location);

        Location retrieved = event.getLocation();
        assertNotNull("Location should not be null", retrieved);
        assertEquals(42, retrieved.getLineNumber());
        assertEquals(7, retrieved.getColumnNumber());
        assertEquals(12345, retrieved.getCharacterOffset());
        assertEquals("publicIdValue", retrieved.getPublicId());
        assertEquals("systemIdValue", retrieved.getSystemId());
        assertEquals("https://test.org/resource", retrieved.getURL().toString());
    }

    /**
     * Ensure that an empty string for the name is handled correctly.
     */
    @Test
    public void testEmptyName() {
        SimpleLocation location = new SimpleLocation(0, 0, 0, null, null, null);
        StaxEvent event = new StaxEvent("", location);
        assertEquals("Empty name should be returned unchanged", "", event.getName());
    }
}
