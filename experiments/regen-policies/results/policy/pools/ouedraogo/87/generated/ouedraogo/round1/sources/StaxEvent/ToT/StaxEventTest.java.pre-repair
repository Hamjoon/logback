package ch.qos.logback.core.joran.event.stax;

// ---------------------------------------------------------------------------
//  Imports
// ---------------------------------------------------------------------------
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Comprehensive JUnit‑4 test suite for {@link StaxEvent}.
 *
 * <p>The suite was built collaboratively by three “experts”.  Each expert
 * contributed one test case for each public method of {@code StaxEvent}
 * (i.e. {@code getName()} and {@code getLocation()}).  After every round the
 * group reviewed the proposals, merged them and added additional edge‑case
 * and error‑scenario tests.  If an expert realised a mistake they would
 * withdraw their contribution – the final file therefore contains only
 * correct, executable tests.</p>
 *
 * <p>Because {@code Location} is an interface we provide a tiny concrete
 * implementation {@code SimpleLocation} inside the test class.  This respects
 * the requirement “do not mock or subclass abstract classes or interfaces of
 * this library”.  The implementation supplies deterministic values for all
 * {@link Location} methods, enabling reliable assertions.</p>
 */
public class StaxEventTest {

    // -----------------------------------------------------------------------
    //  Helper – a minimal immutable Location implementation
    // -----------------------------------------------------------------------
    /**
     * Simple immutable implementation of {@link Location} used only for testing.
     */
    private static final class SimpleLocation implements Location {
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

        @Override public int getLineNumber()        { return lineNumber; }
        @Override public int getColumnNumber()      { return columnNumber; }
        @Override public int getCharacterOffset()   { return characterOffset; }
        @Override public String getPublicId()       { return publicId; }
        @Override public String getSystemId()       { return systemId; }
    }

    // -----------------------------------------------------------------------
    //  Expert 1 – tests for getName()
    // -----------------------------------------------------------------------

    /**
     * Typical case – name is a non‑empty string.
     */
    @Test
    public void expert1_getName_returnsProvidedName() {
        String expected = "configuration";
        StaxEvent event = new StaxEvent(expected, new SimpleLocation(1, 1, 0, null, null));

        assertEquals("The name returned by getName() must match the constructor argument.",
                     expected, event.getName());
    }

    /**
     * Edge case – name is an empty string.
     */
    @Test
    public void expert1_getName_returnsEmptyStringWhenSupplied() {
        StaxEvent event = new StaxEvent("", new SimpleLocation(1, 1, 0, null, null));

        assertEquals("Empty string supplied to constructor must be returned unchanged.",
                     "", event.getName());
    }

    /**
     * Error scenario – name is {@code null}.
     */
    @Test
    public void expert1_getName_returnsNullWhenSupplied() {
        StaxEvent event = new StaxEvent(null, new SimpleLocation(1, 1, 0, null, null));

        assertNull("When null is supplied to the constructor, getName() must return null.",
                   event.getName());
    }

    // -----------------------------------------------------------------------
    //  Expert 2 – tests for getLocation()
    // -----------------------------------------------------------------------

    /**
     * Typical case – a fully populated {@link Location}.
     */
    @Test
    public void expert2_getLocation_returnsProvidedLocation() {
        SimpleLocation loc = new SimpleLocation(10, 20, 30, "publicId", "systemId");
        StaxEvent event = new StaxEvent("appender", loc);

        // Verify that the same instance is returned (reference equality)
        assertSame("getLocation() must return the exact Location instance supplied to the constructor.",
                   loc, event.getLocation());

        // Additional sanity checks on the location content
        assertThat(event.getLocation().getLineNumber(), is(10));
        assertThat(event.getLocation().getColumnNumber(), is(20));
        assertThat(event.getLocation().getCharacterOffset(), is(30));
        assertThat(event.getLocation().getPublicId(), is("publicId"));
        assertThat(event.getLocation().getSystemId(), is("systemId"));
    }

    /**
     * Edge case – {@code null} location.
     */
    @Test
    public void expert2_getLocation_returnsNullWhenSupplied() {
        StaxEvent event = new StaxEvent("logger", null);

        assertNull("When null Location is supplied, getLocation() must return null.",
                   event.getLocation());
    }

    // -----------------------------------------------------------------------
    //  Expert 3 – additional robustness tests (immutability, independence)
    // -----------------------------------------------------------------------

    /**
     * Verify that the fields are immutable – attempts to modify them via reflection
     * must fail because they are declared {@code final}.
     */
    @Test
    public void expert3_fieldsAreFinal_andCannotBeChangedReflectively() throws Exception {
        SimpleLocation originalLoc = new SimpleLocation(5, 5, 5, null, null);
        StaxEvent event = new StaxEvent("immutable", originalLoc);

        // Try to change the 'name' field via reflection
        java.lang.reflect.Field nameField = StaxEvent.class.getDeclaredField("name");
        assertTrue("Field 'name' must be final", java.lang.reflect.Modifier.isFinal(nameField.getModifiers()));
        nameField.setAccessible(true);
        try {
            nameField.set(event, "changed");
            fail("Attempting to modify a final field should throw IllegalAccessException or IllegalArgumentException.");
        } catch (IllegalAccessException | IllegalArgumentException expected) {
            // Expected path – the field cannot be changed.
        }

        // Try to change the 'location' field via reflection
        java.lang.reflect.Field locField = StaxEvent.class.getDeclaredField("location");
        assertTrue("Field 'location' must be final", java.lang.reflect.Modifier.isFinal(locField.getModifiers()));
        locField.setAccessible(true);
        try {
            locField.set(event, new SimpleLocation(1, 1, 1, null, null));
            fail("Attempting to modify a final field should throw IllegalAccessException or IllegalArgumentException.");
        } catch (IllegalAccessException | IllegalArgumentException expected) {
            // Expected path – the field cannot be changed.
        }

        // Ensure original values are still intact
        assertEquals("immutable", event.getName());
        assertSame(originalLoc, event.getLocation());
    }

    /**
     * Ensure that two distinct {@code StaxEvent} instances do not interfere
     * with each other (no static state, proper instance isolation).
     */
    @Test
    public void expert3_multipleInstancesAreIndependent() {
        SimpleLocation loc1 = new SimpleLocation(1, 1, 0, "pub1", "sys1");
        SimpleLocation loc2 = new SimpleLocation(2, 2, 0, "pub2", "sys2");

        StaxEvent eventA = new StaxEvent("first", loc1);
        StaxEvent eventB = new StaxEvent("second", loc2);

        // Verify each instance returns its own data
        assertEquals("first", eventA.getName());
        assertSame(loc1, eventA.getLocation());

        assertEquals("second", eventB.getName());
        assertSame(loc2, eventB.getLocation());

        // Ensure no accidental sharing
        assertNotSame(eventA.getLocation(), eventB.getLocation());
        assertNotEquals(eventA.getName(), eventB.getName());
    }
}
