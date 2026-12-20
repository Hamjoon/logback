package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class BodyEventTest {

    /** Simple concrete implementation of {@link Locator} for testing purposes. */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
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

    @Test
    public void testGetTextTrimsBothLeadingAndTrailingSpaces() {
        Locator loc = new SimpleLocator(1, 1);
        BodyEvent ev = new BodyEvent("   hello world   ", loc);
        assertEquals("hello world", ev.getText());
    }

    @Test
    public void testGetTextReturnsSameWhenNoSpaces() {
        Locator loc = new SimpleLocator(2, 2);
        BodyEvent ev = new BodyEvent("foobar", loc);
        assertEquals("foobar", ev.getText());
    }

    @Test
    public void testGetTextWithNullText() {
        Locator loc = new SimpleLocator(3, 3);
        BodyEvent ev = new BodyEvent(null, loc);
        assertNull(ev.getText());
    }

    @Test
    public void testAppendConcatenatesCorrectly() {
        Locator loc = new SimpleLocator(4, 4);
        BodyEvent ev = new BodyEvent("abc", loc);
        ev.append("def");
        assertEquals("abcdef", ev.getText());

        ev.append("   ghi   ");
        // The appended part is not trimmed until getText() is called,
        // which trims the whole string.
        assertEquals("abcdef   ghi   ".trim(), ev.getText());
    }

    @Test
    public void testAppendNullStringResultsInLiteralNull() {
        Locator loc = new SimpleLocator(5, 5);
        BodyEvent ev = new BodyEvent("start", loc);
        ev.append(null);
        // Java string concatenation with null yields the string "null"
        assertEquals("startnull", ev.getText());
    }

    @Test
    public void testToStringUsesTrimmedTextAndLocatorInfo() {
        Locator loc = new SimpleLocator(10, 20);
        BodyEvent ev = new BodyEvent("   spaced text   ", loc);
        String expected = "BodyEvent(spaced text)10,20";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void testToStringWhenTextIsNull() {
        Locator loc = new SimpleLocator(7, 8);
        BodyEvent ev = new BodyEvent(null, loc);
        String expected = "BodyEvent(null)7,8";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void testMultipleAppendsAndTrimBehaviour() {
        Locator loc = new SimpleLocator(9, 9);
        BodyEvent ev = new BodyEvent("  a", loc);
        ev.append("b  ");
        ev.append("   c");
        // The internal text now is "  ab  \n   c" (no newline, just concatenated)
        // getText() should trim leading/trailing spaces from the whole string.
        assertEquals("ab  \n   c".trim(), ev.getText());
    }
}
