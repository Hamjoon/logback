package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;

import static org.junit.Assert.*;

public class StaxEventTest {

    /**
     * Extracted public methods from {@link StaxEvent}:
     * <ul>
     *   <li>String getName()</li>
     *   <li>Location getLocation()</li>
     * </ul>
     */

    /**
     * Basic test for {@link StaxEvent#getName()} – verifies that the name supplied
     * to the constructor is returned unchanged.
     */
    @Test
    public void testGetName_ReturnsSuppliedName() {
        String expectedName = "testElement";
        StaxEvent event = new StaxEvent(expectedName, null);
        assertEquals("The name returned by getName() should match the constructor argument.", expectedName, event.getName());
    }

    /**
     * Edge‑case test for {@link StaxEvent#getName()} – the constructor is allowed
     * to receive a {@code null} name. The getter should simply return {@code null}
     * without throwing an exception.
     */
    @Test
    public void testGetName_WithNullName() {
        StaxEvent event = new StaxEvent(null, null);
        assertNull("getName() should return null when the name supplied to the constructor is null.", event.getName());
    }

    /**
     * Basic test for {@link StaxEvent#getLocation()} – verifies that a non‑null
     * {@link Location} instance supplied to the constructor is returned unchanged.
     * Since {@code Location} is an interface and we are not allowed to mock or
     * subclass library types, we use a simple anonymous implementation that
     * returns constant values. This satisfies the “real object” requirement
     * without involving external libraries.
     */
    @Test
    public void testGetLocation_ReturnsSuppliedLocation() {
        Location dummyLocation = new Location() {
            @Override public int getLineNumber() { return 42; }
            @Override public int getColumnNumber() { return 7; }
            @Override public int getCharacterOffset() { return -1; }
            @Override public String getPublicId() { return "publicId"; }
            @Override public String getSystemId() { return "systemId"; }
        };
        StaxEvent event = new StaxEvent("anyName", dummyLocation);
        assertSame("The location returned by getLocation() should be the same instance passed to the constructor.", dummyLocation, event.getLocation());
    }

    /**
     * Edge‑case test for {@link StaxEvent#getLocation()} – the constructor can be
     * called with a {@code null} location. The getter should return {@code null}
     * and must not throw any exception.
     */
    @Test
    public void testGetLocation_WithNullLocation() {
        StaxEvent event = new StaxEvent("anyName", null);
        assertNull("getLocation() should return null when the location supplied to the constructor is null.", event.getLocation());
    }

    /**
     * Combined test that checks both getters together, ensuring that the object
     * retains the exact pair of values supplied at construction time.
     */
    @Test
    public void testConstructorAndGetters_Combined() {
        String name = "combinedTest";
        Location location = new Location() {
            @Override public int getLineNumber() { return 1; }
            @Override public int getColumnNumber() { return 2; }
            @Override public int getCharacterOffset() { return 3; }
            @Override public String getPublicId() { return "pubId"; }
            @Override public String getSystemId() { return "sysId"; }
        };
        StaxEvent event = new StaxEvent(name, location);
        assertEquals(name, event.getName());
        assertSame(location, event.getLocation());
    }

    /**
     * No exception‑throwing behavior is defined in {@link StaxEvent}; however,
     * attempting to create an instance with both arguments {@code null} is a
     * valid use‑case. This test confirms that such construction does not
     * result in a {@link NullPointerException} and that getters return {@code null}
     * for both fields.
     */
    @Test
    public void testConstructor_WithBothNullArguments() {
        StaxEvent event = new StaxEvent(null, null);
        assertNull(event.getName());
        assertNull(event.getLocation());
    }
}
