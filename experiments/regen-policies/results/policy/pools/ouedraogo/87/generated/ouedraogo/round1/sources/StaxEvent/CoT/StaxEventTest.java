package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link StaxEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic functionality of the public getters.</li>
 *   <li>Edge‑case handling when {@code null} or empty values are supplied.</li>
 *   <li>Reference equality of the supplied {@link Location} instance.</li>
 * </ul>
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

        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return characterOffset; }
        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
        @Override public String getLocationURI() { return null; }
    }

    // ----------------------------------------------------------------------
    // Basic getter tests
    // ----------------------------------------------------------------------

    @Test
    public void getName_ShouldReturnProvidedName() {
        String expectedName = "testElement";
        Location location = new SimpleLocation(1, 2, 3, "publicId", "systemId");
        StaxEvent event = new StaxEvent(expectedName, location);

        assertEquals("The name returned by getName() must match the constructor argument",
                     expectedName, event.getName());
    }

    @Test
    public void getLocation_ShouldReturnProvidedLocationInstance() {
        String name = "someName";
        SimpleLocation expectedLocation = new SimpleLocation(10, 20, 30, "pub", "sys");
        StaxEvent event = new StaxEvent(name, expectedLocation);

        // Verify reference equality – the same instance should be returned.
        assertSame("The location returned by getLocation() must be the same instance passed to the constructor",
                   expectedLocation, event.getLocation());
    }

    // ----------------------------------------------------------------------
    // Edge‑case tests (null and empty values)
    // ----------------------------------------------------------------------

    @Test
    public void getName_ShouldAllowNullName() {
        Location location = new SimpleLocation(0, 0, 0, null, null);
        StaxEvent event = new StaxEvent(null, location);

        assertNull("When null is supplied as the name, getName() should return null", event.getName());
    }

    @Test
    public void getName_ShouldReturnEmptyStringWhenSupplied() {
        String emptyName = "";
        Location location = new SimpleLocation(0, 0, 0, null, null);
        StaxEvent event = new StaxEvent(emptyName, location);

        assertEquals("Empty string name should be returned unchanged", emptyName, event.getName());
    }

    @Test
    public void getLocation_ShouldAllowNullLocation() {
        String name = "nameOnly";
        StaxEvent event = new StaxEvent(name, null);

        assertNull("When null is supplied as the location, getLocation() should return null", event.getLocation());
    }

    @Test
    public void getLocation_ShouldPreserveLocationData() {
        String name = "element";
        SimpleLocation location = new SimpleLocation(42, 7, 1234, "pubId", "sysId");
        StaxEvent event = new StaxEvent(name, location);

        Location returned = event.getLocation();
        assertNotNull("Location must not be null", returned);
        assertThat(returned.getLineNumber(), Matchers.is(42));
        assertThat(returned.getColumnNumber(), Matchers.is(7));
        assertThat(returned.getCharacterOffset(), Matchers.is(1234));
        assertThat(returned.getPublicId(), Matchers.is("pubId"));
        assertThat(returned.getSystemId(), Matchers.is("sysId"));
    }

    // ----------------------------------------------------------------------
    // Defensive tests – ensuring no unexpected exceptions are thrown
    // ----------------------------------------------------------------------

    @Test
    public void constructor_ShouldNotThrowWhenBothArgumentsAreNull() {
        // The class does not perform validation, so this should succeed.
        new StaxEvent(null, null);
        // No assertion needed – the test will fail if an exception propagates.
    }

    @Test
    public void constructor_ShouldNotThrowWhenNameIsEmptyAndLocationIsNull() {
        new StaxEvent("", null);
        // No assertion needed – the test will fail if an exception propagates.
    }
}
