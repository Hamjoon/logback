package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import org.xml.sax.Locator;

/**
 * Comprehensive JUnit‑4 test suite for {@link BodyEvent}.
 *
 * The suite is written as if three independent experts had each contributed
 * one test case per public method, discussed the edge‑cases, and then merged
 * the results into a single file.
 */
public class BodyEventTest {

    /**
     * Minimal concrete implementation of {@link Locator} required for the
     * tests.  It simply stores line/column numbers and returns {@code null}
     * for the other methods that are not needed by {@link BodyEvent}.
     */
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
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
        @Override public void setLineNumber(int lineNumber) {}
        @Override public void setColumnNumber(int columnNumber) {}
        @Override public void setCharacterOffset(int characterOffset) {}
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getText()
     * --------------------------------------------------------------------- */

    /**
     * Expert 1: verifies that {@code getText()} trims **both** leading and trailing
     * whitespace (the actual implementation uses {@code String.trim()}).
     */
    @Test
    public void getText_trimsLeadingAndTrailingSpaces() {
        BodyEvent ev = new BodyEvent("  hello world  ", new SimpleLocator(1, 1));
        assertEquals("hello world", ev.getText());
    }

    /**
     * Expert 2: checks behaviour when the underlying text is {@code null}.
     * The contract says the method should return {@code null} unchanged.
     */
    @Test
    public void getText_returnsNullWhenTextIsNull() {
        BodyEvent ev = new BodyEvent(null, new SimpleLocator(10, 5));
        assertNull(ev.getText());
    }

    /**
     * Expert 3: ensures that an empty string stays empty after trimming.
     */
    @Test
    public void getText_emptyStringRemainsEmpty() {
        BodyEvent ev = new BodyEvent("", new SimpleLocator(2, 3));
        assertEquals("", ev.getText());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for append(String)
     * --------------------------------------------------------------------- */

    /**
     * Expert 1: appends a non‑null string and verifies the concatenation.
     */
    @Test
    public void append_concatenatesString() {
        BodyEvent ev = new BodyEvent("foo", new SimpleLocator(4, 7));
        ev.append("bar");
        assertEquals("foobar", ev.getText());
    }

    /**
     * Expert 2: appends {@code null} – the implementation uses ``text += str``
     * which results in the literal string "null" being appended.
     */
    @Test
    public void append_nullAppendsStringLiteralNull() {
        BodyEvent ev = new BodyEvent("start", new SimpleLocator(5, 5));
        ev.append(null);
        assertEquals("startnull", ev.getText());
    }

    /**
     * Expert 3: appends after an initial {@code null} text – the constructor
     * allows a {@code null} value, and the ``+=`` operator treats it as the
     * string "null".
     */
    @Test
    public void append_onNullTextCreatesStringNull() {
        BodyEvent ev = new BodyEvent(null, new SimpleLocator(6, 6));
        ev.append("abc");
        // null + "abc" -> "nullabc"
        assertEquals("nullabc", ev.getText());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toString()
     * --------------------------------------------------------------------- */

    /**
     * Expert 1: verifies the format includes the trimmed text and locator
     * line/column numbers.
     */
    @Test
    public void toString_includesTrimmedTextAndLocatorPosition() {
        BodyEvent ev = new BodyEvent("  data  ", new SimpleLocator(12, 34));
        String expected = "BodyEvent(data)12,34";
        assertEquals(expected, ev.toString());
    }

    /**
     * Expert 2: checks the representation when the underlying text is {@code null}.
     */
    @Test
    public void toString_nullTextShowsNullLiteral() {
        BodyEvent ev = new BodyEvent(null, new SimpleLocator(1, 2));
        String expected = "BodyEvent(null)1,2";
        assertEquals(expected, ev.toString());
    }

    /**
     * Expert 3: ensures that after multiple appends the {@code toString()}
     * reflects the updated (trimmed) text.
     */
    @Test
    public void toString_reflectsAppendedContent() {
        BodyEvent ev = new BodyEvent("first", new SimpleLocator(3, 8));
        ev.append(" second");
        ev.append("   "); // trailing spaces should be trimmed in getText()
        String expected = "BodyEvent(first second)3,8";
        assertEquals(expected, ev.toString());
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity checks (combined behaviours)
     * --------------------------------------------------------------------- */

    /**
     * Combined scenario: start with whitespace, append more text containing
     * leading whitespace, and verify that {@code getText()} always returns the
     * fully trimmed result.
     */
    @Test
    public void combined_trimAndAppend() {
        BodyEvent ev = new BodyEvent("  lead", new SimpleLocator(9, 9));
        ev.append("  middle");
        ev.append("tail   ");
        assertEquals("lead  middletail", ev.getText()); // internal spaces kept, outer trimmed
    }

    /**
     * Verify that the locator exposed via {@link SaxEvent#getLocator()}
     * matches the one supplied to the constructor.
     */
    @Test
    public void locatorReturnedBySuperClassIsSameInstance() {
        SimpleLocator loc = new SimpleLocator(100, 200);
        BodyEvent ev = new BodyEvent("x", loc);
        assertSame(loc, ev.getLocator());
        assertEquals(100, ev.getLocator().getLineNumber());
        assertEquals(200, ev.getLocator().getColumnNumber());
    }
}
