package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BodyEventTest {

    /** Simple concrete implementation of {@link Location} for testing purposes. */
    private static class SimpleLocation implements Location {
        private final int line;
        private final int column;

        SimpleLocation(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public int getLineNumber() { return line; }

        @Override public int getColumnNumber() { return column; }

        // The remaining methods are not used by BodyEvent; return harmless defaults.
        @Override public int getCharacterOffset() { return -1; }

        @Override public String getPublicId() { return null; }

        @Override public String getSystemId() { return null; }

        @Override public String getXmlVersion() { return null; }
    }

    /** Helper to create a BodyEvent with a predictable location. */
    private BodyEvent createEvent(String text, int line, int column) {
        Location loc = new SimpleLocation(line, column);
        return new BodyEvent(text, loc);
    }

    @Test
    public void getText_returnsInitialText() {
        BodyEvent ev = createEvent("initial", 10, 20);
        assertEquals("initial", ev.getText());
    }

    @Test
    public void append_concatenatesAdditionalText() {
        BodyEvent ev = createEvent("Hello", 1, 1);
        ev.append(", World");
        assertEquals("Hello, World", ev.getText());
    }

    @Test
    public void append_withNullArgument_resultsInStringLiteralNull() {
        BodyEvent ev = createEvent("foo", 2, 2);
        ev.append(null);
        // Java string concatenation turns a null operand into the literal "null"
        assertEquals("foonull", ev.getText());
    }

    @Test
    public void constructor_allowsNullInitialText() {
        BodyEvent ev = createEvent(null, 3, 3);
        assertNull(ev.getText());

        // after appending, the null becomes the string "null"
        ev.append("bar");
        assertEquals("nullbar", ev.getText());
    }

    @Test
    public void toString_includesTextAndLocationInfo() {
        BodyEvent ev = createEvent("sample", 42, 7);
        String expected = "BodyEvent(sample)42,7";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void toString_handlesNullTextGracefully() {
        BodyEvent ev = createEvent(null, 5, 9);
        // When text is null, String concatenation yields the literal "null"
        String expected = "BodyEvent(null)5,9";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void getLocation_returnsSameInstanceProvidedToConstructor() {
        SimpleLocation loc = new SimpleLocation(11, 22);
        BodyEvent ev = new BodyEvent("x", loc);
        assertSame(loc, ev.getLocation());
    }

    @Test
    public void getName_isInheritedFromStaxEvent_andIsNullInBodyEvent() {
        BodyEvent ev = createEvent("anything", 0, 0);
        // BodyEvent's constructor passes null as the name to super()
        assertNull(ev.getName());
    }

    @Test
    public void multipleAppends_buildCorrectString() {
        BodyEvent ev = createEvent("A", 1, 1);
        ev.append("B");
        ev.append("C");
        ev.append("D");
        assertEquals("ABCD", ev.getText());
        assertThat(ev.toString(), containsString("ABCD"));
    }
}
