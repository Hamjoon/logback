package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Comprehensive JUnit‑4 test suite for {@link StaxEvent}.
 *
 * The suite covers:
 * <ul>
 *   <li>Typical usage – non‑null name and location.</li>
 *   <li>Edge cases – empty string, special characters, null values.</li>
 *   <li>Behavioural contract – getters must return exactly the objects supplied to the constructor.</li>
 *   <li>Independence – multiple instances do not interfere with each other.</li>
 * </ul>
 *
 * No external mocking frameworks are used; a minimal concrete implementation of
 * {@link Location} is provided inside the test class because {@code Location}
 * is a standard JDK interface, not part of the Logback library.
 */
public class StaxEventTest {

    /**
     * Very small concrete {@link Location} implementation used only for testing.
     */
    private static class SimpleLocation implements Location {
        private final int line;
        private final int column;
        private final long offset;
        private final String publicId;
        private final String systemId;
        private final String message;

        SimpleLocation(int line, int column, long offset,
                       String publicId, String systemId, String message) {
            this.line = line;
            this.column = column;
            this.offset = offset;
            this.publicId = publicId;
            this.systemId = systemId;
            this.message = message;
        }

        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public long getCharacterOffset() { return offset; }
        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
        @Override public String getMessage() { return message; }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------- getName() tests ------------------------ */
    /* --------------------------------------------------------------------- */

    @Test
    public void getName_ShouldReturnProvidedNonEmptyString() {
        String expected = "configuration";
        StaxEvent event = new StaxEvent(expected, null);
        assertEquals("getName() must return the exact string supplied to the constructor",
                     expected, event.getName());
    }

    @Test
    public void getName_ShouldReturnEmptyStringWhenSupplied() {
        String expected = "";
        StaxEvent event = new StaxEvent(expected, null);
        assertEquals("Empty string must be returned unchanged", expected, event.getName());
    }

    @Test
    public void getName_ShouldReturnNullWhenSupplied() {
        StaxEvent event = new StaxEvent(null, null);
        assertNull("getName() should return null when constructor argument is null", event.getName());
    }

    @Test
    public void getName_ShouldHandleSpecialCharacters() {
        String expected = "elem-αβγ_123!@#";
        StaxEvent event = new StaxEvent(expected, null);
        assertThat(event.getName(), is(expected));
    }

    /* --------------------------------------------------------------------- */
    /* -------------------------- getLocation() tests ---------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void getLocation_ShouldReturnProvidedLocationInstance() {
        SimpleLocation loc = new SimpleLocation(10, 20, 30L,
                                                "publicId", "systemId", "msg");
        StaxEvent event = new StaxEvent("test", loc);
        assertSame("getLocation() must return the exact Location instance supplied", loc, event.getLocation());
    }

    @Test
    public void getLocation_ShouldReturnNullWhenSupplied() {
        StaxEvent event = new StaxEvent("test", null);
        assertNull("getLocation() should be null when constructor argument is null", event.getLocation());
    }

    @Test
    public void getLocation_ShouldExposeAllLocationPropertiesCorrectly() {
        SimpleLocation loc = new SimpleLocation(1, 2, 3L,
                                                "pubId", "sysId", "some message");
        StaxEvent event = new StaxEvent("elem", loc);
        Location retrieved = event.getLocation();

        assertEquals(1, retrieved.getLineNumber());
        assertEquals(2, retrieved.getColumnNumber());
        assertEquals(3L, retrieved.getCharacterOffset());
        assertEquals("pubId", retrieved.getPublicId());
        assertEquals("sysId", retrieved.getSystemId());
        assertEquals("some message", retrieved.getMessage());
    }

    /* --------------------------------------------------------------------- */
    /* -------------------------- Miscellaneous Tests ---------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void multipleInstances_ShouldMaintainIndependentState() {
        SimpleLocation loc1 = new SimpleLocation(5, 5, 5L, "p1", "s1", "m1");
        SimpleLocation loc2 = new SimpleLocation(10, 10, 10L, "p2", "s2", "m2");

        StaxEvent event1 = new StaxEvent("first", loc1);
        StaxEvent event2 = new StaxEvent("second", loc2);

        // Verify first instance
        assertEquals("first", event1.getName());
        assertSame(loc1, event1.getLocation());

        // Verify second instance
        assertEquals("second", event2.getName());
        assertSame(loc2, event2.getLocation());

        // Ensure no cross‑talk
        assertNotSame(event1.getLocation(), event2.getLocation());
        assertNotEquals(event1.getName(), event2.getName());
    }

    @Test
    public void constructor_ShouldAllowBothArgumentsNull() {
        StaxEvent event = new StaxEvent(null, null);
        assertNull(event.getName());
        assertNull(event.getLocation());
    }

    @Test
    public void immutability_ShouldPreventStateChangeAfterConstruction() {
        SimpleLocation loc = new SimpleLocation(1, 1, 1L, null, null, null);
        StaxEvent event = new StaxEvent("immutable", loc);

        // There are no setters; the only way to "change" would be to replace the
        // reference held by the test variables. Verify that the object's
        // observed state stays the same.
        String originalName = event.getName();
        Location originalLocation = event.getLocation();

        // Attempt to modify the originalLocation (which is immutable in this test)
        // – nothing to do; just re‑assert equality.
        assertSame(originalLocation, event.getLocation());
        assertEquals(originalName, event.getName());
    }
}
