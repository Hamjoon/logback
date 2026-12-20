package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;

/**
 * Unit tests for {@link BodyEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with various text values (including {@code null}).</li>
 *   <li>Correct trimming behaviour of {@link BodyEvent#getText()}.</li>
 *   <li>Appending text via {@link BodyEvent#append(String)}.</li>
 *   <li>String representation produced by {@link BodyEvent#toString()}.</li>
 * </ul>
 */
public class BodyEventTest {

    /**
     * Simple {@link Locator} implementation that allows us to control
     * line and column numbers for the tests.
     */
    private static class TestLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        TestLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getXMLVersion() { return null; }
    }

    /** Helper to create a BodyEvent with a deterministic locator. */
    private BodyEvent createEvent(String text, int line, int column) {
        Locator locator = new TestLocator(line, column);
        // BodyEvent constructor is package‑private, so we can call it from the same package.
        return new BodyEvent(text, locator);
    }

    @Test
    public void getText_TrimsBothLeadingAndTrailingSpaces() {
        BodyEvent ev = createEvent("   leading and trailing   ", 1, 1);
        // According to implementation, trim() removes both leading and trailing whitespace.
        assertEquals("leading and trailing", ev.getText());
    }

    @Test
    public void getText_ReturnsNullWhenTextIsNull() {
        BodyEvent ev = createEvent(null, 1, 1);
        assertNull(ev.getText());
    }

    @Test
    public void append_AppendsStringAndPreservesTrimming() {
        BodyEvent ev = createEvent("Hello", 5, 10);
        ev.append(" World "); // note the trailing space
        // getText() trims, so trailing space should disappear.
        assertEquals("Hello World", ev.getText());
    }

    @Test
    public void append_OnNullText_ProducesLiteralNullPrefix() {
        // When the internal text field is null, Java string concatenation yields the literal "null".
        BodyEvent ev = createEvent(null, 2, 2);
        ev.append("abc");
        // The internal value becomes "nullabc". trim() does not change it.
        assertEquals("nullabc", ev.getText());
    }

    @Test
    public void toString_IncludesTrimmedTextAndLocatorInfo() {
        BodyEvent ev = createEvent("  some text  ", 12, 34);
        String expected = "BodyEvent(some text)12,34";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void toString_HandlesNullTextGracefully() {
        BodyEvent ev = createEvent(null, 7, 8);
        // getText() returns null, string concatenation yields the word "null".
        String expected = "BodyEvent(null)7,8";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void multipleAppends_AccumulateCorrectly() {
        BodyEvent ev = createEvent("Start", 3, 3);
        ev.append(" +");
        ev.append(" middle");
        ev.append(" + End   "); // trailing spaces
        // After all appends, the trimmed result should be:
        assertEquals("Start + middle + End", ev.getText());
        // Verify toString reflects the final trimmed text.
        assertEquals("BodyEvent(Start + middle + End)3,3", ev.toString());
    }
}
