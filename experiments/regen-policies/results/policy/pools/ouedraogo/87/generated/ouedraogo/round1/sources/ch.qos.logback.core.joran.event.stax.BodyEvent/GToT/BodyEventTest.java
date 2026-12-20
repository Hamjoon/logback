package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEventTest {

    /** Simple immutable implementation of {@link Location} for testing purposes. */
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
        @Override public String getXMLVersion() { return null; }
    }

    /* --------------------------------------------------------------------- */
    /*  Basic/typical use‑case tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void getText_returnsTextProvidedInConstructor() {
        Location loc = new SimpleLocation(10, 20);
        BodyEvent be = new BodyEvent("initial", loc);
        assertEquals("initial", be.getText());
    }

    @Test
    public void append_concatenatesAdditionalText() {
        Location loc = new SimpleLocation(1, 1);
        BodyEvent be = new BodyEvent("Hello", loc);
        be.append(", world!");
        assertEquals("Hello, world!", be.getText());
    }

    @Test
    public void toString_includesTextAndLocation() {
        Location loc = new SimpleLocation(5, 7);
        BodyEvent be = new BodyEvent("payload", loc);
        String expected = "BodyEvent(payload)5,7";
        assertEquals(expected, be.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case tests                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void append_withNullArgument_resultsInStringLiteralNull() {
        Location loc = new SimpleLocation(2, 3);
        BodyEvent be = new BodyEvent("start", loc);
        be.append(null);               // Java string concatenation treats null as "null"
        assertEquals("startnull", be.getText());
    }

    @Test
    public void constructor_withNullText_thenAppendWorks() {
        Location loc = new SimpleLocation(8, 9);
        BodyEvent be = new BodyEvent(null, loc);
        // getText should return null initially
        assertNull(be.getText());
        // Append after a null base turns the internal text into "null" + appended
        be.append("added");
        assertEquals("nulladded", be.getText());
    }

    @Test
    public void toString_withEmptyText_showsEmptyBetweenParentheses() {
        Location loc = new SimpleLocation(12, 34);
        BodyEvent be = new BodyEvent("", loc);
        assertEquals("BodyEvent()12,34", be.toString());
    }

    @Test
    public void toString_withNullLocation_throwsNullPointerException() {
        // The constructor accepts a null Location, but toString dereferences it.
        BodyEvent be = new BodyEvent("text", null);
        try {
            be.toString();
            fail("Expected NullPointerException because location is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void getText_afterMultipleAppends_isCorrect() {
        Location loc = new SimpleLocation(3, 3);
        BodyEvent be = new BodyEvent("A", loc);
        be.append("B");
        be.append("C");
        be.append("");
        be.append(null); // results in literal "null"
        assertEquals("ABCnull", be.getText());
    }
}
