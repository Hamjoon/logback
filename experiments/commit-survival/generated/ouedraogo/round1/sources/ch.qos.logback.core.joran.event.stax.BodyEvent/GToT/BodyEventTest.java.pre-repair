package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link BodyEvent}.
 *
 * The suite covers:
 * 1. Normal behaviour of all public methods.
 * 2. Edge‑case handling (null text, null appended text, null location).
 * 3. Exception scenarios (calling {@code toString()} when the internal {@code Location}
 *    is {@code null}).
 *
 * The tests are placed in the same package as the class under test so that
 * package‑private constructors and methods can be accessed without reflection.
 */
public class BodyEventTest {

    /** Helper to create a mock {@link Location} with configurable line/column numbers. */
    private static Location mockLocation(final int line, final int column) {
        Location loc = Mockito.mock(Location.class);
        Mockito.when(loc.getLineNumber()).thenReturn(line);
        Mockito.when(loc.getColumnNumber()).thenReturn(column);
        // The other methods are not used by BodyEvent; return defaults.
        Mockito.when(loc.getCharacterOffset()).thenReturn(-1);
        Mockito.when(loc.getPublicId()).thenReturn(null);
        Mockito.when(loc.getSystemId()).thenReturn(null);
        return loc;
    }

    // -------------------------------------------------------------------------
    // 1. Tests for normal behaviour
    // -------------------------------------------------------------------------

    @Test
    public void getText_returnsInitialText() {
        Location loc = mockLocation(10, 20);
        BodyEvent ev = new BodyEvent("initial", loc);
        assertEquals("initial", ev.getText());
    }

    @Test
    public void append_concatenatesTextCorrectly() {
        Location loc = mockLocation(1, 1);
        BodyEvent ev = new BodyEvent("Hello", loc);
        ev.append(", World");
        assertEquals("Hello, World", ev.getText());
    }

    @Test
    public void toString_includesTextAndLocation() {
        Location loc = mockLocation(42, 7);
        BodyEvent ev = new BodyEvent("payload", loc);
        String str = ev.toString();
        // Expected format: BodyEvent(payload)42,7
        assertThat(str, is("BodyEvent(payload)42,7"));
    }

    // -------------------------------------------------------------------------
    // 2. Edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void constructor_allowsNullText() {
        Location loc = mockLocation(5, 5);
        BodyEvent ev = new BodyEvent(null, loc);
        assertNull(ev.getText());
    }

    @Test
    public void append_withNullArgumentAddsStringLiteralNull() {
        Location loc = mockLocation(2, 2);
        BodyEvent ev = new BodyEvent("start", loc);
        ev.append(null); // text becomes "startnull"
        assertEquals("startnull", ev.getText());
    }

    @Test
    public void append_onEventWithNullInitialTextCreatesStringLiteralNull() {
        Location loc = mockLocation(3, 3);
        BodyEvent ev = new BodyEvent(null, loc);
        ev.append("xyz");
        // null + "xyz" results in "nullxyz"
        assertEquals("nullxyz", ev.getText());
    }

    @Test
    public void toString_handlesNullTextGracefully() {
        Location loc = mockLocation(8, 9);
        BodyEvent ev = new BodyEvent(null, loc);
        String str = ev.toString();
        // "null" is the string representation of a null reference in concatenation
        assertThat(str, is("BodyEvent(null)8,9"));
    }

    // -------------------------------------------------------------------------
    // 3. Exception scenario tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void toString_throwsNPE_whenLocationIsNull() {
        // Pass a null Location; StaxEvent stores it and BodyEvent.toString()
        // will dereference it, causing NPE.
        BodyEvent ev = new BodyEvent("any", null);
        ev.toString(); // should throw NPE
    }

    // -------------------------------------------------------------------------
    // 4. Additional sanity checks (optional but useful)
    // -------------------------------------------------------------------------

    @Test
    public void getLocation_returnsSameInstanceProvidedToConstructor() {
        Location loc = mockLocation(11, 22);
        BodyEvent ev = new BodyEvent("test", loc);
        assertSame(loc, ev.getLocation());
    }

    @Test
    public void getName_isInheritedAndReturnsNullWhenNotSet() {
        // The parent class StaxEvent stores a name that is passed as null by BodyEvent.
        Location loc = mockLocation(0, 0);
        BodyEvent ev = new BodyEvent("x", loc);
        assertNull(ev.getName());
    }
}
