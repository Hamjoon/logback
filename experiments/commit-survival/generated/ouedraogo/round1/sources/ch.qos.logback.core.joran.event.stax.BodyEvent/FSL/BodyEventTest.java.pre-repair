package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link BodyEvent}.
 * These tests cover:
 * <ul>
 *   <li>Constructor initialisation and {@link BodyEvent#getText()}.</li>
 *   <li>Appending text via {@link BodyEvent#append(String)} including null and empty strings.</li>
 *   <li>The {@link BodyEvent#toString()} representation, ensuring line/column numbers are correctly incorporated.</li>
 *   <li>Behaviour when the initial text is {@code null}.</li>
 * </ul>
 */
public class BodyEventTest {

    /**
     * Helper method to create a mock {@link Location} with the supplied line/column numbers.
     */
    private Location mockLocation(int line, int column) {
        Location loc = Mockito.mock(Location.class);
        Mockito.when(loc.getLineNumber()).thenReturn(line);
        Mockito.when(loc.getColumnNumber()).thenReturn(column);
        return loc;
    }

    @Test
    public void getText_returnsInitialText() {
        Location loc = mockLocation(10, 20);
        BodyEvent ev = new BodyEvent("initial", loc);
        assertEquals("initial", ev.getText());
    }

    @Test
    public void getText_returnsNullWhenConstructedWithNull() {
        Location loc = mockLocation(1, 1);
        BodyEvent ev = new BodyEvent(null, loc);
        assertNull(ev.getText());
    }

    @Test
    public void append_concatenatesNonEmptyString() {
        Location loc = mockLocation(2, 3);
        BodyEvent ev = new BodyEvent("a", loc);
        ev.append("bc");
        assertEquals("abc", ev.getText());
    }

    @Test
    public void append_withEmptyStringLeavesTextUnchanged() {
        Location loc = mockLocation(4, 5);
        BodyEvent ev = new BodyEvent("test", loc);
        ev.append("");
        assertEquals("test", ev.getText());
    }

    @Test
    public void append_withNullAppendsLiteralNullString() {
        // According to Java's string concatenation rules, null becomes the literal "null".
        Location loc = mockLocation(6, 7);
        BodyEvent ev = new BodyEvent("prefix", loc);
        ev.append(null);
        assertEquals("prefixnull", ev.getText());
    }

    @Test
    public void append_multipleCallsAccumulateCorrectly() {
        Location loc = mockLocation(8, 9);
        BodyEvent ev = new BodyEvent("1", loc);
        ev.append("2");
        ev.append("3");
        ev.append("");
        ev.append(null); // adds "null"
        assertEquals("123null", ev.getText());
    }

    @Test
    public void toString_includesTextAndLocation() {
        Location loc = mockLocation(5, 7);
        BodyEvent ev = new BodyEvent("sample", loc);
        String expected = "BodyEvent(sample)5,7";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void toString_handlesNullTextGracefully() {
        Location loc = mockLocation(12, 34);
        BodyEvent ev = new BodyEvent(null, loc);
        String expected = "BodyEvent(null)12,34";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void toString_reflectsUpdatedTextAfterAppend() {
        Location loc = mockLocation(15, 25);
        BodyEvent ev = new BodyEvent("base", loc);
        ev.append("-extra");
        String expected = "BodyEvent(base-extra)15,25";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void getLocation_isInheritedFromStaxEvent() {
        Location loc = mockLocation(99, 1);
        BodyEvent ev = new BodyEvent("x", loc);
        // The inherited getLocation() should return the same mock we passed.
        assertSame(loc, ev.getLocation());
    }

    @Test
    public void getName_isInheritedAndIsNullBecauseConstructorPassedNull() {
        Location loc = mockLocation(3, 3);
        BodyEvent ev = new BodyEvent("y", loc);
        // The super constructor receives null for the name argument.
        assertNull(ev.getName());
    }

    @Test
    public void append_preservesLocationReference() {
        Location loc = mockLocation(20, 30);
        BodyEvent ev = new BodyEvent("start", loc);
        ev.append("end");
        // Ensure that location is still the same instance after mutation.
        assertSame(loc, ev.getLocation());
    }

    @Test
    public void toString_matchesPatternUsingHamcrest() {
        Location loc = mockLocation(42, 24);
        BodyEvent ev = new BodyEvent("data", loc);
        // Verify the string follows the expected pattern.
        assertThat(ev.toString(), matchesPattern("^BodyEvent\\(data\\)42,24$"));
    }
}
