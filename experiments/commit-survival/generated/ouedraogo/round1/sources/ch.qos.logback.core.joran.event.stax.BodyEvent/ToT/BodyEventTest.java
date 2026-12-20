package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BodyEventTest {

    /** Simple immutable Location implementation for testing purposes. */
    private static class SimpleLocation implements Location {
        private final int line;
        private final int column;

        SimpleLocation(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public String getEncoding() { return null; }
        @Override public boolean isStandalone() { return false; }
        @Override public int getVersion() { return 0; }
    }

    /** Helper to create a BodyEvent with deterministic location. */
    private BodyEvent createBodyEvent(String text, int line, int column) {
        Location loc = new SimpleLocation(line, column);
        return new BodyEvent(text, loc);
    }

    /* ---------------------------------------------------------------------- */
    /*  Test getText() – basic and edge cases                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getText_returnsInitialText() {
        BodyEvent ev = createBodyEvent("initial", 10, 20);
        assertEquals("initial", ev.getText());
    }

    @Test
    public void getText_returnsNullWhenConstructedWithNull() {
        BodyEvent ev = createBodyEvent(null, 1, 1);
        assertNull(ev.getText());
    }

    /* ---------------------------------------------------------------------- */
    /*  Test append(String) – normal, null argument and null initial text     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void append_concatenatesTextCorrectly() {
        BodyEvent ev = createBodyEvent("Hello", 5, 5);
        ev.append(", World");
        assertEquals("Hello, World", ev.getText());
    }

    @Test
    public void append_withNullArgumentAppendsStringLiteralNull() {
        BodyEvent ev = createBodyEvent("foo", 2, 3);
        ev.append(null);
        // In Java, "foo" + null yields "foonull"
        assertEquals("foonull", ev.getText());
    }

    @Test
    public void append_onEventWithNullInitialTextCreatesStringStartingWithNull() {
        BodyEvent ev = createBodyEvent(null, 7, 8);
        ev.append("bar");
        // null + "bar" => "nullbar"
        assertEquals("nullbar", ev.getText());
    }

    /* ---------------------------------------------------------------------- */
    /*  Test toString() – format, inclusion of location and handling of null    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toString_includesTextAndLocation() {
        BodyEvent ev = createBodyEvent("sample", 12, 34);
        String str = ev.toString();
        // Expected pattern: BodyEvent(sample)12,34
        assertThat(str, matchesPattern("BodyEvent\\(sample\\)12,34"));
    }

    @Test
    public void toString_handlesNullTextGracefully() {
        BodyEvent ev = createBodyEvent(null, 1, 2);
        String str = ev.toString();
        // null is turned into string "null"
        assertThat(str, matchesPattern("BodyEvent\\(null\\)1,2"));
    }

    @Test
    public void toString_reflectsUpdatedTextAfterAppend() {
        BodyEvent ev = createBodyEvent("a", 3, 4);
        ev.append("bc");
        String str = ev.toString();
        assertEquals("BodyEvent(abc)3,4", str);
    }

    /* ---------------------------------------------------------------------- */
    /*  Test interaction with StaxEvent methods (inherited)                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getLocation_returnsProvidedLocationInstance() {
        SimpleLocation loc = new SimpleLocation(99, 88);
        BodyEvent ev = new BodyEvent("x", loc);
        assertSame(loc, ev.getLocation());
    }

    @Test
    public void getName_returnsNullBecause BodyEvent passes null to super() constructor() {
        BodyEvent ev = createBodyEvent("y", 5, 5);
        assertNull(ev.getName());
    }
}
