package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.xml.sax.helpers.LocatorImpl;
import org.xml.sax.Locator;

/**
 * Comprehensive JUnit‑4 test suite for {@link BodyEvent}.
 *
 * The tests cover:
 *   – normal operation,
 *   – edge cases (nulls, empty strings, whitespace only, large strings),
 *   – behaviour of {@code toString()} with different locator values,
 *   – the concatenation semantics of {@code append()} when either
 *     the stored text or the argument is {@code null}.
 */
public class BodyEventTest {

    /** Simple factory for a Locator with given line/column numbers. */
    private static Locator makeLocator(int lineNumber, int columnNumber) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(lineNumber);
        loc.setColumnNumber(columnNumber);
        return loc;
    }

    /* --------------------------------------------------------------
     *  Tests for getText()
     * -------------------------------------------------------------- */

    @Test
    public void getText_ShouldTrimTrailingSpaces() {
        BodyEvent be = new BodyEvent("  hello world   ", makeLocator(1, 1));
        assertEquals("  hello world", be.getText()); // only trailing spaces trimmed
    }

    @Test
    public void getText_ShouldReturnNullWhenTextIsNull() {
        BodyEvent be = new BodyEvent(null, makeLocator(2, 5));
        assertNull(be.getText());
    }

    @Test
    public void getText_ShouldTrimWhenTextIsOnlyWhitespace() {
        BodyEvent be = new BodyEvent("   \t  ", makeLocator(3, 3));
        assertEquals("", be.getText()); // trimmed to empty string
    }

    @Test
    public void getText_ShouldHandleVeryLongString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        sb.append("   "); // trailing spaces
        BodyEvent be = new BodyEvent(sb.toString(), makeLocator(4, 4));
        assertEquals(10_000, be.getText().length());
    }

    /* --------------------------------------------------------------
     *  Tests for toString()
     * -------------------------------------------------------------- */

    @Test
    public void toString_ShouldContainTrimmedTextAndLocatorInfo() {
        BodyEvent be = new BodyEvent("  foo bar   ", makeLocator(12, 34));
        String expected = "BodyEvent(foo bar)12,34";
        assertEquals(expected, be.toString());
    }

    @Test
    public void toString_ShouldHandleNullTextGracefully() {
        BodyEvent be = new BodyEvent(null, makeLocator(7, 8));
        // getText() returns null, which is concatenated as the literal "null"
        String expected = "BodyEvent(null)7,8";
        assertEquals(expected, be.toString());
    }

    @Test
    public void toString_ShouldWorkWithZeroAndNegativeLocatorValues() {
        BodyEvent be = new BodyEvent("test", makeLocator(0, -1));
        String expected = "BodyEvent(test)0,-1";
        assertEquals(expected, be.toString());
    }

    /* --------------------------------------------------------------
     *  Tests for append(String)
     * -------------------------------------------------------------- */

    @Test
    public void append_ShouldConcatenateWhenInitialTextIsNonNull() {
        BodyEvent be = new BodyEvent("Hello", makeLocator(1, 1));
        be.append(", World");
        assertEquals("Hello, World", be.getText());
    }

    @Test
    public void append_ShouldTreatNullInitialTextAsLiteralNull() {
        BodyEvent be = new BodyEvent(null, makeLocator(2, 2));
        be.append("abc");
        // "null" + "abc" -> "nullabc"
        assertEquals("nullabc", be.getText());
    }

    @Test
    public void append_ShouldTreatNullArgumentAsLiteralNull() {
        BodyEvent be = new BodyEvent("start", makeLocator(3, 3));
        be.append(null);
        // "start" + "null" -> "startnull"
        assertEquals("startnull", be.getText());
    }

    @Test
    public void append_WithEmptyString_ShouldLeaveTextUnchanged() {
        BodyEvent be = new BodyEvent("unchanged", makeLocator(4, 4));
        be.append("");
        assertEquals("unchanged", be.getText());
    }

    @Test
    public void append_MultipleCalls_ShouldAccumulateCorrectly() {
        BodyEvent be = new BodyEvent("a", makeLocator(5, 5));
        be.append("b");
        be.append("c");
        be.append(null); // adds "null"
        be.append("");
        assertEquals("abcnull", be.getText());
    }
}
