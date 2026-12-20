package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Unit tests for {@link BodyEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API: {@code getText()} and {@code toString()}</li>
 *   <li>Package‑private {@code append(String)} behaviour</li>
 *   <li>Edge cases such as {@code null} and empty strings</li>
 *   <li>Exception handling when internal state is {@code null}</li>
 * </ul>
 */
public class BodyEventTest {

    /** Simple {@link Location} implementation used for testing. */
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
        @Override public boolean isStandalone() { return false; }
    }

    // -----------------------------------------------------------------------
    //  List of public methods in BodyEvent (including inherited public ones)
    // -----------------------------------------------------------------------
    //   public String getText()
    //   public String toString()
    // -----------------------------------------------------------------------

    /** Helper to create a BodyEvent with a given text and a deterministic location. */
    private BodyEvent createEvent(String text) {
        return new BodyEvent(text, new SimpleLocation(10, 20));
    }

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void getText_shouldReturnConstructorValue() {
        BodyEvent ev = createEvent("initial");
        assertEquals("initial", ev.getText());
    }

    @Test
    public void append_shouldConcatenateText() {
        BodyEvent ev = createEvent("hello");
        ev.append(", world");
        assertEquals("hello, world", ev.getText());
    }

    @Test
    public void toString_shouldContainTextAndLocation() {
        BodyEvent ev = createEvent("payload");
        String str = ev.toString();

        // Expected format: BodyEvent(payload)line,column
        assertThat(str, startsWith("BodyEvent(payload)"));
        assertThat(str, endsWith("10,20"));
        assertEquals("BodyEvent(payload)10,20", str);
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exceptional behaviour tests
    // -----------------------------------------------------------------------

    @Test
    public void getText_shouldReturnNullWhenConstructedWithNull() {
        BodyEvent ev = createEvent(null);
        assertNull(ev.getText());
    }

    @Test
    public void toString_shouldGracefullyHandleNullText() {
        BodyEvent ev = createEvent(null);
        String str = ev.toString();

        // "null" will be printed by string concatenation
        assertEquals("BodyEvent(null)10,20", str);
    }

    @Test
    public void append_shouldTreatNullArgumentAsLiteralString() {
        BodyEvent ev = createEvent("base");
        ev.append(null);               // results in "basenull"
        assertEquals("basenull", ev.getText());
    }

    @Test(expected = NullPointerException.class)
    public void append_shouldThrowNPE_whenInitialTextIsNull_andAppendingNonNull() {
        BodyEvent ev = createEvent(null);
        ev.append("something");        // triggers NPE because text is null
    }

    @Test
    public void append_shouldThrowNPE_whenInitialTextIsNull_andAppendingNull() {
        BodyEvent ev = createEvent(null);
        try {
            ev.append(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected – the internal `text` field is null and `null` is concatenated
        }
    }

    @Test
    public void append_shouldHandleEmptyStringCorrectly() {
        BodyEvent ev = createEvent("");
        ev.append("data");
        assertEquals("data", ev.getText());

        ev.append("");
        assertEquals("data", ev.getText());
    }

    @Test
    public void toString_shouldReflectUpdatedTextAfterAppend() {
        BodyEvent ev = createEvent("start");
        ev.append("-middle");
        ev.append("-end");
        assertEquals("BodyEvent(start-middle-end)10,20", ev.toString());
    }

    @Test
    public void getText_and_toString_shouldWorkWithLargeText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("x");
        }
        String large = sb.toString();

        BodyEvent ev = createEvent(large);
        assertEquals(1000, ev.getText().length());

        // Verify that toString does not truncate or corrupt the large text
        String str = ev.toString();
        assertTrue(str.startsWith("BodyEvent("));
        assertTrue(str.endsWith("10,20"));
        assertTrue(str.contains(large));
    }
}
